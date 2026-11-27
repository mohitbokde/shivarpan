package com.mohit.shivarpan.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.mohit.shivarpan.core.Graph
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** सिर्फ़ Admin के काम। Rules में भी यही सुरक्षा है, इसलिए कोई दूसरा यूज़र इन्हें चला नहीं सकता। */
class AdminRepository {
    private val db get() = FirebaseFirestore.getInstance()

    suspend fun list(path: String): List<Pair<String, Map<String, Any?>>> =
        db.collection(path).limit(300).get().await().documents.map { it.id to (it.data ?: emptyMap()) }

    suspend fun get(path: String, id: String): Map<String, Any?>? =
        db.collection(path).document(id).get().await().data

    /** id == null हो तो नया दस्तावेज़ (auto-ID); वरना उसी ID पर लिखता/बदलता है। */
    suspend fun save(path: String, id: String?, data: Map<String, Any?>) {
        val payload = data + ("ts" to FieldValue.serverTimestamp())
        if (id == null) db.collection(path).add(payload).await()
        else db.collection(path).document(id).set(payload, SetOptions.merge()).await()
    }

    suspend fun delete(path: String, id: String) {
        db.collection(path).document(id).delete().await()
    }

    suspend fun users(): List<UserProfile> =
        db.collection("users").get().await().documents.map { it.toUserProfile() }

    /** फ़ाइल (PDF/चित्र) को Firebase Storage में चढ़ाकर डाउनलोड-लिंक लौटाता है। */
    suspend fun upload(uri: Uri, folder: String, onProgress: (Float) -> Unit): String {
        val name = displayName(Graph.app, uri)
        val ref = FirebaseStorage.getInstance().reference.child("$folder/${System.currentTimeMillis()}_$name")
        val task = ref.putFile(uri)
        task.addOnProgressListener { snap ->
            if (snap.totalByteCount > 0) onProgress(snap.bytesTransferred.toFloat() / snap.totalByteCount)
        }
        task.await()
        return ref.downloadUrl.await().toString()
    }

    private fun displayName(ctx: Context, uri: Uri): String {
        var name: String? = null
        runCatching {
            ctx.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (i >= 0 && c.moveToFirst()) name = c.getString(i)
            }
        }
        val safe = (name ?: "file").replace(Regex("[^A-Za-z0-9._-]"), "_").trim('_')
        return safe.ifBlank { "file" }
    }

    /** seed की JSON फ़ाइलों के प्रारंभिक डेटा को Firestore में डालता है (जो पहले से है उसे छूता नहीं)। */
    suspend fun seedSamples(): Int = withContext(Dispatchers.IO) {
        var written = 0
        val files = listOf("deities.json" to "deities", "temples.json" to "temples", "quizzes.json" to "quizzes")
        for ((file, collection) in files) {
            val text = Graph.app.assets.open("seed/$file").bufferedReader().use { it.readText() }
            val arr = JSONArray(text)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val ref = db.collection(collection).document(obj.getString("id"))
                if (!ref.get().await().exists()) {
                    ref.set(obj.toMap() + ("ts" to FieldValue.serverTimestamp())).await()
                    written++
                }
            }
        }
        written
    }

    private fun JSONObject.toMap(): Map<String, Any?> = keys().asSequence().associateWith { unwrap(get(it)) }

    private fun unwrap(v: Any?): Any? = when (v) {
        is JSONObject -> v.toMap()
        is JSONArray -> (0 until v.length()).map { unwrap(v.get(it)) }
        JSONObject.NULL -> null
        else -> v
    }
}
