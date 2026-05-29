package hu.bme.aut.android.handyneighbour.ui.screen.chatlist

import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationItem


data class ChatListState(
    val conversations: List<ConversationItem> = emptyList(),
    val isLoading: Boolean = false,
    val currentUserId: String = ""
)