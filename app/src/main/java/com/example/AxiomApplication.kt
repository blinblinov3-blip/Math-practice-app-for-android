package com.example

import android.app.Application
import com.example.notifications.NotificationHelper
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AxiomApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        // The algebra engine loads on its own low-priority thread a few seconds after launch, so it
        // never competes with the first frame. Until it is ready, grading uses the exact engine.
        com.example.domain.math.engine.MathEngines.symbolic =
            com.example.domain.math.engine.SymjaEngine().start(delayMillis = 3000L)
    }
}
