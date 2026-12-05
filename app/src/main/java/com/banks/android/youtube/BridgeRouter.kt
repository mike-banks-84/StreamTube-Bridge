package com.banks.android.youtube

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log

data class TargetApp(
    val packageName: String,
    val activityName: String
)

object BridgeRouter {
    private const val TAG = "BridgeRouter"

    // Primary targets: StreamTube (phone port of SmartTube)
    // Stable: org.smarttube.phone
    // Beta: org.smarttube.phone.beta
    private val PREFERRED_PACKAGES = listOf(
        "org.smarttube.phone",       // StreamTube stable
        "org.smarttube.phone.beta"   // StreamTube beta
    )

    fun findStreamTubeTarget(context: Context): TargetApp? {
        val pm = context.packageManager
        val probeIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"))
        val handlers = pm.queryIntentActivities(probeIntent, PackageManager.MATCH_ALL)

        if (handlers.isEmpty()) {
            Log.w(TAG, "No app handlers returned for probe intent")
            return null
        }

        // First pass: try preferred StreamTube packages in order
        for (pkg in PREFERRED_PACKAGES) {
            val match = handlers.firstOrNull { it.activityInfo.packageName == pkg }
            if (match != null) {
                return TargetApp(pkg, match.activityInfo.name)
            }
        }

        // Second pass: any package matching "streamtube"
        for (info in handlers) {
            val pkg = info.activityInfo.packageName
            if (pkg != context.packageName && pkg.contains("streamtube", ignoreCase = true)) {
                return TargetApp(pkg, info.activityInfo.name)
            }
        }

        return null
    }

    fun buildTargetIntent(target: TargetApp, originalIntent: Intent): Intent {
        val newIntent = Intent(originalIntent.action ?: Intent.ACTION_VIEW)
        newIntent.data = originalIntent.data
        newIntent.setClassName(target.packageName, target.activityName)
        newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return newIntent
    }
}
