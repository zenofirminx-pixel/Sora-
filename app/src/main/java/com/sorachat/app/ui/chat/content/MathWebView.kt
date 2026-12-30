package com.sorachat.app.ui.chat.content

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.json.JSONObject

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MathWebView(
    content: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    var height by remember { mutableIntStateOf(40) }
    var pageReady by remember { mutableStateOf(false) }

    val latestContent by rememberUpdatedState(content)

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(with(density) { height.toDp() }),
        factory = {
            WebView(context).apply {
                setBackgroundColor(android.graphics.Color.TRANSPARENT)

                settings.javaScriptEnabled = true
                settings.allowFileAccess = true
                settings.allowContentAccess = false
                settings.allowUniversalAccessFromFileURLs = false

                addJavascriptInterface(object {
                    @JavascriptInterface
                    fun onHeightChanged(value: Int) {
                        post {
                            height = value.coerceIn(30, 2000)
                        }
                    }
                }, "AndroidBridge")

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(
                        view: WebView,
                        url: String
                    ) {
                        pageReady = true
                        view.tag = latestContent

                        view.evaluateJavascript(
                            "renderMath(${JSONObject.quote(latestContent)});",
                            null
                        )
                    }
                }

                loadUrl("file:///android_asset/math-renderer.html")
            }
        },
        update = { webView ->
            if (pageReady && webView.tag != content) {
                webView.tag = content

                webView.evaluateJavascript(
                    "renderMath(${JSONObject.quote(content)});",
                    null
                )
            }
        }
    )
}
