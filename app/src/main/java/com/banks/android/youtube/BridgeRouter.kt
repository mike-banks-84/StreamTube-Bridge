package com.banks.android.youtube

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

data class TargetApp(val packageName: String, val activityName: String)

object BridgeRouter {

    private val PREFERRED_PACKAGES = listOf(
        "org.smarttube.phone",
        "org.smarttube.phone.beta"
    )

    fun findStreamTubeTarget(context: Context): TargetApp? {
        val pm = context.packageManager

        // Intent to query handlers for youtube urls
        val queryIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        val handlers = pm.queryIntentActivities(queryIntent, PackageManager.MATCH_DEFAULT_ONLY)

        // First pass: check for preferred package names
        for (pkgName in PREFERRED_PACKAGES) {
            for (info in handlers) {
                if (info.activityInfo.packageName == pkgName) {
                    return TargetApp(pkgName, info.activityInfo.name)
                }
            }
        }

        // Second pass: check installed packages directly if intent query didn't catch them
        for (pkgName in PREFERRED_PACKAGES) {
            try {
                val info = pm.getPackageInfo(pkgName, 0)
                val launchIntent = pm.getLaunchIntentForPackage(pkgName)
                if (launchIntent != null && launchIntent.component != null) {
                    return TargetApp(pkgName, launchIntent.component!!.className)
                }
            } catch (e: PackageManager.NameNotFoundException) {
                // Not installed
            }
        }

        return null
    }

    fun buildTargetIntent(target: TargetApp, originalIntent: Intent): Intent {
        val intent = Intent(originalIntent)
        intent.component = android.content.ComponentName(target.packageName, target.activityName)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return intent
    }

    fun routeIntent(context: Context, incomingIntent: Intent): Boolean {
        val target = findStreamTubeTarget(context) ?: return false
        val targetIntent = buildTargetIntent(target, incomingIntent)
        return try {
            context.startActivity(targetIntent)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun openTestVideo(context: Context): Boolean {
        val testIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        return routeIntent(context, testIntent)
    }
}
