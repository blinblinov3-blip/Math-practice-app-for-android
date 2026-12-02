package com.example.ui.math

import android.os.Build

/** Whether WebView-based content (KaTeX math, GeoGebra) is drawn. Off under Robolectric, where WebView cannot render. */
object WebContent {
    @Volatile
    var enabled: Boolean = Build.FINGERPRINT != "robolectric"
}
