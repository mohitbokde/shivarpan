package com.mohit.shivarpan.data

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.todayKey
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.YearMonth

/** हर यूज़र का निजी डेटा: users/{uid}/... Rules के अनुसार सिर्फ़ वही यूज़र (और Admin) इसे पढ़ सकता है। */
class UserRepository {
    private val db get() = FirebaseFirestore.getInstance()

    suspend fun profile(uid: String): UserProfile? =
        db.collection("users").document(uid).get().await().takeIf { it.exists() }?.toUserProfile()

    suspend fun setDeity(uid: String, deityId: String, customName: String) {
        db.collection("users").document(uid).set(
            mapOf("deityId" to deityId, "customDeity" to customName),
            SetOptions.merge()
        ).await()
        val s = Graph.session.value
        Graph.session.value = s.copy(deityId = deityId, customDeity = customName)
    }

    /** आज की गतिविधि दर्ज करता है। एक दिन में एक ही चीज़ बार-बार खोलने पर एक ही प्रविष्टि बनती है। */
    fun logHistory(type: String, refId: String, title: String) {
        val uid = Graph.session.value.uid ?: return
        val dateKey = todayKey()
        val docId = "${dateKey}_${type}_${refId}".replace("/", "_")
        Graph.appScope.launch {
            runCatching {
                db.collection("users").document(uid).collection("history").document(docId).set(
                    mapOf(
                        "type" to type, "refId" to refId, "title" to title,
                        "dateKey" to dateKey, "ts" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun historyForDate(uid: String, dateKey: String): List<HistoryEntry> =
        db.collection("users").document(uid).collection("history")
            .whereEqualTo("dateKey", dateKey).get().await()
            .documents.map { it.toHistory() }.sortedBy { it.tsMillis }

    /** किसी महीने के वे दिन जिन पर गतिविधि दर्ज है (calendar में बिंदु दिखाने के लिए) */
    suspend fun activeDates(uid: String, month: YearMonth): Set<String> =
        db.collection("users").document(uid).collection("history")
            .whereGreaterThanOrEqualTo("dateKey", "$month-01")
            .whereLessThanOrEqualTo("dateKey", "$month-31")
            .get().await().documents.mapNotNull { it.getString("dateKey") }.toSet()

    suspend fun saveQuizResult(quizId: String, title: String, score: Int, total: Int) {
        val uid = Graph.session.value.uid ?: return
        db.collection("users").document(uid).collection("quizResults").add(
            mapOf(
                "quizId" to quizId, "title" to title, "score" to score, "total" to total,
                "dateKey" to todayKey(), "ts" to FieldValue.serverTimestamp()
            )
        ).await()
        logHistory(HType.QUIZ, quizId, title)
    }

    suspend fun quizResults(uid: String): List<QuizResult> =
        db.collection("users").document(uid).collection("quizResults")
            .orderBy("ts", Query.Direction.DESCENDING).limit(100).get().await()
            .documents.map { it.toQuizResult() }
}
