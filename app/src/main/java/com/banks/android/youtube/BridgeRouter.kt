package com.banks.android.youtube

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

object BridgeRouter {

    fun extractUrl(incoming: Intent?): String? {
        if (incoming == null) return null

        if (incoming.action == Intent.ACTION_VIEW && incoming.data != null) {
            return incoming.data.toString()
        }

        if (incoming.action == Intent.ACTION_SEND && incoming.type == "text/plain") {
            val text = incoming.getStringExtra(Intent.EXTRA_TEXT)
            if (text != null && (text.contains("http://") || text.contains("https://"))) {
                return text
            }
        }

        return null
    }

    fun launch(context: Context, intent: Intent): Boolean {
        val target = findStreamTubeTarget(context) ?: return false
        val launchIntent = Intent(intent.action).apply {
            data = intent.data
            type = intent.type
            setClassName(target.packageName, target.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.extras?.let { putExtras(it) }
        }
        return try {
            context.startActivity(launchIntent)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun findStreamTubeTarget(context: Context): TargetApp? {
        val pm = context.packageManager
        val probeIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"))
        val handlers = pm.queryIntentActivities(probeIntent, PackageManager.MATCH_ALL)

        val targetPackages = setOf("org.smarttube.beta", "org.smarttube.stable")

        for (info in handlers) {
            val pkg = info.activityInfo.packageName
            if (pkg != context.packageName && (pkg in targetPackages || pkg.contains("smarttube", ignoreCase = true) || pkg.contains("streamtube", ignoreCase = true))) {
                return TargetApp(pkg, info.activityInfo.name)
            }
        }
        return null
    }

    data class TargetApp(val packageName: String, val activityName: String)
}
