package com.mohit.shivarpan.ui.books

import com.mohit.shivarpan.core.Graph
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** किताब की PDF को फ़ोन की cache में एक बार उतारता है; दोबारा खोलने पर इंटरनेट नहीं लगता। */
object BookFiles {
    private const val MAX_CACHE_BYTES = 500L * 1024 * 1024

    suspend fun fetch(url: String, onProgress: (Float) -> Unit): File = withContext(Dispatchers.IO) {
        val dir = File(Graph.app.cacheDir, "books").apply { mkdirs() }
        val name = MessageDigest.getInstance("SHA-1").digest(url.toByteArray())
            .joinToString("") { "%02x".format(it) } + ".pdf"
        val target = File(dir, name)
        if (target.exists() && target.length() > 0) {
            target.setLastModified(System.currentTimeMillis())
            return@withContext target
        }

        val tmp = File(dir, "$name.part")
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            if (conn.responseCode !in 200..299) throw IOException("HTTP ${conn.responseCode}")
            val total = conn.contentLengthLong
            conn.inputStream.use { input ->
                tmp.outputStream().use { out ->
                    val buffer = ByteArray(64 * 1024)
                    var done = 0L
                    while (true) {
                        ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        out.write(buffer, 0, read)
                        done += read
                        if (total > 0) onProgress((done.toFloat() / total).coerceIn(0f, 1f))
                    }
                }
            }
            if (!tmp.renameTo(target)) throw IOException("फ़ाइल सहेजी नहीं जा सकी")
            prune(dir)
            target
        } finally {
            conn.disconnect()
            if (tmp.exists()) tmp.delete()
        }
    }

    /** cache 500 MB से बड़ी हो जाए तो सबसे पुरानी किताबें हटा देता है */
    private fun prune(dir: File) {
        val files = dir.listFiles()?.filter { it.isFile && it.name.endsWith(".pdf") } ?: return
        var total = files.sumOf { it.length() }
        if (total <= MAX_CACHE_BYTES) return
        for (f in files.sortedBy { it.lastModified() }) {
            if (total <= MAX_CACHE_BYTES) break
            total -= f.length()
            f.delete()
        }
    }
}
