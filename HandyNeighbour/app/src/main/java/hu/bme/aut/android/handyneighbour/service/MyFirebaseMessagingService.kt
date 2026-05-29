package hu.bme.aut.android.handyneighbour.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import hu.bme.aut.android.handyneighbour.MainActivity
import hu.bme.aut.android.handyneighbour.R
import hu.bme.aut.android.handyneighbour.domain.util.CurrentChatManager
import kotlin.random.Random

class MyFirebaseMessagingService : FirebaseMessagingService() {
    // Called when a message is received while the app is in the foreground,
    // or when a data-payload message arrives in the background.
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val data = remoteMessage.data
        val chatId = data["chatId"]

        if (chatId != null && chatId == CurrentChatManager.activeChatId) {
            return
        }
        remoteMessage.notification?.let {
            showNotification(it.title ?: "New Message", it.body ?: "", remoteMessage.data)
        }
    }

    //Builder for notification
    private fun showNotification(title: String, body: String, data: Map<String, String>) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("chatId", data["chatId"])
            putExtra("otherUserId", data["otherUserId"])
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = "chat_channel"
        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Chat Messages",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        manager.notify(Random.nextInt(), builder.build())
    }
}