package hu.bme.aut.android.handyneighbour.ui.screen.chat

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.data.chat.ChatManager
import hu.bme.aut.android.handyneighbour.data.network.StompManager
import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationType
import hu.bme.aut.android.handyneighbour.domain.model.message.MessageStatus
import hu.bme.aut.android.handyneighbour.domain.model.message.OutgoingMessage
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.AllChatUseCases
import hu.bme.aut.android.handyneighbour.ui.util.UriToFileHelper
import jakarta.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatManager: ChatManager,
    private val chatUseCases: AllChatUseCases,
    private val stompManager: StompManager,
    private val sessionManager: SessionManager,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val _state = MutableStateFlow(ChatState())
    val state = _state.asStateFlow()

    private var currentConvId: String? = null
    private var typingJob: Job? = null
    private var errorJob: Job? = null
    private var dataObservationJob: Job? = null

    fun initialize(conversationId: String) {
        if (currentConvId == conversationId) return
        currentConvId = conversationId

        _state.update { it.copy(currentUserId = sessionManager.user.value?.id ?: "") }

        // Start observing data for this conversation
        observeConversationData(conversationId)
        loadInitialHistory(conversationId)
    }

    private fun observeConversationData(id: String) {
        dataObservationJob?.cancel()

        dataObservationJob = viewModelScope.launch {
            launch {
                chatManager.conversations.collect { allConversations ->
                    val myConv = allConversations.find { it.conversationId == id }
                    val myId = sessionManager.user.value?.id ?: ""
                    myConv?.let { conv ->
                        _state.update { it.copy(
                            chatTitle = conv.title,
                            chatType = conv.type,
                            avatarUrls = conv.avatarUrls ?: emptyList(),
                            fallbackInitials = conv.fallbackInitials ?: "",
                            participants = conv.participants,
                            lastSeen = if (conv.type == ConversationType.PRIVATE) conv.participants.find { it.id != myId }?.lastSeen else null,
                            isOnline = conv.participants.any { it.id != myId && it.online },
                        ) }
                    }
                }
            }

            // Observing Message Cache
            launch {
                chatManager.messageCache.collect { cache ->
                    val messages = cache[id] ?: emptyList()
                    _state.update { it.copy(messages = messages) }
                }
            }

            // Observing Inbound Typing
            launch {
                println("Started observing typing for $id")
                chatManager.observeTypingText(id).collect { text ->
                    println("Typing text updated: $text")
                    _state.update { it.copy(typingText = text) }
                }
            }
        }
    }

    private fun loadInitialHistory(id: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val count = chatManager.fetchHistory(id)
            _state.update { it.copy(isLoading = false, hasMore = count >= 20) }
        }
    }

    fun onEvent(event: ChatEvent) {
        when (event) {
            is ChatEvent.MessageChanged -> {
                _state.update { it.copy(input = event.text) }
                handleOutboundTyping()
            }
            is ChatEvent.SendMessage -> sendMessage()
            is ChatEvent.LoadMore -> loadMore()
            is ChatEvent.SendImage -> uploadImage(event.uri)
            is ChatEvent.DismissError -> {
                errorJob?.cancel()
                _state.update { it.copy(error = null) }
            }
            is ChatEvent.UpdateGroupSettings -> updateGroupSettings(event)
            is ChatEvent.ToggleGroupSettings -> {
                _state.update { it.copy(
                    isGroupSettingsOpen = !it.isGroupSettingsOpen,
                    pendingGroupImageUri = null
                ) }
            }
            is ChatEvent.GroupImageSelected -> {
                _state.update { it.copy(pendingGroupImageUri = event.uri) }
            }
            is ChatEvent.SaveGroupSettings -> {
                updateGroupSettings(ChatEvent.UpdateGroupSettings(event.newTitle, _state.value.pendingGroupImageUri))
            }
        }
    }

    private fun handleOutboundTyping() {
        val convId = currentConvId ?: return
        val input = _state.value.input

        // If user clears input send false
        if (input.isEmpty()) {
            typingJob?.cancel()
            stompManager.sendTypingStatus(convId, false)
            return
        }

        // Send status
        if (typingJob == null || !typingJob!!.isActive) {
            stompManager.sendTypingStatus(convId, true)
        }

        // Reset the stop typing timer on every keystroke
        typingJob?.cancel()
        typingJob = viewModelScope.launch {
            delay(5000)
            stompManager.sendTypingStatus(convId, false)
        }
    }

    private fun sendMessage() {
        val convId = currentConvId ?: return
        val content = _state.value.input.trim()
        if (content.isBlank()) return

        stompManager.sendMessage(
            OutgoingMessage(
                conversationId = convId,
                content = content,
                postId = "",
                imageUrl = null,
                status = MessageStatus.SENT
            )
        )

        // Reset UI state
        _state.update { it.copy(input = "") }
        typingJob?.cancel()
        stompManager.sendTypingStatus(convId, false)
    }

    private fun loadMore() {
        val id = currentConvId ?: return
        if (_state.value.loadingMore || !_state.value.hasMore || _state.value.messages.isEmpty()) return

        viewModelScope.launch {
            _state.update { it.copy(loadingMore = true) }

            val topMessageIdBefore = _state.value.messages.first().id

            val count = chatManager.fetchHistory(id, topMessageIdBefore)

            _state.update { it.copy(loadingMore = false, hasMore = count > 0) }
        }
    }

    // Mirrors handleSaveSettings
    private fun updateGroupSettings(event: ChatEvent.UpdateGroupSettings) {
        val convId = currentConvId ?: return
        viewModelScope.launch {
            val titleChanged = event.newTitle.trim().isNotEmpty() && event.newTitle != _state.value.chatTitle
            val imageChanged = event.newImageUri != null

            if (!titleChanged && !imageChanged) return@launch

            _state.update { it.copy(isSaving = true, error = null) }

            try {
                if (titleChanged) {
                    chatUseCases.updateGroupTitle(convId, event.newTitle).getOrThrow()
                }
                if (imageChanged) {
                    val file = UriToFileHelper.getFile(context, event.newImageUri)
                    chatUseCases.updateGroupPhoto(convId, file).getOrThrow()
                }

                _state.update { it.copy(
                    isSaving = false,
                    isGroupSettingsOpen = false,
                    pendingGroupImageUri = null
                ) }
                chatManager.refreshConversations()
            } catch (e: Exception) {
                showError("Failed to save changes. Please try again.")
                _state.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun uploadImage(uri: Uri) {
        val convId = currentConvId ?: return
        viewModelScope.launch {
            _state.update { it.copy(isUploading = true) }
            try {
                val file = UriToFileHelper.getFile(context, uri)
                println("Uploading image: $file")
                val imageUrl = chatUseCases.uploadChatImage(convId, file).getOrThrow()
                println("Image URL: $imageUrl")
                stompManager.sendMessage(
                    OutgoingMessage(convId, "", "[Image]", imageUrl, MessageStatus.SENT)
                )
            } catch (e: Exception) {
                showError("Failed to upload image. Please try again.")
            } finally {
                _state.update { it.copy(isUploading = false) }
            }
        }
    }

    private fun showError(msg: String) {
        _state.update { it.copy(error = msg) }
        errorJob?.cancel()
        errorJob = viewModelScope.launch {
            delay(5000)
            _state.update { it.copy(error = null) }
        }
    }
}
