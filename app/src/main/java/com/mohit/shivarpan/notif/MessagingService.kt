package com.mohit.shivarpan.notif

import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.mohit.shivarpan.MainActivity
import com.mohit.shivarpan.R
import com.mohit.shivarpan.ShivarpanApp
import com.mohit.shivarpan.core.AaradhyaList
import com.mohit.shivarpan.core.Graph

/** Firebase Cloud Messaging: ऐप खुला होने पर आई सूचना यहाँ से दिखती है। बंद होने पर Android खुद दिखाता है। */
class MessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: getString(R.string.app_name)
        val body = message.notification?.body ?: message.data["body"].orEmpty()
        val route = message.data["route"].orEmpty()

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_ROUTE, route)
        }
        val pending = PendingIntent.getActivity(
            this, (System.currentTimeMillis() % Int.MAX_VALUE).toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, ShivarpanApp.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()

        // Android 13+ में अनुमति न हो तो सूचना चुपचाप छोड़ दी जाती है
        runCatching {
            NotificationManagerCompat.from(this).notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
        }
    }
}

/**
 * यूज़र के आराध्य और Notification-सेटिंग के हिसाब से FCM "topic" चालू/बंद करता है।
 * Admin, Firebase Console से इन्हीं topic पर सूचना भेजता है:
 *   daily_<आराध्य-id>  (जैसे daily_mahadev), festival, general
 */
object Topics {
    fun sync() {
        if (!Graph.firebaseReady) return
        runCatching {
            val s = Graph.session.value
            val p = Graph.prefs
            val fm = FirebaseMessaging.getInstance()
            AaradhyaList.all.forEach { a ->
                val topic = "daily_${a.id}"
                if (s.loggedIn && p.notifDaily && s.deityId == a.id) fm.subscribeToTopic(topic)
                else fm.unsubscribeFromTopic(topic)
            }
            toggle(fm, "festival", s.loggedIn && p.notifFestival)
            toggle(fm, "general", s.loggedIn && p.notifGeneral)
        }
    }

    private fun toggle(fm: FirebaseMessaging, topic: String, on: Boolean) {
        if (on) fm.subscribeToTopic(topic) else fm.unsubscribeFromTopic(topic)
    }
}
