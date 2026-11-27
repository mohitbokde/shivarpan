package com.mohit.shivarpan

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.mohit.shivarpan.ui.nav.AppRoot
import com.mohit.shivarpan.ui.theme.ShivarpanTheme

class MainActivity : ComponentActivity() {
    /** सूचना टैप करने पर आया "route"। AppRoot इसे पढ़कर सही स्क्रीन खोलता है। */
    private val pendingRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingRoute.value = routeFrom(intent)
        setContent {
            ShivarpanTheme {
                AppRoot(pendingRoute)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        routeFrom(intent)?.let { pendingRoute.value = it }
    }

    private fun routeFrom(intent: Intent?): String? =
        intent?.getStringExtra(EXTRA_ROUTE)?.takeIf { it.isNotBlank() }

    companion object {
        /** FCM के data में key का नाम "route" ही है, इसलिए यही extra नाम रखा गया है */
        const val EXTRA_ROUTE = "route"
    }
}
