package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

sealed interface UpdateCheckResult {
    data object Idle : UpdateCheckResult
    data object Checking : UpdateCheckResult
    data class UpToDate(val currentVersion: String, val checkedAtLabel: String) : UpdateCheckResult
    data class UpdateAvailable(
        val currentVersion: String,
        val latestVersion: String,
        val releaseNotes: String,
        val releaseUrl: String,
        val apkDownloadUrl: String?,
        val apkFileName: String?,
        val apkSizeBytes: Long?,
        val expectedSha256: String?
    ) : UpdateCheckResult
    data class Downloading(val latestVersion: String, val progress: Float) : UpdateCheckResult
    data class ReadyToInstall(val latestVersion: String, val apkFile: File) : UpdateCheckResult
    data class NotConfigured(val currentVersion: String, val message: String) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

/**
 * Checks GitHub Releases API over HTTPS, downloads signed APK assets into a confined
 * cache directory, verifies package identity/version/SHA-256 (when provided), and launches
 * the system package installer via FileProvider to upgrade cleanly over the installed app.
 */
class UpdateChecker(
    private val context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
) {
    suspend fun checkForUpdates(overrideRepoSlug: String = ""): UpdateCheckResult =
        withContext(Dispatchers.IO) {
            val current = BuildConfig.VERSION_NAME
            val repoSlug = overrideRepoSlug.trim()
                .ifBlank { context.getString(R.string.github_releases_repo).trim() }

            if (repoSlug.isBlank() || !repoSlug.matches(REPO_REGEX)) {
                return@withContext UpdateCheckResult.NotConfigured(
                    currentVersion = current,
                    message = "Running v$current (code ${BuildConfig.VERSION_CODE}). Enter your GitHub repository (e.g. username/surya-panchang) in Settings to check and install updates directly."
                )
            }

            val apiUrl = "https://api.github.com/repos/$repoSlug/releases/latest"
            try {
                val request = Request.Builder()
                    .url(apiUrl)
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "SuryaPanchang/$current")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.code == 404) {
                        return@withContext UpdateCheckResult.UpToDate(
                            currentVersion = current,
                            checkedAtLabel = "No published release found yet for $repoSlug."
                        )
                    }
                    if (!response.isSuccessful) {
                        return@withContext UpdateCheckResult.Error(
                            "GitHub returned HTTP ${response.code}. Confirm the repository is public and has a release."
                        )
                    }

                    val body = response.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val tag = json.optString("tag_name").removePrefix("v").removePrefix("V").trim()
                    val notes = json.optString("body").trim()
                        .ifBlank { "Updated Panchang timings, temple details, and stability improvements." }
                        .take(700)
                    val htmlUrl = json.optString("html_url").trim()
                    val safeHtmlUrl = if (isAllowedHttpsUrl(htmlUrl)) htmlUrl
                    else "https://github.com/$repoSlug/releases"

                    // Locate the first signed .apk asset on the GitHub release
                    var apkUrl: String? = null
                    var apkName: String? = null
                    var apkSize: Long? = null
                    var sha256Digest: String? = null
                    val assets = json.optJSONArray("assets")
                    if (assets != null) {
                        for (i in 0 until assets.length()) {
                            val asset = assets.optJSONObject(i) ?: continue
                            val name = asset.optString("name")
                            val downloadUrl = asset.optString("browser_download_url")
                            if (name.endsWith(".apk", ignoreCase = true) && isAllowedHttpsUrl(downloadUrl)) {
                                apkUrl = downloadUrl
                                apkName = name
                                apkSize = asset.optLong("size").takeIf { it > 0L }
                                val rawDigest = asset.optString("digest")
                                if (rawDigest.startsWith("sha256:", ignoreCase = true)) {
                                    sha256Digest = rawDigest.substringAfter(":").lowercase()
                                }
                                break
                            }
                        }
                    }

                    if (tag.isNotEmpty() && isNewerVersion(tag, current)) {
                        UpdateCheckResult.UpdateAvailable(
                            currentVersion = current,
                            latestVersion = tag,
                            releaseNotes = notes,
                            releaseUrl = safeHtmlUrl,
                            apkDownloadUrl = apkUrl,
                            apkFileName = apkName,
                            apkSizeBytes = apkSize,
                            expectedSha256 = sha256Digest
                        )
                    } else {
                        UpdateCheckResult.UpToDate(
                            currentVersion = current,
                            checkedAtLabel = "You're on the latest version (v$current)."
                        )
                    }
                }
            } catch (e: Exception) {
                Log.w("UpdateChecker", "Update check failed: ${e.message}")
                UpdateCheckResult.Error("Unable to check GitHub Releases. Please verify your internet connection.")
            }
        }

    suspend fun downloadAndVerifyApk(
        info: UpdateCheckResult.UpdateAvailable,
        onProgress: (Float) -> Unit
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val url = info.apkDownloadUrl
            ?: return@withContext UpdateCheckResult.Error("No APK asset attached to release v${info.latestVersion}.")
        if (!isAllowedHttpsUrl(url)) {
            return@withContext UpdateCheckResult.Error("Blocked untrusted download URL host.")
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        // Clean stale APKs before downloading
        updatesDir.listFiles()?.forEach { old -> if (old.extension.equals("apk", true)) old.delete() }

        val targetFile = File(updatesDir, "surya-panchang-update.apk")
        // Verify canonical path stays confined strictly inside updatesDir
        if (!targetFile.canonicalPath.startsWith(updatesDir.canonicalPath + File.separator)) {
            return@withContext UpdateCheckResult.Error("Invalid update file destination.")
        }

        try {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/octet-stream")
                .header("User-Agent", "SuryaPanchang/${BuildConfig.VERSION_NAME}")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckResult.Error("Download failed (HTTP ${response.code}).")
                }
                val finalHost = response.request.url.host.lowercase()
                if (!isAllowedHost(finalHost)) {
                    return@withContext UpdateCheckResult.Error("Download redirected to an untrusted host ($finalHost).")
                }

                val body = response.body
                    ?: return@withContext UpdateCheckResult.Error("Empty APK download response.")
                val totalBytes = body.contentLength().takeIf { it > 0L } ?: info.apkSizeBytes ?: -1L
                if (totalBytes > MAX_APK_BYTES) {
                    return@withContext UpdateCheckResult.Error("APK file exceeds maximum allowed size.")
                }

                val digest = MessageDigest.getInstance("SHA-256")
                var bytesReadTotal = 0L
                val buffer = ByteArray(16 * 1024)

                body.byteStream().use { input ->
                    targetFile.outputStream().use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            bytesReadTotal += read
                            if (bytesReadTotal > MAX_APK_BYTES) {
                                throw IllegalStateException("APK exceeded size safeguard.")
                            }
                            digest.update(buffer, 0, read)
                            output.write(buffer, 0, read)
                            if (totalBytes > 0L) {
                                onProgress((bytesReadTotal.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                }

                // Verify GitHub SHA-256 digest when supplied
                val expectedSha = info.expectedSha256
                if (!expectedSha.isNullOrBlank()) {
                    val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
                    if (!actualSha.equals(expectedSha, ignoreCase = true)) {
                        targetFile.delete()
                        return@withContext UpdateCheckResult.Error("APK integrity check failed (SHA-256 mismatch).")
                    }
                }

                // Verify archive matches this applicationId & has non-lower versionCode for in-place upgrade
                val archiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.packageManager.getPackageArchiveInfo(
                        targetFile.absolutePath,
                        PackageManager.PackageInfoFlags.of(0)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getPackageArchiveInfo(targetFile.absolutePath, 0)
                }

                if (archiveInfo == null) {
                    targetFile.delete()
                    return@withContext UpdateCheckResult.Error("Downloaded file is not a valid Android APK.")
                }
                if (archiveInfo.packageName != BuildConfig.APPLICATION_ID) {
                    targetFile.delete()
                    return@withContext UpdateCheckResult.Error(
                        "Package mismatch (${archiveInfo.packageName}). Expected ${BuildConfig.APPLICATION_ID}."
                    )
                }
                val newCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    archiveInfo.longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    archiveInfo.versionCode.toLong()
                }
                if (newCode < BuildConfig.VERSION_CODE.toLong()) {
                    targetFile.delete()
                    return@withContext UpdateCheckResult.Error(
                        "Release version code ($newCode) is older than installed (${BuildConfig.VERSION_CODE})."
                    )
                }

                onProgress(1f)
                UpdateCheckResult.ReadyToInstall(info.latestVersion, targetFile)
            }
        } catch (e: Exception) {
            targetFile.delete()
            Log.w("UpdateChecker", "APK download failed: ${e.message}")
            UpdateCheckResult.Error(e.localizedMessage ?: "Failed to download APK update.")
        }
    }

    /**
     * Launches the Android system package installer to upgrade cleanly over the installed app.
     * On Android 8+, directs the user to enable "Install unknown apps" for this app if needed.
     */
    fun launchApkInstaller(activityContext: Context, apkFile: File): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !activityContext.packageManager.canRequestPackageInstalls()
        ) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${activityContext.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { activityContext.startActivity(permIntent) }
            return "Allow \"Install unknown apps\" for Surya Panchang, then tap Install Update again."
        }

        return try {
            val contentUri = FileProvider.getUriForFile(
                activityContext,
                "${activityContext.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activityContext.startActivity(installIntent)
            null
        } catch (e: Exception) {
            Log.w("UpdateChecker", "Failed to launch installer: ${e.message}")
            "Could not open Android installer. Make sure the APK shares the same signing key as the installed version."
        }
    }

    fun openSafeReleasePage(activityContext: Context, url: String): Boolean {
        if (!isAllowedHttpsUrl(url)) return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activityContext.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.w("UpdateChecker", "Unable to open release URL: ${e.message}")
            false
        }
    }

    companion object {
        const val AUTO_CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L
        private const val MAX_APK_BYTES = 200L * 1024L * 1024L
        private val REPO_REGEX = Regex("^[A-Za-z0-9._-]+/[A-Za-z0-9._-]+$")
        private val ALLOWED_HOSTS = setOf(
            "github.com",
            "api.github.com",
            "objects.githubusercontent.com",
            "release-assets.githubusercontent.com"
        )

        internal fun isAllowedHost(host: String): Boolean {
            val normalized = host.lowercase()
            return ALLOWED_HOSTS.any { normalized == it || normalized.endsWith(".$it") }
        }

        internal fun isAllowedHttpsUrl(url: String): Boolean {
            return try {
                val uri = Uri.parse(url)
                val host = uri.host?.lowercase() ?: return false
                uri.scheme.equals("https", ignoreCase = true) && isAllowedHost(host)
            } catch (_: Exception) {
                false
            }
        }

        internal fun isNewerVersion(latest: String, current: String): Boolean {
            val lParts = latest.split(".").mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
            val cParts = current.split(".").mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
            val maxLen = maxOf(lParts.size, cParts.size)
            for (i in 0 until maxLen) {
                val l = lParts.getOrElse(i) { 0 }
                val c = cParts.getOrElse(i) { 0 }
                if (l != c) return l > c
            }
            return false
        }
    }
}
