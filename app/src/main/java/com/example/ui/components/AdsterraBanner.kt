package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R

private const val ADSTERRA_KEY = "4cb4dd95ecfd628476c9ae184274fbca"
private const val ADSTERRA_SCRIPT_URL = "https://bicea.org/22/$ADSTERRA_KEY"
private const val TAG_WEBVIEW_DESTROYED = "ad_webview_destroyed"

/**
 * Session-wide guard: if Chromium's renderer process dies once on a memory-constrained device
 * or emulator, pause spawning further ad WebViews for the rest of the session instead of
 * crash-looping the renderer.
 */
private object AdsterraRuntimeState {
    @Volatile
    var rendererCrashed: Boolean = false
}

private val ADSTERRA_HTML = """
<!DOCTYPE html>
<html>
<head>
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <style>
    html, body {
      margin: 0;
      padding: 0;
      width: 100%;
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

private fun destroyWebViewSafely(view: WebView, rendererAlive: Boolean = true) {
    if (view.tag == TAG_WEBVIEW_DESTROYED) return
    view.tag = TAG_WEBVIEW_DESTROYED
    runCatching {
        if (rendererAlive) {
            view.stopLoading()
            view.clearHistory()
            view.loadUrl("about:blank")
        }
        view.webViewClient = WebViewClient()
        (view.parent as? ViewGroup)?.removeView(view)
        view.removeAllViews()
        view.destroy()
    }
}

/**
 * Sandboxed, clearly labeled 320x50 Adsterra banner for placement between content sections.
 * - No JS-to-Kotlin bridge (`addJavascriptInterface`)
 * - File/content access disabled, HTTPS-only mixed-content policy
 * - External clicks validated to `https://` scheme and launched in system browser
 * - Recovers gracefully from Chromium renderer process crashes via `onRenderProcessGone`
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AdsterraBanner(
    placementTag: String,
    modifier: Modifier = Modifier
) {
    var loadFailed by remember(placementTag) { mutableStateOf(AdsterraRuntimeState.rendererCrashed) }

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
                if (loadFailed || AdsterraRuntimeState.rendererCrashed) {
                    Text(
                        text = stringResource(R.string.ad_unavailable),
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
                                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                    isVerticalScrollBarEnabled = false
                                    isHorizontalScrollBarEnabled = false
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        // Keep normal priority while visible so LMKD does not kill
                                        // the renderer mid-render; waive only when not visible.
                                        setRendererPriorityPolicy(
                                            WebView.RENDERER_PRIORITY_IMPORTANT,
                                            true
                                        )
                                    }
                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        loadWithOverviewMode = true
                                        useWideViewPort = true
                                        cacheMode = WebSettings.LOAD_DEFAULT
                                        allowFileAccess = false
                                        allowContentAccess = false
                                        @Suppress("DEPRECATION")
                                        allowFileAccessFromFileURLs = false
                                        @Suppress("DEPRECATION")
                                        allowUniversalAccessFromFileURLs = false
                                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                        setSupportMultipleWindows(false)
                                        javaScriptCanOpenWindowsAutomatically = false
                                    }
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            val uri = request?.url ?: return true
                                            if (uri.scheme?.equals("https", ignoreCase = true) == true) {
                                                runCatching {
                                                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                    ctx.startActivity(intent)
                                                }
                                            }
                                            return true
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
                                            // Prevent the host app process from terminating and
                                            // avoid spawning more WebViews after a renderer crash.
                                            AdsterraRuntimeState.rendererCrashed = true
                                            view?.let { destroyWebViewSafely(it, rendererAlive = false) }
                                            loadFailed = true
                                            return true
                                        }
                                    }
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
