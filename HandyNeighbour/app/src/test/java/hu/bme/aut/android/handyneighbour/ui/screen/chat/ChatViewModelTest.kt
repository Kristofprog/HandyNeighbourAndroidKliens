package hu.bme.aut.android.handyneighbour.ui.screen.chat

import android.util.Log
import hu.bme.aut.android.handyneighbour.data.auth.AuthenticatedUser
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.data.chat.ChatManager
import hu.bme.aut.android.handyneighbour.data.network.StompManager
import hu.bme.aut.android.handyneighbour.domain.model.message.Message
import hu.bme.aut.android.handyneighbour.domain.model.message.MessageStatus
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.AllChatUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.GetConversationHistoryUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.GetMyConversationsUseCase
import hu.bme.aut.android.handyneighbour.ui.util.ImageUrlHelper
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private val mockChatManager = mockk<ChatManager>(relaxed = true)
    private val mockStomp = mockk<StompManager>(relaxed = true)
    private val mockSession = mockk<SessionManager>(relaxed = true)
    private val mockImageUrlHelper = mockk<ImageUrlHelper>(relaxed = true)

    private val mockGetMyConversations = mockk<GetMyConversationsUseCase>()
    private val mockGetHistory = mockk<GetConversationHistoryUseCase>()

    private lateinit var mockChatUseCases: AllChatUseCases

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        mockChatUseCases = mockk<AllChatUseCases> {
            every { getMyConversations } returns mockGetMyConversations
            every { getConversationHistory } returns mockGetHistory
        }

        mockkStatic(Log::class)
        every { Log.d(any<String>(), any<String>()) } returns 0
        every { Log.i(any<String>(), any<String>()) } returns 0
        every { Log.w(any<String>(), any<String>()) } returns 0
        every { Log.w(any<String>(), any<String>(), any<Throwable>()) } returns 0
        every { Log.e(any<String>(), any<String>()) } returns 0
        every { Log.e(any<String>(), any<String>(), any<Throwable>()) } returns 0

        every { mockSession.user } returns MutableStateFlow(AuthenticatedUser("user1"))

        coEvery { mockGetMyConversations() } returns Result.success(emptyList())
        coEvery { mockGetHistory(any(), any(), any()) } returns Result.success(emptyList())

        every { mockChatManager.conversations } returns MutableStateFlow(emptyList())
        every { mockChatManager.messageCache } returns MutableStateFlow(emptyMap())
        every { mockChatManager.observeTypingText(any()) } returns flowOf(null)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkStatic(Log::class)
    }

    @Test
    fun `sendMessage küldi a STOMP-ra és törli az inputot`() = runTest {
        val viewModel = ChatViewModel(mockChatManager, mockChatUseCases, mockStomp, mockSession, mockk(relaxed=true))
        viewModel.initialize("c1")

        viewModel.onEvent(ChatEvent.MessageChanged("Hello"))
        viewModel.onEvent(ChatEvent.SendMessage)

        advanceUntilIdle()

        verify(exactly = 1) {
            mockStomp.sendMessage(match { it.content == "Hello" && it.conversationId == "c1" })
        }

        org.junit.Assert.assertEquals("", viewModel.state.value.input)
    }

    @Test
    fun `kezelnie kell a sorban érkező több üzenetet adatvesztés nélkül`() = runTest {
        val messageFlow = MutableSharedFlow<Message>(replay = 1)
        every { mockStomp.messages } returns messageFlow
        every { mockStomp.presence } returns MutableStateFlow(emptyMap())
        every { mockStomp.typingStatus } returns MutableSharedFlow()

        val chatManager = ChatManager(mockChatUseCases, mockStomp, mockSession, mockImageUrlHelper, testDispatcher)

        val msg1 = Message(id = "m1", conversationId = "c1", content = "Első", senderId = "user2", postId = "", imageUrl = null, createdAt = LocalDateTime.now(), status = MessageStatus.DELIVERED)
        val msg2 = Message(id = "m2", conversationId = "c1", content = "Második", senderId = "user2", postId = "", imageUrl = null, createdAt = LocalDateTime.now(), status = MessageStatus.DELIVERED)

        messageFlow.emit(msg1)
        messageFlow.emit(msg2)

        advanceUntilIdle()

        val messagesInCache = chatManager.messageCache.value["c1"]

        org.junit.Assert.assertNotNull("A cache nem lehet null", messagesInCache)
        org.junit.Assert.assertEquals(2, messagesInCache?.size)
        org.junit.Assert.assertEquals("m1", messagesInCache?.get(0)?.id)
        org.junit.Assert.assertEquals("m2", messagesInCache?.get(1)?.id)
    }
}
