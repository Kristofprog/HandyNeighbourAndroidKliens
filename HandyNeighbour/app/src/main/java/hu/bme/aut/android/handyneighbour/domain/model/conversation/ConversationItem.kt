package hu.bme.aut.android.handyneighbour.domain.model.conversation

import java.time.LocalDateTime

data class ConversationItem(
    val conversationId: String,
    val type: ConversationType,
    val title: String,
    val participants: List<Participant>,
    val lastMessageSnippet: String,
    val lastUpdate: LocalDateTime,
    val pictureUrl: String?,
    val avatarUrls: List<String>?,
    val fallbackInitials: String?
)

