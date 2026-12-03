package com.google.android.youtube

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

object BridgeRouter {

    data class TargetApp(
        val packageName: String,
        val label: String
    )

    fun extractYoutubeUri(incoming: Intent?): Uri? {
        if (incoming == null) return null

        if (incoming.action == Intent.ACTION_VIEW && incoming.data != null) {
            return incoming.data
        }

        if (incoming.action == Intent.ACTION_SEND && incoming.type == "text/plain") {
            val sharedText = incoming.getStringExtra(Intent.EXTRA_TEXT) ?: return null
            val regex = "(https?://(?:www\\.|m\\.|music\\.)?(?:youtube\\.com|youtu\\.be)/[^\\s]+)".toRegex()
            val match = regex.find(sharedText)?.value
            if (match != null) {
                return Uri.parse(match)
            }
        }
        return null
    }

    fun findStreamTubeTarget(context: Context): TargetApp? {
        val pm = context.packageManager
        val probeIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        val handlers = pm.queryIntentActivities(probeIntent, PackageManager.MATCH_DEFAULT_ONLY)

        for (info in handlers) {
            val pkg = info.activityInfo.packageName
            if (pkg != context.packageName) {
                if (pkg.contains("streamtube", ignoreCase = true) ||
                    pkg.contains("smarttube", ignoreCase = true) ||
                    pkg.contains("teamsmart", ignoreCase = true)
                ) {
                    val label = info.loadLabel(pm).toString()
                    return TargetApp(pkg, label)
                }
            }
        }

        val fallback = handlers.firstOrNull { it.activityInfo.packageName != context.packageName }
        return fallback?.let {
            TargetApp(it.activityInfo.packageName, it.loadLabel(pm).toString())
        }
    }

    fun forwardToStreamTube(context: Context, uri: Uri) {
        val viewIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val target = findStreamTubeTarget(context)
        if (target != null) {
            viewIntent.setPackage(target.packageName)
            context.startActivity(viewIntent)
        } else {
            val chooser = Intent.createChooser(viewIntent, "Open with StreamTube").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}
