package hu.bme.aut.android.handyneighbour.data.chat

import hu.bme.aut.android.handyneighbour.data.auth.AuthenticatedUser
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.data.network.StompManager
import hu.bme.aut.android.handyneighbour.domain.model.message.Message
import hu.bme.aut.android.handyneighbour.domain.model.message.MessageStatus
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.AllChatUseCases
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class ChatManagerTest {
    private val mockStomp = mockk<StompManager>(relaxed = true)
    private val mockSession = mockk<SessionManager>(relaxed = true)
    private val messagesFlow = MutableSharedFlow<Message>()
    private val testDispatcher = StandardTestDispatcher()
    val mockChatUseCases = mockk<AllChatUseCases>()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        coEvery { mockChatUseCases.getMyConversations() } returns Result.success(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `beérkező üzenet tárolásra kerül`() = runTest {
        coEvery { mockChatUseCases.getMyConversations() } returns Result.success(emptyList())

        val userFlow = MutableStateFlow<AuthenticatedUser?>(AuthenticatedUser("user1"))
        every { mockSession.user } returns userFlow

        every { mockStomp.messages } returns messagesFlow
        every { mockStomp.presence } returns MutableStateFlow(emptyMap())
        every { mockStomp.typingStatus } returns MutableSharedFlow()

        val manager = ChatManager(
            mockChatUseCases,
            mockStomp,
            mockSession,
            mockk(relaxed = true),
            testDispatcher
        )
        advanceUntilIdle()
        val msg = Message(
            id = "msg1",
            conversationId = "conv1",
            content = "Test",
            senderId = "user1",
            postId = "",
            imageUrl = null,
            createdAt = LocalDateTime.now(),
            status = MessageStatus.DELIVERED
        )

        messagesFlow.emit(msg)

        advanceUntilIdle()

        val cache = manager.messageCache.value
        assert(cache["conv1"] != null)
        assert(cache["conv1"]?.contains(msg) == true)
    }
}