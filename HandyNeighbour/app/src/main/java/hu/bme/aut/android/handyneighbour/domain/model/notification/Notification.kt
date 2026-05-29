package hu.bme.aut.android.handyneighbour.domain.model.notification

import java.time.LocalDateTime

data class Notification (
    val id: String,
    val senderId: String,
    val senderName: String,
    val recipientId: String,
    val content: String,
    val timestamp: LocalDateTime,
    val status: NotificationStatus,
    val type: NotificationType,
    val conversationId: String?,
    val latitude: Double?,
    val longitude: Double?
)