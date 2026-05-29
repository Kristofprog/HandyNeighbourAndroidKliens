package hu.bme.aut.android.handyneighbour.data.chat

import android.util.Log
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.data.di.CoroutineModule
import hu.bme.aut.android.handyneighbour.data.network.StompManager
import hu.bme.aut.android.handyneighbour.data.repository.chat.IChatRepository
import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationItem
import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationType
import hu.bme.aut.android.handyneighbour.domain.model.conversation.TypingDto
import hu.bme.aut.android.handyneighbour.domain.model.message.Message
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.AllChatUseCases
import hu.bme.aut.android.handyneighbour.ui.util.ImageUrlHelper
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Singleton
class ChatManager @Inject constructor(
    private val chatUseCases: AllChatUseCases,
    private val stompManager: StompManager,
    private val sessionManager: SessionManager,
    private val imageUrlHelper: ImageUrlHelper,
    @CoroutineModule.IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    private val TAG = "ChatManager"
    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)

    // Core States
    private val _dbConversations = MutableStateFlow<List<ConversationItem>>(emptyList())
    private val _messageCache = MutableStateFlow<Map<String, List<Message>>>(emptyMap())
    private val _isLoading = MutableStateFlow(true)
    private val _typingMap = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val messageCache: StateFlow<Map<String, List<Message>>> = _messageCache.asStateFlow()

    // Computed Conversations
    // Merges static data with live Presence from StompManager
    val conversations: StateFlow<List<ConversationItem>> = combine(
        _dbConversations,
        stompManager.presence,
        sessionManager.user
    ) { dbList, presenceMap, currentUser ->
        Log.d(TAG, "Recomputing conversations. DB count: ${dbList.size}, Presence map size: ${presenceMap.size}")
        dbList.map { conv ->
            val myId = currentUser?.id ?: ""
            
            // Compute Avatar and Fallback initials
            val avatarUrls: List<String>
            val fallbackInitials: String
            
            if (conv.type == ConversationType.PRIVATE) {
                val partner = conv.participants.find { it.id != myId }
                val url = partner?.let { imageUrlHelper.getUserAvatarUrl(it.id, true, it.avatarUrl) }
                avatarUrls = if (url != null) listOf(url) else emptyList()
                fallbackInitials = partner?.name?.take(1) ?: "?"
            } else {
                avatarUrls = if (!conv.pictureUrl.isNullOrBlank()) {
                    imageUrlHelper
                        .getGroupPicUrl(conv.conversationId,conv.pictureUrl, true)
                        ?.let { listOf(it) }
                        ?: emptyList()
                } else {
                    conv.participants.filter { it.id != myId }
                        .mapNotNull { imageUrlHelper.getUserAvatarUrl(it.id, true, it.avatarUrl) }
                        .take(3)
                }
                fallbackInitials = conv.title.take(1)
            }

            // Live presence update
            val updatedParticipants = conv.participants.map { p ->
                presenceMap[p.id]?.let { live ->
                    p.copy(online = live.online, lastSeen = live.lastSeen)
                } ?: p
            }

            conv.copy(
                avatarUrls = avatarUrls,
                fallbackInitials = fallbackInitials,
                participants = updatedParticipants
            )
        }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    init {
        // Observe Session to refresh data
        scope.launch {
            sessionManager.user.collect { user ->
                Log.d(TAG, "Session user update: ${user?.id ?: "null"}")
                if (user != null) refreshConversations()
                else {
                    _dbConversations.value = emptyList()
                    _isLoading.value = false
                }
            }
        }

        // Live Messages handle
        scope.launch {
            stompManager.messages.collect { msg ->
                Log.d(TAG, "Incoming message from WS: ${msg.id} in ${msg.conversationId}")
                handleIncomingMessage(msg)
            }
        }

        // Typing Status handle
        scope.launch {
            stompManager.typingStatus.collect { typingDto ->
                Log.d(TAG, "Typing status update: ${typingDto.userId} in ${typingDto.conversationId} isTyping=${typingDto.typing}")
                updateTypingMap(typingDto)
            }
        }
    }

    suspend fun refreshConversations() {
        Log.d(TAG, "refreshConversations starting")
        if (_dbConversations.value.isEmpty()) {
            _isLoading.value = true
        }
        chatUseCases.getMyConversations().onSuccess { data ->
            Log.d(TAG, "Successfully fetched ${data.size} conversations from repository")
            _dbConversations.value = data
        }.onFailure { e ->
            Log.e(TAG, "Failed refreshConversations", e)
        }
        _isLoading.value = false
    }

    // Get conversation messages from backend
    suspend fun fetchHistory(convId: String, fromId: String = ""): Int {
        Log.d(TAG, "fetchHistory for $convId, fromId: $fromId")
        return try {
            val result = chatUseCases.getConversationHistory(convId, fromId, 20)
            val data = result.getOrThrow()
            val orderedData = data.reversed()
            Log.d(TAG, "History fetch successful, retrieved ${data.size} messages")

            _messageCache.update { prev ->
                val currentMessages = prev[convId] ?: emptyList()
                val nextMessages = if (fromId.isNotEmpty()) {
                    val uniqueNewData = orderedData.filter { newMsg ->
                        currentMessages.none { it.id == newMsg.id }
                    }
                    uniqueNewData + currentMessages
                } else {
                    orderedData
                }
                prev + (convId to nextMessages)
            }
            data.size
        } catch (e: Exception) { 
            Log.e(TAG, "Failed history fetch for $convId", e)
            0 
        }
    }

    // Catches the ws messages
    private fun handleIncomingMessage(msg: Message) {
        val cid = msg.conversationId ?: return
        Log.d(TAG, "Handling incoming message $msg for conv $cid")
        
        // Update Cache
        _messageCache.update { prev ->
            val current = prev[cid] ?: emptyList()
            if (current.any { it.id == msg.id }) {
                Log.d(TAG, "Message ${msg.id} already in cache, ignoring")
                prev
            } else {
                Log.d(TAG, "Adding message ${msg.id} to cache")
                prev + (cid to (current + msg))
            }
        }

        // Update Conversation List Snippet
        _dbConversations.update { list ->
            val idx = list.indexOfFirst { it.conversationId == cid }
            if (idx != -1) {
                Log.d(TAG, "Updating conversation snippet in list for $cid")
                val updatedList = list.toMutableList()
                val item = updatedList.removeAt(idx)
                println("Item: $item")
                val newItem = item.copy(
                    lastMessageSnippet = msg.content,
                    lastUpdate = msg.createdAt
                )
                listOf(newItem) + updatedList
            } else {
                Log.d(TAG, "Message for unknown conversation $cid, triggering refresh")
                scope.launch { refreshConversations() }
                list
            }
        }
    }

    private fun updateTypingMap(dto: TypingDto) {
        _typingMap.update { prev ->
            val current = prev[dto.conversationId] ?: emptyList()
            val nextList = if (dto.typing) {
                if (!current.contains(dto.userId)) {
                    Log.d(TAG, "User ${dto.userId} started typing in ${dto.conversationId}")
                    current + dto.userId 
                } else current
            } else {
                Log.d(TAG, "User ${dto.userId} stopped typing in ${dto.conversationId}")
                current.filter { it != dto.userId }
            }
            prev + (dto.conversationId to nextList)
        }
    }

    // Computes the text for the screen
    fun observeTypingText(convId: String): kotlinx.coroutines.flow.Flow<String?> {
        return combine(_typingMap, conversations, sessionManager.user) { typingMap, convList, currentUser ->
            val myId = currentUser?.id ?: ""
            val typingIds = typingMap[convId]?.filter { it != myId } ?: return@combine null
            if (typingIds.isEmpty()) return@combine null

            val currentConv = convList.find { it.conversationId == convId }

            when (typingIds.size) {
                1 -> {
                    val name = currentConv?.participants?.find { it.id == typingIds[0] }?.name ?: "Someone"
                    "$name is typing..."
                }
                2 -> "2 people are typing..."
                else -> "Several people are typing..."
            }
        }
    }
}
