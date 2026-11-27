package com.mohit.shivarpan.data

import android.content.pm.PackageManager
import android.os.Build
import android.text.Html
import com.mohit.shivarpan.BuildConfig
import com.mohit.shivarpan.core.Graph
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

class MissingYouTubeKeyException : Exception("YOUTUBE_API_KEY खाली है")

/** YouTube Data API v3 (सिर्फ़ खोज/metadata)। वीडियो चलाना official IFrame player से होता है। */
class YouTubeApi {
    data class Item(val videoId: String, val title: String, val channel: String, val thumb: String)

    suspend fun search(query: String, max: Int = 15): List<Item> = withContext(Dispatchers.IO) {
        val key = BuildConfig.YOUTUBE_API_KEY
        if (key.isBlank()) throw MissingYouTubeKeyException()

        val q = URLEncoder.encode(query, "UTF-8")
        val url = URL(
            "https://www.googleapis.com/youtube/v3/search?part=snippet&type=video" +
                "&videoEmbeddable=true&maxResults=$max&q=$q&key=$key"
        )
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 10_000
            conn.readTimeout = 15_000
            // Android-app तक restrict की गई key के लिए ये दोनों header ज़रूरी हैं
            conn.setRequestProperty("X-Android-Package", Graph.app.packageName)
            certSha1()?.let { conn.setRequestProperty("X-Android-Cert", it) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IOException("YouTube API त्रुटि $code")

            val items = JSONObject(body).optJSONArray("items") ?: return@withContext emptyList()
            buildList {
                for (i in 0 until items.length()) {
                    val o = items.getJSONObject(i)
                    val videoId = o.optJSONObject("id")?.optString("videoId").orEmpty()
                    if (videoId.isBlank()) continue
                    val sn = o.optJSONObject("snippet") ?: continue
                    add(
                        Item(
                            videoId = videoId,
                            title = Html.fromHtml(sn.optString("title"), Html.FROM_HTML_MODE_LEGACY).toString(),
                            channel = sn.optString("channelTitle"),
                            thumb = sn.optJSONObject("thumbnails")?.optJSONObject("medium")?.optString("url").orEmpty()
                        )
                    )
                }
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun certSha1(): String? = runCatching {
        val pm = Graph.app.packageManager
        val pkg = Graph.app.packageName
        val bytes: ByteArray? = if (Build.VERSION.SDK_INT >= 28) {
            pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
                .signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES).signatures?.firstOrNull()?.toByteArray()
        }
        bytes?.let {
            MessageDigest.getInstance("SHA-1").digest(it).joinToString("") { b -> "%02X".format(b) }
        }
    }.getOrNull()
}
