package hu.bme.aut.android.handyneighbour.domain.model.conversation

data class TypingDto (
    val userId: String,
    val conversationId: String,
    val typing: Boolean
)