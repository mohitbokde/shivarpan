package com.mohit.shivarpan.core

import android.app.Application
import androidx.annotation.StringRes
import com.google.firebase.FirebaseApp
import com.mohit.shivarpan.data.AdminRepository
import com.mohit.shivarpan.data.AuthRepository
import com.mohit.shivarpan.data.ContentRepository
import com.mohit.shivarpan.data.UserRepository
import com.mohit.shivarpan.data.YouTubeApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow

/** अभी लॉगिन किए हुए व्यक्ति की जानकारी (पूरे ऐप में एक ही जगह)। */
data class Session(
    val loaded: Boolean = false,
    val uid: String? = null,
    val isAdmin: Boolean = false,
    val label: String = "",
    val deityId: String = "",
    val customDeity: String = "",
    /** प्रोफ़ाइल सचमुच पढ़ी जा सकी या नहीं (ऑफ़लाइन होने पर false, तब आराध्य दोबारा नहीं पूछा जाता) */
    val profileOk: Boolean = true
) {
    val loggedIn: Boolean get() = uid != null
}

/** बहुत हल्का "service locator": repositories और साझा स्थिति यहीं मिलती है। */
object Graph {
    lateinit var app: Application
        private set

    /** google-services.json मिली और Firebase शुरू हुआ या नहीं। */
    var firebaseReady: Boolean = false
        private set

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val session = MutableStateFlow(Session())

    val prefs by lazy { LocalPrefs(app) }
    val auth by lazy { AuthRepository() }
    val content by lazy { ContentRepository() }
    val user by lazy { UserRepository() }
    val admin by lazy { AdminRepository() }
    val youtube by lazy { YouTubeApi() }

    fun init(application: Application) {
        app = application
        firebaseReady = runCatching { FirebaseApp.getApps(application).isNotEmpty() }.getOrDefault(false)
    }

    fun str(@StringRes id: Int, vararg args: Any): String = app.getString(id, *args)
}
