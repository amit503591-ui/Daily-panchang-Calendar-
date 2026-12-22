package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import kotlinx.coroutines.delay

private const val ADSTERRA_KEY = "4cb4dd95ecfd628476c9ae184274fbca"
private const val ADSTERRA_SCRIPT_URL = "https://bicea.org/22/$ADSTERRA_KEY"
private const val TAG_WEBVIEW_DESTROYED = "ad_webview_destroyed"
private const val SLOT_ATTACH_DEBOUNCE_MS = 500L

private val MainThreadHandler by lazy { Handler(Looper.getMainLooper()) }

/**
 * Coordinates WebView ad slots so at most ONE Adsterra WebView runs at a time (preventing
 * Chromium renderer OOM/LMKD kills when scrolling lists or opening dialogs), and trips an
 * observable circuit breaker across all mounted slots if the renderer process ever dies.
 * Defaults `adsEnabled` to `false` so no WebView spawns before DataStore confirms consent.
 */
object AdsterraRuntimeState {
    var rendererCrashed by mutableStateOf(false)
    var activeSlotId by mutableStateOf<String?>(null)
    var adsEnabled by mutableStateOf(false)
    var focusModeHidden by mutableStateOf(false)
    private val mountedSlots = mutableListOf<String>()

    fun claimSlot(slotId: String, priority: Boolean) {
        if (rendererCrashed || !adsEnabled || focusModeHidden) return
        mountedSlots.remove(slotId)
        if (priority) {
            mountedSlots.add(0, slotId)
            activeSlotId = slotId
        } else {
            mountedSlots.add(slotId)
            if (activeSlotId == null) {
                activeSlotId = slotId
            }
        }
    }

    fun releaseSlot(slotId: String) {
        mountedSlots.remove(slotId)
        if (activeSlotId == slotId) {
            activeSlotId = mountedSlots.firstOrNull()
        }
    }
}

private val SafeTeardownWebViewClient = object : WebViewClient() {
    override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
        AdsterraRuntimeState.rendererCrashed = true
        return true
    }
}

private val ADSTERRA_HTML = """
<!DOCTYPE html>
<html>
<head>
  <meta name="viewport" content="width=320, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <style>
    html, body {
      margin: 0;
      padding: 0;
      width: 320px;
      height: 50px;
      overflow: hidden;
      background: transparent;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  </style>
</head>
<body>
  <script type="text/javascript">
    atOptions = {
      'key' : '$ADSTERRA_KEY',
      'format' : 'iframe',
      'height' : 50,
      'width' : 320,
      'params' : {}
    };
  </script>
  <script type="text/javascript" data-cfasync="false" src="$ADSTERRA_SCRIPT_URL"></script>
</body>
</html>
""".trimIndent()

private fun isNetworkAvailable(context: Context): Boolean {
    return runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return@runCatching true
        val network = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(true)
}

/**
 * Safely detaches a WebView immediately and defers `destroy()` to the next main-loop turn.
 * Calling `destroy()` synchronously inside `onRenderProcessGone` or a Compose release pass
 * races with Chromium IPC unwinding and triggers `aw_browser_terminator` kills (code -1).
 */
private fun destroyWebViewSafely(view: WebView, rendererAlive: Boolean = true) {
    if (view.tag == TAG_WEBVIEW_DESTROYED) return
    view.tag = TAG_WEBVIEW_DESTROYED
    runCatching {
        if (rendererAlive) {
            view.onPause()
            view.stopLoading()
            view.clearHistory()
        }
        view.webViewClient = SafeTeardownWebViewClient
        view.webChromeClient = null
        (view.parent as? ViewGroup)?.removeView(view)
        view.removeAllViews()
    }
    MainThreadHandler.post {
        runCatching {
            view.destroy()
        }
    }
}

/**
 * Sandboxed, clearly labeled 320x50 Adsterra banner for placement between content sections.
 * - Uses the exact Adsterra iframe script configuration
 * - No JS-to-Kotlin bridge (`addJavascriptInterface`)
 * - File/content access disabled, HTTPS-only mixed-content policy
 * - External clicks validated to `https://` scheme and launched in system browser
 * - Limits active WebViews to one debounced, lifecycle-aware slot with software rendering
 *   and recovers cleanly from renderer kills (`onRenderProcessGone`)
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AdsterraBanner(
    placementTag: String,
    modifier: Modifier = Modifier
) {
    if (!AdsterraRuntimeState.adsEnabled || AdsterraRuntimeState.focusModeHidden) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val surfaceBgColor = MaterialTheme.colorScheme.surfaceVariant.toArgb()

    val isPrioritySlot = remember(placementTag) {
        placementTag.contains("download", ignoreCase = true)
    }
    var loadFailed by remember(placementTag) { mutableStateOf(false) }
    var isLifecycleStarted by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    var webViewRef by remember(placementTag) { mutableStateOf<WebView?>(null) }
    val hasNetwork = remember(placementTag) { isNetworkAvailable(context) }

    DisposableEffect(lifecycleOwner, webViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isLifecycleStarted = true
                    if (!AdsterraRuntimeState.rendererCrashed) {
                        runCatching { webViewRef?.onResume() }
                    }
                }
                Lifecycle.Event.ON_START -> isLifecycleStarted = true
                Lifecycle.Event.ON_PAUSE -> {
                    runCatching { webViewRef?.onPause() }
                }
                Lifecycle.Event.ON_STOP -> {
                    isLifecycleStarted = false
                    runCatching { webViewRef?.onPause() }
                }
                Lifecycle.Event.ON_DESTROY -> {
                    isLifecycleStarted = false
                    webViewRef?.let {
                        destroyWebViewSafely(it, rendererAlive = !AdsterraRuntimeState.rendererCrashed)
                    }
                    webViewRef = null
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(placementTag) {
        AdsterraRuntimeState.claimSlot(placementTag, priority = isPrioritySlot)
        onDispose {
            AdsterraRuntimeState.releaseSlot(placementTag)
        }
    }

    val isActiveSlot = AdsterraRuntimeState.activeSlotId == placementTag
    val eligibleToAttach = !AdsterraRuntimeState.rendererCrashed &&
        !loadFailed &&
        hasNetwork &&
        isActiveSlot &&
        isLifecycleStarted

    var debouncedReady by remember(placementTag) { mutableStateOf(false) }
    LaunchedEffect(eligibleToAttach) {
        if (eligibleToAttach) {
            delay(SLOT_ATTACH_DEBOUNCE_MS)
            debouncedReady = true
        } else {
            debouncedReady = false
        }
    }

    val canRenderWebView = eligibleToAttach && debouncedReady

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("ad_banner_$placementTag"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Campaign,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = stringResource(R.string.ad_sponsored_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "320 × 50",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }

            Box(
                modifier = Modifier
                    .width(320.dp)
                    .height(50.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!canRenderWebView) {
                    Text(
                        text = if (loadFailed || AdsterraRuntimeState.rendererCrashed || !hasNetwork) {
                            stringResource(R.string.ad_unavailable)
                        } else {
                            stringResource(R.string.ad_sponsored_label)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    AndroidView(
                        factory = { ctx ->
                            runCatching {
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    // Avoid transparent hardware composition surface inside Compose
                                    // to prevent emulator SwiftShader/ANGLE renderer kills (code -1).
                                    setBackgroundColor(surfaceBgColor)
                                    setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                                    isVerticalScrollBarEnabled = false
                                    isHorizontalScrollBarEnabled = false
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        setRendererPriorityPolicy(
                                            WebView.RENDERER_PRIORITY_IMPORTANT,
                                            true
                                        )
                                    }
                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        @Suppress("DEPRECATION")
                                        databaseEnabled = false
                                        setGeolocationEnabled(false)
                                        setSupportZoom(false)
                                        builtInZoomControls = false
                                        displayZoomControls = false
                                        // Keep backing surface strictly 320x50 instead of 980px virtual viewport.
                                        loadWithOverviewMode = false
                                        useWideViewPort = false
                                        cacheMode = WebSettings.LOAD_DEFAULT
                                        allowFileAccess = false
                                        allowContentAccess = false
                                        @Suppress("DEPRECATION")
                                        allowFileAccessFromFileURLs = false
                                        @Suppress("DEPRECATION")
                                        allowUniversalAccessFromFileURLs = false
                                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            safeBrowsingEnabled = true
                                        }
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
                                            if (uri.scheme?.equals("https", ignoreCase = true) == true &&
                                                !uri.host.isNullOrBlank()
                                            ) {
                                                runCatching {
                                                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                                        addCategory(Intent.CATEGORY_BROWSABLE)
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                    ctx.startActivity(intent)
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
                                                loadFailed = true
                                            }
                                        }

                                        override fun onRenderProcessGone(
                                            view: WebView?,
                                            detail: RenderProcessGoneDetail?
                                        ): Boolean {
                                            AdsterraRuntimeState.rendererCrashed = true
                                            AdsterraRuntimeState.activeSlotId = null
                                            webViewRef = null
                                            view?.let { destroyWebViewSafely(it, rendererAlive = false) }
                                            loadFailed = true
                                            return true
                                        }
                                    }
                                    webViewRef = this
                                    loadDataWithBaseURL(
                                        "https://bicea.org/",
                                        ADSTERRA_HTML,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                }
                            }.getOrElse {
                                loadFailed = true
                                View(ctx)
                            }
                        },
                        onRelease = { view ->
                            if (view is WebView) {
                                if (webViewRef === view) webViewRef = null
                                destroyWebViewSafely(
                                    view,
                                    rendererAlive = !AdsterraRuntimeState.rendererCrashed
                                )
                            }
                        },
                        modifier = Modifier
                            .width(320.dp)
                            .height(50.dp)
                    )
                }
            }
        }
    }
}
