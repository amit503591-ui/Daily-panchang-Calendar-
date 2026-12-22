package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.GeolocationPermissions
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private val YOUTUBE_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")
private val YOUTUBE_CHANNEL_REGEX = Regex("^UC[A-Za-z0-9_-]{20,26}$")
private val YOUTUBE_URL_ID_PATTERNS = listOf(
    Regex("(?:youtube\\.com/(?:watch\\?v=|live/|embed/|shorts/)|youtu\\.be/)([A-Za-z0-9_-]{11})")
)

/**
 * Extracts a validated 11-character YouTube video ID from a raw ID or YouTube URL.
 */
fun extractYouTubeVideoId(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    if (YOUTUBE_ID_REGEX.matches(trimmed)) return trimmed
    YOUTUBE_URL_ID_PATTERNS.forEach { pattern ->
        val match = pattern.find(trimmed)
        if (match != null) return match.groupValues[1]
    }
    return null
}

private fun buildEmbedUrl(videoId: String?, channelId: String?): String? {
    val safeVideo = videoId?.takeIf { YOUTUBE_ID_REGEX.matches(it) }
    val safeChannel = channelId?.takeIf { YOUTUBE_CHANNEL_REGEX.matches(it) }
    return when {
        safeVideo != null ->
            "https://www.youtube-nocookie.com/embed/$safeVideo?autoplay=1&playsinline=1&rel=0&modestbranding=1"
        safeChannel != null ->
            "https://www.youtube-nocookie.com/embed/live_stream?channel=$safeChannel&autoplay=1&playsinline=1&rel=0&modestbranding=1"
        else -> null
    }
}

private fun buildEmbedHtml(embedUrl: String, title: String): String {
    val escapedTitle = title
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <style>
            html, body {
              margin: 0; padding: 0; width: 100%; height: 100%;
              background: #000000; overflow: hidden;
            }
            iframe {
              width: 100%; height: 100%; border: 0;
            }
          </style>
        </head>
        <body>
          <iframe
            src="$embedUrl"
            title="$escapedTitle"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
            allowfullscreen>
          </iframe>
        </body>
        </html>
    """.trimIndent()
}

private const val TAG_YT_DESTROYED = "yt_webview_destroyed"
private val YtMainHandler by lazy { Handler(Looper.getMainLooper()) }

private val SafeTeardownYouTubeClient = object : WebViewClient() {
    override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
        AdsterraRuntimeState.rendererCrashed = true
        return true
    }
}

private fun destroyPlayerSafely(view: WebView, rendererAlive: Boolean) {
    if (view.tag == TAG_YT_DESTROYED) return
    view.tag = TAG_YT_DESTROYED
    runCatching {
        if (rendererAlive) {
            view.onPause()
            view.stopLoading()
            view.clearHistory()
        }
        view.webViewClient = SafeTeardownYouTubeClient
        view.webChromeClient = null
        (view.parent as? ViewGroup)?.removeView(view)
        view.removeAllViews()
    }
    YtMainHandler.post {
        runCatching {
            view.destroy()
        }
    }
}

/**
 * Crash-safe, on-demand embedded YouTube Live Darshan player.
 * - Uses `youtube-nocookie.com` privacy-enhanced embeds
 * - Loads WebView only after explicit user tap to save memory and battery
 * - Recovers cleanly from Chromium renderer crashes (`onRenderProcessGone`)
 * - Always offers a direct HTTPS fallback button to open in the YouTube app/browser
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeLiveDarshanPlayer(
    title: String,
    subtitle: String = "Official Live Darshan",
    videoId: String? = null,
    channelId: String? = null,
    fallbackYouTubeUrl: String = "",
    autoStart: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val embedUrl = remember(videoId, channelId) { buildEmbedUrl(videoId, channelId) }
    val safeExternalUrl = remember(fallbackYouTubeUrl, videoId, title) {
        val parsedFallback = fallbackYouTubeUrl.takeIf { it.isNotBlank() }?.let { runCatching { Uri.parse(it) }.getOrNull() }
        when {
            parsedFallback != null &&
                parsedFallback.scheme.equals("https", ignoreCase = true) &&
                !parsedFallback.host.isNullOrBlank() -> fallbackYouTubeUrl
            !videoId.isNullOrBlank() && YOUTUBE_ID_REGEX.matches(videoId) ->
                "https://www.youtube.com/watch?v=$videoId"
            else ->
                "https://www.youtube.com/results?search_query=${Uri.encode("$title live darshan")}"
        }
    }

    var isPlaying by remember(embedUrl, autoStart) { mutableStateOf(autoStart && embedUrl != null) }
    var failed by remember(embedUrl) { mutableStateOf(false) }
    var playerRef by remember(embedUrl) { mutableStateOf<WebView?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, playerRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (!AdsterraRuntimeState.rendererCrashed) {
                        runCatching { playerRef?.onResume() }
                    }
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    runCatching { playerRef?.onPause() }
                }
                Lifecycle.Event.ON_DESTROY -> {
                    playerRef?.let {
                        destroyPlayerSafely(it, rendererAlive = !failed && !AdsterraRuntimeState.rendererCrashed)
                    }
                    playerRef = null
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 16:9 Video Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color(0xFF1A0E0B)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    embedUrl != null && isPlaying && !failed && !AdsterraRuntimeState.rendererCrashed -> {
                        AndroidView(
                            factory = { ctx ->
                                runCatching {
                                    WebView(ctx).apply {
                                        layoutParams = ViewGroup.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                        setBackgroundColor(android.graphics.Color.BLACK)
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            setRendererPriorityPolicy(
                                                WebView.RENDERER_PRIORITY_IMPORTANT,
                                                true
                                            )
                                        }
                                        settings.apply {
                                            javaScriptEnabled = true
                                            domStorageEnabled = true
                                            mediaPlaybackRequiresUserGesture = false
                                            allowFileAccess = false
                                            allowContentAccess = false
                                            @Suppress("DEPRECATION")
                                            allowFileAccessFromFileURLs = false
                                            @Suppress("DEPRECATION")
                                            allowUniversalAccessFromFileURLs = false
                                            @Suppress("DEPRECATION")
                                            databaseEnabled = false
                                            setGeolocationEnabled(false)
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                safeBrowsingEnabled = true
                                            }
                                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                            setSupportMultipleWindows(false)
                                            javaScriptCanOpenWindowsAutomatically = false
                                        }
                                        webChromeClient = object : WebChromeClient() {
                                            override fun onJsAlert(
                                                view: WebView?,
                                                url: String?,
                                                message: String?,
                                                result: JsResult?
                                            ): Boolean {
                                                result?.cancel()
                                                return true
                                            }

                                            override fun onJsConfirm(
                                                view: WebView?,
                                                url: String?,
                                                message: String?,
                                                result: JsResult?
                                            ): Boolean {
                                                result?.cancel()
                                                return true
                                            }

                                            override fun onJsPrompt(
                                                view: WebView?,
                                                url: String?,
                                                message: String?,
                                                defaultValue: String?,
                                                result: JsPromptResult?
                                            ): Boolean {
                                                result?.cancel()
                                                return true
                                            }

                                            override fun onJsBeforeUnload(
                                                view: WebView?,
                                                url: String?,
                                                message: String?,
                                                result: JsResult?
                                            ): Boolean {
                                                result?.cancel()
                                                return true
                                            }

                                            override fun onPermissionRequest(request: PermissionRequest?) {
                                                request?.deny()
                                            }

                                            override fun onGeolocationPermissionsShowPrompt(
                                                origin: String?,
                                                callback: GeolocationPermissions.Callback?
                                            ) {
                                                callback?.invoke(origin, false, false)
                                            }

                                            override fun onCreateWindow(
                                                view: WebView?,
                                                isDialog: Boolean,
                                                isUserGesture: Boolean,
                                                resultMsg: Message?
                                            ): Boolean = false
                                        }
                                        webViewClient = object : WebViewClient() {
                                            override fun shouldOverrideUrlLoading(
                                                view: WebView?,
                                                request: WebResourceRequest?
                                            ): Boolean {
                                                val uri = request?.url ?: return true
                                                val host = uri.host?.lowercase().orEmpty()
                                                val isYouTubeHost = host == "youtube.com" ||
                                                    host.endsWith(".youtube.com") ||
                                                    host == "youtube-nocookie.com" ||
                                                    host.endsWith(".youtube-nocookie.com") ||
                                                    host == "youtu.be"
                                                if (uri.scheme?.equals("https", ignoreCase = true) == true && isYouTubeHost) {
                                                    val isNoCookie = host == "youtube-nocookie.com" || host.endsWith(".youtube-nocookie.com")
                                                    if (isNoCookie && uri.path?.startsWith("/embed/") == true) {
                                                        return false
                                                    }
                                                    runCatching {
                                                        ctx.startActivity(
                                                            Intent(Intent.ACTION_VIEW, uri).apply {
                                                                addCategory(Intent.CATEGORY_BROWSABLE)
                                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                            }
                                                        )
                                                    }
                                                }
                                                return true
                                            }

                                            override fun onReceivedSslError(
                                                view: WebView?,
                                                handler: SslErrorHandler?,
                                                error: SslError?
                                            ) {
                                                handler?.cancel()
                                            }

                                            override fun onReceivedError(
                                                view: WebView?,
                                                request: WebResourceRequest?,
                                                error: WebResourceError?
                                            ) {
                                                if (request?.isForMainFrame == true) {
                                                    failed = true
                                                }
                                            }

                                            override fun onRenderProcessGone(
                                                view: WebView?,
                                                detail: RenderProcessGoneDetail?
                                            ): Boolean {
                                                AdsterraRuntimeState.rendererCrashed = true
                                                playerRef = null
                                                view?.let { destroyPlayerSafely(it, rendererAlive = false) }
                                                failed = true
                                                return true
                                            }
                                        }
                                        playerRef = this
                                        loadDataWithBaseURL(
                                            "https://www.youtube-nocookie.com/",
                                            buildEmbedHtml(embedUrl, title),
                                            "text/html",
                                            "UTF-8",
                                            null
                                        )
                                    }
                                }.getOrElse {
                                    failed = true
                                    View(ctx)
                                }
                            },
                            onRelease = { view ->
                                if (view is WebView) {
                                    if (playerRef === view) playerRef = null
                                    destroyPlayerSafely(
                                        view,
                                        rendererAlive = !failed && !AdsterraRuntimeState.rendererCrashed
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            IconButton(
                                onClick = { isPlaying = false },
                                modifier = Modifier.testTag("youtube_close_player")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Stop stream",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    embedUrl != null && !failed -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF4C1414), Color(0xFF1F0C09))
                                    )
                                )
                                .clickable { isPlaying = true }
                                .testTag("youtube_play_overlay"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFE53935),
                                    modifier = Modifier.size(60.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Play Live Darshan",
                                            tint = Color.White,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Tap to Stream Live Darshan",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFF4DC)
                                )
                                Text(
                                    text = "Embedded YouTube Player",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFEAD4B2)
                                )
                            }
                        }
                    }

                    else -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LiveTv,
                                contentDescription = null,
                                tint = Color(0xFFF5CE7A),
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (failed) {
                                    "Stream paused or embed restricted by the temple channel."
                                } else {
                                    "Direct official live feed opens via YouTube."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFFF4DC),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Footer Metadata & Actions
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (embedUrl != null) {
                        StatusPill(
                            text = if (isPlaying && !failed) "● LIVE" else "EMBED",
                            containerColor = if (isPlaying && !failed) Color(0xFFD32F2F)
                            else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (isPlaying && !failed) Color.White
                            else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (embedUrl != null && !isPlaying) {
                        Button(
                            onClick = {
                                failed = false
                                isPlaying = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("youtube_embed_play_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Play Here")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(safeExternalUrl)).apply {
                                        addCategory(Intent.CATEGORY_BROWSABLE)
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("youtube_open_external_button")
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open YouTube")
                    }
                }
            }
        }
    }
}
