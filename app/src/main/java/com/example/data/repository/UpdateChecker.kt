package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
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
        val apkSizeBytes: Long?
    ) : UpdateCheckResult
    data class NotConfigured(val currentVersion: String, val message: String) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

data class ReleaseHistoryItem(
    val tag: String,
    val title: String,
    val publishedDate: String,
    val notes: String,
    val url: String
)

/**
 * Google Play compliant GitHub Releases update checker.
 * Queries GitHub Releases API over HTTPS, validates release and asset URLs strictly against
 * allowed GitHub HTTPS hosts, and opens them in the system browser via `Intent.ACTION_VIEW`
 * (zero `REQUEST_INSTALL_PACKAGES` permission, no in-app APK download or execution).
 */
class UpdateChecker(
    private val context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(false)
        .build()
) {
    suspend fun fetchReleaseHistory(overrideRepoSlug: String = "", limit: Int = 8): List<ReleaseHistoryItem> =
        withContext(Dispatchers.IO) {
            val repoSlug = overrideRepoSlug.trim()
                .ifBlank { context.getString(R.string.github_releases_repo).trim() }
            if (!repoSlug.matches(REPO_REGEX)) return@withContext emptyList()
            runCatching {
                val request = Request.Builder()
                    .url("https://api.github.com/repos/$repoSlug/releases?per_page=$limit")
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "SuryaPanchang/${BuildConfig.VERSION_NAME}")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withContext emptyList()
                    if (!isAllowedHttpsUrl(response.request.url.toString())) return@withContext emptyList()
                    val arr = org.json.JSONArray(response.body?.string().orEmpty())
                    buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val tag = obj.optString("tag_name").ifBlank { continue }
                            val name = obj.optString("name").ifBlank { tag }
                            val date = obj.optString("published_at").take(10)
                            val body = obj.optString("body").trim()
                                .ifBlank { "Bug fixes, Panchang improvements, and updated releases." }
                                .take(500)
                            val htmlUrl = obj.optString("html_url").trim()
                            val safeUrl = if (isAllowedHttpsUrl(htmlUrl)) htmlUrl
                            else "https://github.com/$repoSlug/releases"
                            add(ReleaseHistoryItem(tag, name, date, body, safeUrl))
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }

    suspend fun checkForUpdates(overrideRepoSlug: String = ""): UpdateCheckResult =
        withContext(Dispatchers.IO) {
            val current = BuildConfig.VERSION_NAME
            val repoSlug = overrideRepoSlug.trim()
                .ifBlank { context.getString(R.string.github_releases_repo).trim() }

            if (repoSlug.isBlank() || !repoSlug.matches(REPO_REGEX)) {
                return@withContext UpdateCheckResult.NotConfigured(
                    currentVersion = current,
                    message = "Running v$current (code ${BuildConfig.VERSION_CODE}). Enter your GitHub repository (e.g. owner/repo) in Settings to check for new releases."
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
                    if (!isAllowedHttpsUrl(response.request.url.toString())) {
                        return@withContext UpdateCheckResult.Error(
                            "Unexpected redirect host blocked for security."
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

                    var apkUrl: String? = null
                    var apkName: String? = null
                    var apkSize: Long? = null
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
                            apkSizeBytes = apkSize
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

    fun getReleasesPageUrl(overrideRepoSlug: String = ""): String {
        val repoSlug = overrideRepoSlug.trim()
            .ifBlank { context.getString(R.string.github_releases_repo).trim() }
        return if (repoSlug.matches(REPO_REGEX)) {
            "https://github.com/$repoSlug/releases/latest"
        } else {
            "https://github.com"
        }
    }

    fun openSafeReleasePage(activityContext: Context, url: String): Boolean {
        if (!isAllowedHttpsUrl(url)) return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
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
