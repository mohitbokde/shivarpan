package com.mohit.shivarpan.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.mohit.shivarpan.BuildConfig
import com.mohit.shivarpan.core.Graph
import com.mohit.shivarpan.core.Session
import kotlinx.coroutines.tasks.await

sealed interface LoginResult {
    data object Ok : LoginResult
    data object WrongPassword : LoginResult
    data object Offline : LoginResult
    data object TooMany : LoginResult
    data class Error(val message: String) : LoginResult
}

/**
 * सिर्फ़ पासवर्ड वाला लॉगिन।
 * पर्दे के पीछे तीन खाते हैं (admin, user1, user2) जिनके ईमेल नकली हैं और यूज़र को कभी नहीं दिखते।
 * जिस खाते का पासवर्ड मेल खा जाए, उसी में लॉगिन होता है। असली जाँच Firebase Authentication करता है।
 * Admin कौन है, यह Firestore के admins/{uid} दस्तावेज़ से तय होता है (क्लाइंट उसे बदल नहीं सकता)।
 */
class AuthRepository {
    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()

    private val accounts = listOf("admin", "user1", "user2")

    suspend fun signIn(password: String): LoginResult {
        var lastError: Exception? = null
        for (name in accounts) {
            try {
                auth.signInWithEmailAndPassword("$name@${BuildConfig.AUTH_EMAIL_DOMAIN}", password).await()
                val uid = auth.currentUser?.uid ?: continue
                runCatching {
                    db.collection("users").document(uid).set(
                        mapOf("label" to name, "lastLoginAt" to FieldValue.serverTimestamp()),
                        SetOptions.merge()
                    ).await()
                }
                refreshSession()
                return LoginResult.Ok
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                continue
            } catch (e: FirebaseAuthInvalidUserException) {
                continue
            } catch (e: FirebaseTooManyRequestsException) {
                return LoginResult.TooMany
            } catch (e: FirebaseNetworkException) {
                return LoginResult.Offline
            } catch (e: Exception) {
                lastError = e
            }
        }
        return if (lastError != null) LoginResult.Error(lastError.message.orEmpty()) else LoginResult.WrongPassword
    }

    suspend fun isAdmin(uid: String): Boolean = try {
        db.collection("admins").document(uid).get().await().exists()
    } catch (e: Exception) {
        false
    }

    /** ऐप खुलने पर और लॉगिन/आराध्य बदलने के बाद Session को ताज़ा करता है। */
    suspend fun refreshSession() {
        if (!Graph.firebaseReady) {
            Graph.session.value = Session(loaded = true)
            return
        }
        val user = auth.currentUser
        if (user == null) {
            Graph.session.value = Session(loaded = true)
            return
        }
        val admin = isAdmin(user.uid)
        val result = runCatching { Graph.user.profile(user.uid) }
        val profile = result.getOrNull()
        Graph.session.value = Session(
            loaded = true,
            uid = user.uid,
            isAdmin = admin,
            label = profile?.label.orEmpty(),
            deityId = profile?.deityId.orEmpty(),
            customDeity = profile?.customDeity.orEmpty(),
            profileOk = result.isSuccess
        )
    }

    fun signOut() {
        runCatching { auth.signOut() }
        Graph.session.value = Session(loaded = true)
    }
}
