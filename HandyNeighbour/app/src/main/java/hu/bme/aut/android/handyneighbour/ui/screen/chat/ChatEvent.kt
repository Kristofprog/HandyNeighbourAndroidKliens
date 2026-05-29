package hu.bme.aut.android.handyneighbour.ui.screen.chat

import android.net.Uri

sealed class ChatEvent {
    // Text Input
    data class MessageChanged(val text: String) : ChatEvent()

    // Actions
    object SendMessage : ChatEvent()
    data class SendImage(val uri: Uri) : ChatEvent()

    // Pagination
    object LoadMore : ChatEvent()

    // UI/Error Handling
    object DismissError : ChatEvent()

    // Group Settings
    object ToggleGroupSettings : ChatEvent()
    data class GroupImageSelected(val uri: Uri) : ChatEvent()
    data class SaveGroupSettings(val newTitle: String) : ChatEvent()

    // Group Management
    data class UpdateGroupSettings(
        val newTitle: String,
        val newImageUri: Uri? = null
    ) : ChatEvent()
}