package hu.bme.aut.android.handyneighbour.ui.screen.chat

import android.net.Uri
import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationType
import hu.bme.aut.android.handyneighbour.domain.model.conversation.Participant
import hu.bme.aut.android.handyneighbour.domain.model.message.Message
import java.time.LocalDateTime


data class ChatState(
    val messages: List<Message> = emptyList(),
    val input: String = "",
    val isLoading: Boolean = false,
    val loadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val chatTitle: String = "Chat",
    val chatType: ConversationType = ConversationType.PRIVATE,
    val avatarUrls: List<String> = emptyList(),
    val fallbackInitials: String = "",
    val participants: List<Participant> = emptyList(),
    val isOnline: Boolean = false,
    val lastSeen: LocalDateTime? = null,
    val typingText: String? = null,
    val currentUserId: String = "",
    val isUploading: Boolean = false,
    val isSaving: Boolean = false,
    val isGroupSettingsOpen: Boolean = false,
    val pendingGroupImageUri: Uri? = null,
    val error: String? = null
)