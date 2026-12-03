package com.example.course.ui

import android.view.ViewGroup
import android.webkit.WebView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import com.example.course.data.PhetSimCache
import com.example.ui.components.EditorialCard
import com.example.ui.math.WebContent

/**
 * A sandboxed WebView: JavaScript on, no file/content access, every request answered by [CourseWebHost]
 * (bundled JSXGraph pages, the cached PhET file, and nothing else). Not created under Robolectric.
 */
@Composable
private fun SandboxedWebView(url: String, phet: PhetSimCache, modifier: Modifier, tag: String) {
    if (!WebContent.enabled) {
        Box(Modifier.fillMaxWidth().height(48.dp).testTag("${tag}_placeholder"))
        return
    }
    var view by remember { mutableStateOf<WebView?>(null) }
    AndroidView(
        modifier = modifier.testTag(tag),
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                CourseWebHost.configure(this, phet)
                loadUrl(url)
                view = this
            }
        }
    )
    DisposableEffect(Unit) { onDispose { view?.apply { stopLoading(); destroy() }; view = null } }
}

/**
 * Full-screen host for an interactive page, so dragging shapes never fights with the lesson's scrolling.
 * Back or Close returns to the lesson exactly where it was.
 */
@Composable
private fun WebDialog(title: String, url: String, credit: String, phet: PhetSimCache, tag: String, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Surface(Modifier.fillMaxSize().testTag("${tag}_dialog"), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = onClose, modifier = Modifier.testTag("${tag}_close")) { Text("Close") }
                }
                SandboxedWebView(url, phet, Modifier.fillMaxWidth().weight(1f), tag)
                Text(credit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
    }
}

/** A bundled JSXGraph page (works offline). */
@Composable
fun JsxBlockView(page: String, title: String?, intro: String?, phet: PhetSimCache, buttonLabel: String = "Open interactive diagram") {
    var open by rememberSaveable(page) { mutableStateOf(false) }
    EditorialCard(modifier = Modifier.testTag("jsx_block")) {
        Text(title ?: "Interactive diagram", style = MaterialTheme.typography.titleSmall)
        intro?.let { Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp)) }
        Button(onClick = { open = true }, modifier = Modifier.padding(top = 8.dp).testTag("jsx_open_${page.substringBefore('.')}")) { Text(buttonLabel) }
        Text(JSX_CREDIT, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp))
    }
    if (open) WebDialog(title ?: "Interactive diagram", CourseWebHost.jsxUrl(page), JSX_CREDIT, phet, "jsx_web") { open = false }
}

const val JSX_CREDIT = "Works offline. Drawn with JSXGraph (MIT license)."

/**
 * The optional PhET sim. Nothing is downloaded until the learner taps Download; after that it is kept
 * on the phone and opens offline. Analytics and update checks are blocked by [CourseWebHost].
 */
@Composable
fun PhetCard(
    sim: PhetSimCache.Sim,
    intro: String?,
    status: PhetStatus,
    progress: Float,
    phet: PhetSimCache,
    onDownload: () -> Unit
) {
    var open by rememberSaveable { mutableStateOf(false) }
    EditorialCard(modifier = Modifier.testTag("phet_card")) {
        Text("Optional: ${sim.title} simulation", style = MaterialTheme.typography.titleSmall)
        intro?.let { Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp)) }
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            when (status) {
                PhetStatus.NOT_DOWNLOADED, PhetStatus.FAILED -> {
                    if (status == PhetStatus.FAILED) Text(
                        "Couldn't download it. Check your internet connection and try again. The rest of the lesson works offline.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("phet_failed")
                    )
                    Text("One-time download, about 1.3 MB. After that it works offline.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = onDownload, modifier = Modifier.testTag("phet_download")) {
                        Text(if (status == PhetStatus.FAILED) "Try again" else "Download simulation")
                    }
                }
                PhetStatus.DOWNLOADING -> {
                    Text("Downloading…", style = MaterialTheme.typography.bodySmall)
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().testTag("phet_progress"))
                }
                PhetStatus.READY -> {
                    Text("Downloaded. Works offline.", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { open = true }, modifier = Modifier.testTag("phet_open")) { Text("Open simulation") }
                }
            }
            Text(sim.attribution, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("phet_attribution"))
        }
    }
    if (open && status == PhetStatus.READY) WebDialog(sim.title, CourseWebHost.phetUrl(sim), sim.attribution, phet, "phet_web") { open = false }
}
