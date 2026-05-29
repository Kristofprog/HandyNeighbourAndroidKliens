package hu.bme.aut.android.handyneighbour.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import hu.bme.aut.android.handyneighbour.MainActivity
import hu.bme.aut.android.handyneighbour.R
import hu.bme.aut.android.handyneighbour.domain.model.notification.Notification
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val CHANNEL_ID = "handy_neighbour_notifications"

    init {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Handy Neighbour Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications for messages and post matches"
            enableLights(true)
            enableVibration(true)
        }
        notificationManager.createNotificationChannel(channel)
    }

    fun showSystemNotification(notification: Notification) {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("conversationId", notification.conversationId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notification.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(notification.senderName)
            .setContentText(notification.content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setGroup(notification.conversationId)

        notificationManager.notify(notification.id.hashCode(), builder.build())
    }
}