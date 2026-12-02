package com.example.ui.math

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.domain.math.MathMarkup
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream

/**
 * Text that may contain math markup (`$\frac{1}{2}bh$`). Plain text is a normal [Text]. Math is
 * typeset offline by KaTeX in a pooled WebView; until it is ready, if it fails, or where WebViews
 * cannot draw (tests), the plain-text form is shown. Screen readers always get [MathMarkup.spoken].
 *
 * [formula] = true treats a plain formula line ("A = ½ × b × h") as math too.
 */
@Composable
fun MathText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    formula: Boolean = false,
    center: Boolean = false
) {
    val source = remember(text, formula) {
        if (formula) MathMarkup.formulaToLatex(text)?.let { "\$$it\$" } ?: text else text
    }
    if (!MathMarkup.hasMath(source)) {
        Text(text, modifier = modifier, style = style, color = color, fontWeight = fontWeight, textAlign = if (center) TextAlign.Center else null)
        return
    }
    val fallback = if (formula && !MathMarkup.hasMath(text)) text else MathMarkup.plain(source)
    val spoken = remember(source) { MathMarkup.spoken(source) }
    val resolvedColor = if (color != Color.Unspecified) color else style.color.takeIf { it != Color.Unspecified } ?: LocalContentColor.current
    if (!WebContent.enabled) {
        Text(
            fallback,
            modifier = modifier.semantics { contentDescription = spoken },
            style = style, color = resolvedColor, fontWeight = fontWeight,
            textAlign = if (center) TextAlign.Center else null
        )
        return
    }
    var heightPx by remember(source) { mutableStateOf<Int?>(null) }
    var failed by remember(source) { mutableStateOf(false) }
    val density = LocalDensity.current
    val fontPx = (if (style.fontSize.isSpecified) style.fontSize else 16.sp).value
    Box(modifier.clearAndSetSemantics { contentDescription = spoken }) {
        if (heightPx == null || failed) {
            Text(fallback, style = style, color = resolvedColor, fontWeight = fontWeight, textAlign = if (center) TextAlign.Center else null)
        }
        if (!failed) {
            AndroidView(
                factory = { ctx -> KatexPool.acquire(ctx) },
                update = { view ->
                    KatexPool.render(view, source, resolvedColor.toArgb(), fontPx, center,
                        onHeight = { px -> heightPx = px },
                        onFailed = { failed = true })
                },
                onRelease = { KatexPool.release(it) },
                modifier = Modifier.fillMaxWidth().height(with(density) { (heightPx ?: 0).toDp() })
            )
        }
    }
}

/**
 * A small pool of WebViews with the KaTeX page already loaded, so showing math does not pay
 * WebView start-up each time (the main source of jank). Nothing is ever fetched from the network.
 */
object KatexPool {
    private const val PAGE = "file:///android_asset/katex/render.html"
    private const val MAX_IDLE = 4
    private val idle = ArrayDeque<WebView>()
    private val main = Handler(Looper.getMainLooper())

    private class State {
        var ready = false
        var pending: String? = null
        var lastSource: String? = null
        var requestId = 0
        var onHeight: ((Int) -> Unit)? = null
        var onFailed: (() -> Unit)? = null
    }

    private val WebView.state: State get() = tag as State

    /** Creates a couple of WebViews when the main thread is idle, so the first formula appears quickly. */
    fun prewarm(context: Context, count: Int = 2) {
        if (!WebContent.enabled) return
        Looper.myQueue().addIdleHandler {
            repeat((count - idle.size).coerceAtLeast(0)) { idle.addLast(create(context.applicationContext)) }
            false
        }
    }

    fun acquire(context: Context): WebView =
        (idle.removeFirstOrNull() ?: create(context.applicationContext)).also { (it.parent as? ViewGroup)?.removeView(it) }

    fun release(view: WebView) {
        view.state.apply { onHeight = null; onFailed = null; pending = null; lastSource = null }
        (view.parent as? ViewGroup)?.removeView(view)
        if (idle.size < MAX_IDLE) idle.addLast(view) else view.destroy()
    }

    fun render(view: WebView, source: String, argb: Int, px: Float, center: Boolean, onHeight: (Int) -> Unit, onFailed: () -> Unit) {
        val s = view.state
        s.onHeight = onHeight
        s.onFailed = onFailed
        if (s.lastSource == source) return
        s.lastSource = source
        s.requestId++
        val parts = JSONArray()
        MathMarkup.segments(source).forEach { seg ->
            when (seg) {
                is MathMarkup.Segment.Text -> parts.put(JSONObject().put("t", seg.text))
                is MathMarkup.Segment.Math -> parts.put(JSONObject().put("m", seg.latex))
            }
        }
        val color = String.format("#%06X", 0xFFFFFF and argb)
        val req = JSONObject().put("id", s.requestId).put("parts", parts).put("color", color).put("px", px).put("center", center).toString()
        val js = "render(${JSONObject.quote(req)})"
        if (s.ready) view.evaluateJavascript(js, null) else s.pending = js
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun create(context: Context): WebView {
        val view = WebView(context)
        val state = State()
        view.tag = state
        view.setBackgroundColor(AndroidColor.TRANSPARENT)
        view.isVerticalScrollBarEnabled = false
        view.isHorizontalScrollBarEnabled = false
        view.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        view.settings.apply {
            javaScriptEnabled = true
            blockNetworkLoads = true
            allowFileAccess = false
            allowContentAccess = false
            domStorageEnabled = false
            setSupportZoom(false)
        }
        view.addJavascriptInterface(object {
            @JavascriptInterface fun ready() = main.post {
                state.ready = true
                state.pending?.let { view.evaluateJavascript(it, null) }
                state.pending = null
            }.let { }
            @JavascriptInterface fun measured(id: Int, cssHeight: Int) = main.post {
                if (id == state.requestId) state.onHeight?.invoke((cssHeight * view.resources.displayMetrics.density).toInt())
            }.let { }
            @JavascriptInterface fun failed(id: Int, message: String) = main.post {
                if (id == state.requestId) state.onFailed?.invoke()
            }.let { }
        }, "AndroidMath")
        view.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                val url = request.url.toString()
                return if (url.startsWith("file:///android_asset/katex/")) null
                else WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
            }
        }
        view.loadUrl(PAGE)
        return view
    }
}

