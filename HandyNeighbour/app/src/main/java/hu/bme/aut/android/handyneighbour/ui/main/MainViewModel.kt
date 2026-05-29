package hu.bme.aut.android.handyneighbour.ui.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.data.network.StompManager
import hu.bme.aut.android.handyneighbour.domain.util.CurrentChatManager
import hu.bme.aut.android.handyneighbour.service.NotificationHelper
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class MainViewModel @Inject constructor(
    private val stompManager: StompManager,
    private val sessionManager: SessionManager,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    init {
        // Managing Global Socket Connection
        viewModelScope.launch {
            sessionManager.user.collect { user ->
                if (user != null) {
                    stompManager.connect()
                } else {
                    stompManager.disconnect()
                }
            }
        }

        // Managing Global Notifications
        viewModelScope.launch {
            stompManager.notifications.collect { incoming ->
                val isCurrentlyInThisChat = incoming.conversationId != null &&
                        incoming.conversationId == CurrentChatManager.activeChatId

                if (!isCurrentlyInThisChat) {
                    notificationHelper.showSystemNotification(incoming)
                } else {
                    Log.d("MainViewModel", "Muting notification because chat is active")
                }
            }
        }
    }
}