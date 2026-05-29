package hu.bme.aut.android.handyneighbour.ui.screen.chatlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.handyneighbour.data.auth.IAuthRepository
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.data.chat.ChatManager
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.AllChatUseCases
import hu.bme.aut.android.handyneighbour.ui.model.UiText
import hu.bme.aut.android.handyneighbour.ui.util.UiEvent
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val chatManager: ChatManager,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    val state: StateFlow<ChatListState> = combine(
        chatManager.conversations,
        chatManager.isLoading,
        sessionManager.user
    ) { conversations, isLoading, user ->
        ChatListState(
            conversations = conversations,
            isLoading = isLoading,
            currentUserId = user?.id ?: ""
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ChatListState(isLoading = true)
    )


    //For Pull-to-Refresh action.
    fun refresh() {
        viewModelScope.launch {
            try {
                chatManager.refreshConversations()
            } catch (e: Exception) {
                _uiEvent.send(UiEvent.Failure(UiText.DynamicString("Failed to refresh: ${e.message}")))
            }
        }
    }
}