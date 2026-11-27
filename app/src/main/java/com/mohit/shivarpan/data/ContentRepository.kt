package com.mohit.shivarpan.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/** सबके लिए पढ़ने योग्य सामग्री (देवता, मंदिर, किताबें, राशिफल आदि)। लिखना सिर्फ़ Admin कर सकता है (Rules में)। */
class ContentRepository {
    private val db get() = FirebaseFirestore.getInstance()

    suspend fun deities(): List<Deity> =
        db.collection("deities").get().await().documents.map { it.toDeity() }
            .sortedWith(compareBy({ it.group }, { it.order }, { it.name }))

    suspend fun deity(id: String): Deity? =
        db.collection("deities").document(id).get().await().takeIf { it.exists() }?.toDeity()

    suspend fun temples(deityId: String): List<Temple> =
        db.collection("temples").whereEqualTo("deityId", deityId).get().await()
            .documents.map { it.toTemple() }.sortedBy { it.name }

    suspend fun temple(id: String): Temple? =
        db.collection("temples").document(id).get().await().takeIf { it.exists() }?.toTemple()

    /** kind = "bhajan" या "darshan"; category/deityId वैकल्पिक छँटाई (client-side, ताकि composite index न लगे) */
    suspend fun videos(kind: String, category: String? = null, deityId: String? = null): List<VideoItem> =
        db.collection("videos").whereEqualTo("kind", kind).limit(300).get().await()
            .documents.map { it.toVideo() }
            .filter { (category == null || it.category == category) && (deityId == null || it.deityId == deityId) }
            .filter { it.videoId.isNotBlank() }

    suspend fun videosForDeity(deityId: String): List<VideoItem> =
        db.collection("videos").whereEqualTo("deityId", deityId).get().await()
            .documents.map { it.toVideo() }.filter { it.videoId.isNotBlank() }

    suspend fun books(): List<Book> =
        db.collection("books").limit(500).get().await().documents.map { it.toBook() }.sortedBy { it.title }

    suspend fun book(id: String): Book? =
        db.collection("books").document(id).get().await().takeIf { it.exists() }?.toBook()

    suspend fun quizzes(): List<Quiz> =
        db.collection("quizzes").get().await().documents.map { it.toQuiz() }
            .filter { it.questions.isNotEmpty() }.sortedBy { it.title }

    suspend fun quiz(id: String): Quiz? =
        db.collection("quizzes").document(id).get().await().takeIf { it.exists() }?.toQuiz()

    suspend fun rashifal(dateKey: String, signId: String): Rashifal? =
        db.collection("rashifal").document("${dateKey}_$signId").get().await()
            .takeIf { it.exists() }?.toRashifal()

    suspend fun festivals(dateKey: String): List<Festival> =
        db.collection("festivals").whereEqualTo("dateKey", dateKey).get().await()
            .documents.map { it.toFestival() }

    suspend fun dailyContent(dateKey: String, deityId: String): DailyContent? =
        db.collection("dailyContent").document("${dateKey}_$deityId").get().await()
            .takeIf { it.exists() }?.toDailyContent()

    suspend fun dailyInfo(dateKey: String): DailyInfo? =
        db.collection("dailyInfo").document(dateKey).get().await().takeIf { it.exists() }?.toDailyInfo()

    suspend fun notices(): List<Notice> =
        db.collection("notices").orderBy("ts", Query.Direction.DESCENDING).limit(50).get().await()
            .documents.map { it.toNotice() }
}
