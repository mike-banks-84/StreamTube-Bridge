package com.google.android.youtube

import android.app.Application
import com.google.android.material.color.DynamicColors

class BridgeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Applies Android 12+ wallpaper-extracted Material You dynamic colors across all activities
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
