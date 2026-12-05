package com.banks.android.youtube

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

object BridgeRouter {
    val TARGET_PACKAGES = listOf(
        "org.smarttube.phone",
        "org.smarttube.phone.beta"
    )

    fun getTargetPackage(context: Context): String? {
        val pm = context.packageManager
        for (pkg in TARGET_PACKAGES) {
            try {
                pm.getPackageInfo(pkg, 0)
                return pkg
            } catch (_: PackageManager.NameNotFoundException) {
            }
        }
        return null
    }

    fun handleIntent(context: Context, intent: Intent): Boolean {
        val targetPackage = getTargetPackage(context) ?: return false
        val targetUri = normalizeIntentToUri(intent) ?: return false

        val launchIntent = Intent(Intent.ACTION_VIEW, targetUri).apply {
            setPackage(targetPackage)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            context.startActivity(launchIntent)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun normalizeIntentToUri(intent: Intent): Uri? {
        val action = intent.action ?: return intent.data?.let { normalizeUri(it) }
        return when (action) {
            Intent.ACTION_VIEW -> {
                val uri = intent.data ?: return null
                normalizeUri(uri)
            }
            Intent.ACTION_SEND -> {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return null
                extractAndNormalizeUrl(sharedText)
            }
            "android.media.action.MEDIA_PLAY_FROM_SEARCH" -> {
                val query = intent.getStringExtra(SearchManager.QUERY)
                    ?: intent.getStringExtra(Intent.EXTRA_TEXT)
                    ?: intent.getStringExtra("query")
                if (!query.isNullOrBlank()) {
                    Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(query)}")
                } else {
                    intent.data?.let { normalizeUri(it) }
                }
            }
            else -> intent.data?.let { normalizeUri(it) }
        }
    }

    fun normalizeUri(uri: Uri): Uri {
        val scheme = uri.scheme?.lowercase() ?: return uri
        val host = uri.host?.lowercase() ?: ""

        when (scheme) {
            "vnd.youtube", "vnd.youtube.launch" -> {
                val cleanPath = uri.schemeSpecificPart.orEmpty().removePrefix("//")
                return if (cleanPath.startsWith("www.youtube.com/") || cleanPath.startsWith("youtube.com/") || cleanPath.startsWith("m.youtube.com/") || cleanPath.startsWith("music.youtube.com/")) {
                    val httpsUrl = "https://" + cleanPath.replaceFirst(Regex("^music\\.youtube\\.com"), "www.youtube.com")
                    Uri.parse(httpsUrl)
                } else if (cleanPath.startsWith("watch?") || cleanPath.startsWith("results?") || cleanPath.startsWith("channel/") || cleanPath.startsWith("playlist?") || cleanPath.startsWith("user/")) {
                    Uri.parse("https://www.youtube.com/$cleanPath")
                } else if (cleanPath.contains("v=")) {
                    Uri.parse("https://www.youtube.com/watch?${cleanPath.substringAfter("?")}")
                } else if (cleanPath.isNotEmpty() && !cleanPath.contains("/")) {
                    Uri.parse("https://www.youtube.com/watch?v=$cleanPath")
                } else if (cleanPath.isNotEmpty()) {
                    Uri.parse("https://www.youtube.com/$cleanPath")
                } else {
                    Uri.parse("https://www.youtube.com/")
                }
            }
            "http", "https" -> {
                if (host == "music.youtube.com") {
                    val encodedPath = uri.encodedPath ?: ""
                    val query = uri.encodedQuery
                    val queryString = if (!query.isNullOrEmpty()) "?$query" else ""
                    return Uri.parse("https://www.youtube.com$encodedPath$queryString")
                }
            }
        }
        return uri
    }

    fun extractAndNormalizeUrl(text: String): Uri? {
        val urlRegex = Regex("""https?://[^\s]+""", RegexOption.IGNORE_CASE)
        val match = urlRegex.find(text)
        if (match != null) {
            var urlStr = match.value
            urlStr = urlStr.trimEnd('.', ',', ')', ']', ';')
            val uri = Uri.parse(urlStr)
            return normalizeUri(uri)
        }
        if (text.isNotBlank()) {
            return Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(text.trim())}")
        }
        return null
    }
}
