package com.mohit.shivarpan.data

import com.google.firebase.firestore.DocumentSnapshot

data class Deity(
    val id: String, val name: String, val group: String, val imageUrl: String,
    val intro: String, val story: String, val shlok: String, val shlokMeaning: String,
    val devotionalContext: String, val order: Long
)

data class Temple(
    val id: String, val deityId: String, val name: String, val imageUrl: String,
    val place: String, val intro: String, val history: String, val videoId: String
)

data class VideoItem(
    val id: String, val title: String, val kind: String, val category: String,
    val deityId: String, val videoId: String
)

data class Book(
    val id: String, val title: String, val author: String, val category: String,
    val description: String, val coverUrl: String, val fileUrl: String, val featured: Boolean
)

data class QuizQuestion(val text: String, val options: List<String>, val correct: Int, val explanation: String)
data class Quiz(val id: String, val title: String, val topic: String, val questions: List<QuizQuestion>)

data class Festival(val id: String, val dateKey: String, val name: String, val why: String, val history: String, val story: String)
data class Rashifal(val text: String, val caution: String, val dos: String, val donts: String)
data class DailyContent(val title: String, val story: String, val shlok: String, val meaning: String, val usage: String)
data class DailyInfo(val gyaan: String, val eclipse: String, val rahuKaal: String)
data class Notice(val id: String, val title: String, val body: String, val route: String, val tsMillis: Long)

data class HistoryEntry(val id: String, val type: String, val refId: String, val title: String, val dateKey: String, val tsMillis: Long)
data class QuizResult(val id: String, val quizId: String, val title: String, val score: Int, val total: Int, val dateKey: String, val tsMillis: Long)
data class UserProfile(val uid: String, val label: String, val deityId: String, val customDeity: String, val lastLoginMillis: Long)

/** history.type के मान */
object HType {
    const val READ = "read"
    const val KATHA = "katha"
    const val DARSHAN = "darshan"
    const val QUIZ = "quiz"
    const val VIDEO = "video"
}

// ---------- Firestore दस्तावेज़ -> मॉडल (हाथ से, ताकि कोई field गायब हो तब भी crash न हो) ----------

private fun DocumentSnapshot.s(key: String): String = getString(key).orEmpty()
private fun DocumentSnapshot.millis(key: String): Long = getTimestamp(key)?.toDate()?.time ?: 0L

fun DocumentSnapshot.toDeity() = Deity(
    id, s("name"), s("group"), s("imageUrl"), s("intro"), s("story"),
    s("shlok"), s("shlokMeaning"), s("devotionalContext"), getLong("order") ?: 0L
)

fun DocumentSnapshot.toTemple() = Temple(
    id, s("deityId"), s("name"), s("imageUrl"), s("place"), s("intro"), s("history"), s("videoId")
)

fun DocumentSnapshot.toVideo() = VideoItem(id, s("title"), s("kind"), s("category"), s("deityId"), s("videoId"))

fun DocumentSnapshot.toBook() = Book(
    id, s("title"), s("author"), s("category"), s("description"), s("coverUrl"), s("fileUrl"),
    getBoolean("featured") ?: false
)

@Suppress("UNCHECKED_CAST")
fun DocumentSnapshot.toQuiz(): Quiz {
    val raw = get("questions") as? List<Map<String, Any?>> ?: emptyList()
    val questions = raw.mapNotNull { m ->
        val text = m["text"]?.toString() ?: return@mapNotNull null
        val options = (m["options"] as? List<*>)?.map { it.toString() } ?: return@mapNotNull null
        if (options.size < 2) return@mapNotNull null
        val correct = ((m["correct"] as? Number)?.toInt() ?: 0).coerceIn(0, options.size - 1)
        QuizQuestion(text, options, correct, m["explanation"]?.toString().orEmpty())
    }
    return Quiz(id, s("title"), s("topic"), questions)
}

fun DocumentSnapshot.toFestival() = Festival(id, s("dateKey"), s("name"), s("why"), s("history"), s("story"))
fun DocumentSnapshot.toRashifal() = Rashifal(s("text"), s("caution"), s("dos"), s("donts"))
fun DocumentSnapshot.toDailyContent() = DailyContent(s("title"), s("story"), s("shlok"), s("meaning"), s("usage"))
fun DocumentSnapshot.toDailyInfo() = DailyInfo(s("gyaan"), s("eclipse"), s("rahuKaal"))
fun DocumentSnapshot.toNotice() = Notice(id, s("title"), s("body"), s("route"), millis("ts"))
fun DocumentSnapshot.toHistory() = HistoryEntry(id, s("type"), s("refId"), s("title"), s("dateKey"), millis("ts"))
fun DocumentSnapshot.toQuizResult() = QuizResult(
    id, s("quizId"), s("title"), (getLong("score") ?: 0L).toInt(), (getLong("total") ?: 0L).toInt(), s("dateKey"), millis("ts")
)
fun DocumentSnapshot.toUserProfile() = UserProfile(id, s("label"), s("deityId"), s("customDeity"), millis("lastLoginAt"))
