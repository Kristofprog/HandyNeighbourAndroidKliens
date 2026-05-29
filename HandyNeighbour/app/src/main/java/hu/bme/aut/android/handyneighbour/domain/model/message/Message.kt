package hu.bme.aut.android.handyneighbour.domain.model.message

import java.time.LocalDateTime

data class Message (
    val id: String,
    val conversationId: String?,
    val senderId: String,
    val postId: String,
    val content: String,
    val imageUrl: String?,
    val status: MessageStatus,
    val createdAt: LocalDateTime
)

data class OutgoingMessage (
    val conversationId: String?,
    val postId: String,
    val content: String,
    val imageUrl: String?,
    val status: MessageStatus,
)