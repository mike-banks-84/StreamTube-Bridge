package com.banks.android.youtube

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

object BridgeRouter {

    // Primary targets: StreamTube (phone port of SmartTube)
    // https://github.com/shreyas-bangera/streamtube
    // From smarttubetv/build.gradle productFlavors.stphone:
    //   applicationId phoneBeta ? "org.smarttube.phone.beta" : "org.smarttube.phone"
    private val PREFERRED_PACKAGES = listOf(
        "org.smarttube.phone",          // StreamTube (stable)
        "org.smarttube.phone.beta",     // StreamTube Beta
        "org.smarttube.beta",
        "org.smarttube.stable",
        "org.smarttube.next",
        "org.schabi.newpipe"
    )

    fun routeIntent(context: Context, incoming: Intent?): Boolean {
        val targetUrl = extractUrl(incoming) ?: return false
        val streamTubeTarget = findStreamTubeTarget(context) ?: return false

        val launchIntent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)).apply {
            setPackage(streamTubeTarget.packageName)
            streamTubeTarget.activityName?.let {
                setClassName(streamTubeTarget.packageName, it)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            context.startActivity(launchIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openTestVideo(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        return routeIntent(context, intent)
    }

    fun launch(context: Context, intent: Intent): Boolean {
        return routeIntent(context, intent)
    }

    fun extractUrl(incoming: Intent?): String? {
        if (incoming == null) return null

        if (incoming.action == Intent.ACTION_VIEW && incoming.data != null) {
            return incoming.data.toString()
        }

        if (incoming.action == Intent.ACTION_SEND && incoming.type == "text/plain") {
            val text = incoming.getStringExtra(Intent.EXTRA_TEXT) ?: return null
            val urlRegex = Regex("""https?://[^\s]+""")
            return urlRegex.find(text)?.value
        }

        // Fallback for other cases that still carry a URL
        val dataStr = incoming.dataString
        if (dataStr != null && (dataStr.startsWith("http://") || dataStr.startsWith("https://"))) {
            return dataStr
        }
        val text = incoming.getStringExtra(Intent.EXTRA_TEXT)
        if (text != null) {
            val urlRegex = Regex("""https?://[^\s]+""")
            return urlRegex.find(text)?.value
        }

        return null
    }

    fun findStreamTubeTarget(context: Context): TargetApp? {
        val pm = context.packageManager
        val probeIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"))
        val handlers = pm.queryIntentActivities(probeIntent, PackageManager.MATCH_ALL)

        // First pass: prefer exact known StreamTube / preferred packages in order
        for (preferred in PREFERRED_PACKAGES) {
            for (info in handlers) {
                val pkg = info.activityInfo.packageName
                if (pkg == preferred && pkg != context.packageName) {
                    return TargetApp(pkg, info.activityInfo.name)
                }
            }
        }

        // Second pass: any package that looks like StreamTube / SmartTube
        for (info in handlers) {
            val pkg = info.activityInfo.packageName
            if (pkg != context.packageName &&
                (pkg.contains("streamtube", ignoreCase = true) ||
                        pkg.contains("smarttube", ignoreCase = true))
            ) {
                return TargetApp(pkg, info.activityInfo.name)
            }
        }

        return null
    }

    data class TargetApp(val packageName: String, val activityName: String?)
}
