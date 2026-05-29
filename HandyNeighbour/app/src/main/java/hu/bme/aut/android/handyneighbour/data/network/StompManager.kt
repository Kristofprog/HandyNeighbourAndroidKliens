package hu.bme.aut.android.handyneighbour.data.network

import android.util.Log
import com.google.gson.Gson
import hu.bme.aut.android.handyneighbour.data.auth.TokenManager
import hu.bme.aut.android.handyneighbour.data.network.NetworkConfig.WS_URL
import hu.bme.aut.android.handyneighbour.domain.model.conversation.TypingDto
import hu.bme.aut.android.handyneighbour.domain.model.message.Message
import hu.bme.aut.android.handyneighbour.domain.model.message.OutgoingMessage
import hu.bme.aut.android.handyneighbour.domain.model.notification.Notification
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import hu.bme.aut.android.handyneighbour.domain.model.user.Presence
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ua.naiksoftware.stomp.Stomp
import ua.naiksoftware.stomp.StompClient
import ua.naiksoftware.stomp.dto.LifecycleEvent
import ua.naiksoftware.stomp.dto.StompHeader
import kotlin.jvm.java

@Singleton
class StompManager @Inject constructor(
    private val tokenManager: TokenManager,
    private val gson: Gson
) {
    private var stompClient: StompClient? = null
    private val compositeDisposable = CompositeDisposable()

    // State Streams
    private val _messages = MutableSharedFlow<Message>(extraBufferCapacity = 64)
    val messages = _messages.asSharedFlow()

    private val _notifications = MutableSharedFlow<Notification>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val notifications = _notifications.asSharedFlow()

    private val _posts = MutableSharedFlow<ServicePost>(extraBufferCapacity = 64)
    val posts = _posts.asSharedFlow()

    private val _presence = MutableStateFlow<Map<String, Presence>>(emptyMap())
    val presence = _presence.asStateFlow()

    private val _typingStatus = MutableSharedFlow<TypingDto>(extraBufferCapacity = 64)
    val typingStatus = _typingStatus.asSharedFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()

    fun connect() {
        val token = tokenManager.getToken() ?: return

        stompClient = Stomp.over(Stomp.ConnectionProvider.OKHTTP, WS_URL)
        
        val headers = listOf(StompHeader("Authorization", "Bearer $token"))
        
        stompClient?.connect(headers)

        // Handle Lifecycle Events
        stompClient?.lifecycle()
            ?.subscribeOn(Schedulers.io())
            ?.observeOn(AndroidSchedulers.mainThread())
            ?.subscribe { lifecycleEvent ->
                when (lifecycleEvent.type) {
                    LifecycleEvent.Type.OPENED -> {
                        _isConnected.value = true
                        Log.d("STOMP", "Connection opened to $WS_URL")
                    }
                    LifecycleEvent.Type.CLOSED -> {
                        _isConnected.value = false
                        Log.d("STOMP", "Connection closed")
                    }
                    LifecycleEvent.Type.ERROR -> {
                        _isConnected.value = false
                        Log.e("STOMP", "Connection Error", lifecycleEvent.exception)
                    }
                    else -> {}
                }
            }?.let { compositeDisposable.add(it) }

        // Subscriptions
        
        subscribeToTopic("/user/queue/messages") { json ->
            _messages.tryEmit(gson.fromJson(json, Message::class.java))
        }

        subscribeToTopic("/user/queue/notifications") { json ->
            try {
                val notif = gson.fromJson(json, Notification::class.java)

                // tryEmit returns true if successful, false if the flow is clogged
                val success = _notifications.tryEmit(notif)

                if (success) {
                    Log.d("DEBUG_NOTIF", "2. Successfully emitted to Flow")
                } else {
                    Log.e("DEBUG_NOTIF", "2. ERROR: Flow buffer full, notification lost!")

                }
            } catch (e: Exception) {
                Log.e("DEBUG_NOTIF", "FAILED TO PARSE GSON: ${e.message}")
            }
        }

        subscribeToTopic("/topic/service-posts") { json ->
            _posts.tryEmit(gson.fromJson(json, ServicePost::class.java))
        }

        subscribeToTopic("/user/queue/presence") { json ->
            val data = gson.fromJson(json, Presence::class.java)
            _presence.update { it + (data.userId to data) }
        }

        subscribeToTopic("/user/queue/typing") { json ->
            _typingStatus.tryEmit(gson.fromJson(json, TypingDto::class.java))
        }
    }

    private fun subscribeToTopic(topic: String, onMessage: (String) -> Unit) {
        stompClient?.topic(topic)
            ?.subscribeOn(Schedulers.io())
            ?.observeOn(AndroidSchedulers.mainThread())
            ?.subscribe({ stompMessage ->
                onMessage(stompMessage.payload)
            }, { throwable ->
                Log.e("STOMP", "Topic error: $topic", throwable)
            })?.let { compositeDisposable.add(it) }
    }

    // Sending Functions

    fun sendMessage(message: OutgoingMessage) {
        val json = gson.toJson(message)
        stompClient?.send("/app/send-message", json)?.subscribe()
    }

    fun sendTypingStatus(conversationId: String?, isTyping: Boolean) {
        val json = gson.toJson(mapOf("conversationId" to conversationId, "isTyping" to isTyping))
        stompClient?.send("/app/send-typing-status", json)?.subscribe()
    }

    fun disconnect() {
        stompClient?.disconnect()
        compositeDisposable.clear()
    }
}
