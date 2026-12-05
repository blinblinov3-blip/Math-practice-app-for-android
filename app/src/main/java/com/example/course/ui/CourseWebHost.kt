package com.example.course.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.course.data.PhetSimCache
import java.io.ByteArrayInputStream
import java.io.File

/**
 * Serves course web content to a WebView from a private, made-up origin (https://course.local/…), so pages run
 * with normal https semantics but never touch the network:
 *  - /jsx/…   -> bundled assets under course/jsx/ (JSXGraph pages and the JSXGraph library);
 *  - /phet/…  -> the downloaded PhET sim file in the app's private storage;
 *  - anything else (any other host or path: analytics such as phet.colorado.edu/yotta pixel images or
 *    googletagmanager.com, update checks, fonts) gets an empty 403 response and is never fetched.
 * Links that try to navigate the page elsewhere are refused too.
 */
object CourseWebHost {
    const val ORIGIN = "https://course.local"

    sealed interface Route {
        data class Asset(val path: String) : Route
        data class PhetFile(val sim: PhetSimCache.Sim) : Route
        data object Blocked : Route
    }

    val sims = listOf(PhetSimCache.AREA_BUILDER)

    fun jsxUrl(page: String) = "$ORIGIN/jsx/$page"

    /** PhET's own switch to turn off its "yotta" usage pings and update checks; requests are blocked regardless. */
    fun phetUrl(sim: PhetSimCache.Sim) = "$ORIGIN/phet/${sim.fileName}?yotta=false"

    fun route(url: String): Route {
        val u = runCatching { java.net.URI(url) }.getOrNull() ?: return Route.Blocked
        if (u.scheme != "https" || u.host != "course.local" || u.port != -1 || u.userInfo != null) return Route.Blocked
        val path = u.path ?: return Route.Blocked
        if (path.contains("..")) return Route.Blocked
        if (path.startsWith("/jsx/") && path.length > 5) return Route.Asset("course/jsx/" + path.removePrefix("/jsx/"))
        if (path.startsWith("/phet/")) sims.firstOrNull { "/phet/${it.fileName}" == path }?.let { return Route.PhetFile(it) }
        return Route.Blocked
    }

    private fun mime(path: String) = when {
        path.endsWith(".html") -> "text/html"
        path.endsWith(".js") -> "application/javascript"
        path.endsWith(".css") -> "text/css"
        path.endsWith(".svg") -> "image/svg+xml"
        else -> "application/octet-stream"
    }

    /**
     * Content-Security-Policy sent with every page: scripts, styles, images and connections may only come from
     * the page itself (inline, data: and blob: are allowed because the bundled pages and PhET's single-file sim
     * need them). A second guard in case any request ever escaped [WebViewClient.shouldInterceptRequest].
     */
    const val CSP = "default-src 'self' 'unsafe-inline' 'unsafe-eval' data: blob:; connect-src 'self'; img-src 'self' data: blob:; " +
        "media-src 'self' data: blob:; font-src 'self' data:; frame-src 'none'; object-src 'none'; form-action 'none'"

    private fun ok(mime: String, stream: java.io.InputStream) =
        WebResourceResponse(mime, "utf-8", 200, "OK", mapOf("Content-Security-Policy" to CSP, "Cache-Control" to "no-store"), stream)

    fun respond(context: Context, url: String, phet: PhetSimCache): WebResourceResponse = when (val r = route(url)) {
        is Route.Asset -> runCatching { ok(mime(r.path), context.assets.open(r.path)) }.getOrElse { blocked() }
        is Route.PhetFile -> phet.cached(r.sim)?.let { ok("text/html", it.inputStream()) } ?: blocked()
        Route.Blocked -> blocked()
    }

    private fun blocked() = WebResourceResponse("text/plain", "utf-8", 403, "Blocked", emptyMap(), ByteArrayInputStream(ByteArray(0)))

    fun phetDir(context: Context) = File(context.filesDir, "phet")

    @Volatile
    private var serviceWorkersBlocked = false

    /** Service workers would bypass the WebView client; refuse all of their network requests. */
    private fun blockServiceWorkers() {
        if (serviceWorkersBlocked) return
        runCatching {
            val c = android.webkit.ServiceWorkerController.getInstance()
            c.serviceWorkerWebSettings.blockNetworkLoads = true
            c.setServiceWorkerClient(object : android.webkit.ServiceWorkerClient() {
                override fun shouldInterceptRequest(request: WebResourceRequest): WebResourceResponse = blocked()
            })
        }
        serviceWorkersBlocked = true
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun configure(webView: WebView, phet: PhetSimCache) {
        blockServiceWorkers()
        webView.setBackgroundColor(Color.TRANSPARENT)
        // Drags on a diagram must never start a text selection or open the Copy/Share toolbar (8.0 bug).
        webView.isLongClickable = false
        webView.isHapticFeedbackEnabled = false
        webView.setOnLongClickListener { true }
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            setGeolocationEnabled(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            cacheMode = WebSettings.LOAD_NO_CACHE
            builtInZoomControls = false
            mediaPlaybackRequiresUserGesture = true
        }
        val ctx = webView.context.applicationContext
        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse =
                respond(ctx, request.url.toString(), phet)

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                route(request.url.toString()) is Route.Blocked
        }
    }
}
