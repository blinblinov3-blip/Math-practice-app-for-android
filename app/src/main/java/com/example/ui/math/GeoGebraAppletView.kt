package com.example.ui.math

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.domain.packs.GeoGebraApplet
import com.example.ui.components.EditorialCard
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

/**
 * A pack's GeoGebra construction inside a lesson. It only ever appears in lessons (never next to a
 * practice question), so it cannot give away an answer before Check Answer.
 *
 * GeoGebra's HTML5 app is loaded from geogebra.org when the device is online. Offline (or if it
 * does not start within 12 seconds) the card shows the applet's written description instead. The
 * construction is opened only after the learner taps "Open interactive", so a lesson never makes
 * a network request on its own.
 */
@Composable
fun GeoGebraAppletCard(applet: GeoGebraApplet, modifier: Modifier = Modifier) {
    var open by rememberSaveable(applet.id) { mutableStateOf(false) }
    var status by remember(applet.id) { mutableStateOf(GgbStatus.IDLE) }
    EditorialCard(modifier = modifier.testTag("geogebra_${applet.id}")) {
        Text(applet.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(applet.caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        val canLoad = WebContent.enabled
        if (open && canLoad && status != GgbStatus.FAILED) {
            LaunchedEffect(applet.id) {
                delay(12_000)
                if (status != GgbStatus.READY) status = GgbStatus.FAILED
            }
            Box(
                Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(10.dp))
                    .semantics { contentDescription = "Interactive diagram. ${applet.fallbackText}" }
            ) {
                AndroidView(
                    factory = { ctx -> GeoGebraWeb.create(ctx, applet, onReady = { status = GgbStatus.READY }, onFailed = { status = GgbStatus.FAILED }) },
                    onRelease = { it.destroy() },
                    modifier = Modifier.fillMaxWidth().height(300.dp)
                )
            }
        } else {
            Text(
                applet.fallbackText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .padding(12.dp)
                    .testTag("geogebra_fallback_${applet.id}")
            )
            if (status == GgbStatus.FAILED) {
                Text(
                    "The interactive version needs an internet connection. This description shows the same idea.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (canLoad && status != GgbStatus.FAILED) {
                TextButton(onClick = { open = true; status = GgbStatus.LOADING }, modifier = Modifier.testTag("geogebra_open_${applet.id}")) {
                    Text("Open interactive")
                }
            }
        }
    }
}

private enum class GgbStatus { IDLE, LOADING, READY, FAILED }

private object GeoGebraWeb {
    private const val DEPLOY = "https://www.geogebra.org/apps/deployggb.js"

    @SuppressLint("SetJavaScriptEnabled")
    fun create(context: android.content.Context, applet: GeoGebraApplet, onReady: () -> Unit, onFailed: () -> Unit): WebView {
        val main = Handler(Looper.getMainLooper())
        val view = WebView(context)
        view.setBackgroundColor(AndroidColor.WHITE)
        view.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            setSupportZoom(false)
        }
        view.addJavascriptInterface(object {
            @JavascriptInterface fun loaded() = main.post(onReady).let { }
            @JavascriptInterface fun failed() = main.post(onFailed).let { }
        }, "AndroidGgb")
        view.webViewClient = object : WebViewClient() {
            // Never navigate away from the applet (links, ads, sign-in pages).
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame || request.url.toString() == DEPLOY) main.post(onFailed)
            }
        }
        val params = JSONObject()
            .put("appName", applet.appName)
            .put("width", 360).put("height", 300)
            .put("scaleContainerClass", "wrap")
            .put("showToolBar", false).put("showMenuBar", false)
            .put("showAlgebraInput", applet.showAlgebraInput)
            .put("showResetIcon", true).put("enableShiftDragZoom", true)
            .put("enableRightClick", false).put("enableLabelDrags", false)
            .put("showZoomButtons", false).put("useBrowserForJS", false)
        val commands = JSONArray(applet.commands).toString()
        val html = """
            <!DOCTYPE html><html><head><meta name="viewport" content="width=device-width, initial-scale=1">
            <style>html,body{margin:0;padding:0;overflow:hidden}.wrap{width:100vw;height:100vh}</style>
            <script src="$DEPLOY" onerror="AndroidGgb.failed()"></script></head>
            <body><div class="wrap"><div id="ggb"></div></div><script>
            try {
              var params = $params;
              params.appletOnLoad = function (api) {
                var cmds = $commands;
                for (var i = 0; i < cmds.length; i++) { api.evalCommand(cmds[i]); }
                AndroidGgb.loaded();
              };
              new GGBApplet(params, true).inject('ggb');
            } catch (e) { AndroidGgb.failed(); }
            </script></body></html>
        """.trimIndent()
        view.loadDataWithBaseURL("https://www.geogebra.org/", html, "text/html", "utf-8", null)
        return view
    }
}
