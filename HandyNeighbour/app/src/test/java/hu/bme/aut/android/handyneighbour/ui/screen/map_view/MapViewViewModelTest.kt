package hu.bme.aut.android.handyneighbour.ui.screen.map_view

import app.cash.turbine.test
import hu.bme.aut.android.handyneighbour.data.auth.AuthenticatedUser
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.data.network.StompManager
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.PostType
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.AllChatUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.AllServicePostUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.GetAllServicePostsUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MapViewViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    
    private lateinit var viewModel: MapViewViewModel
    private val mockServiceUseCases = mockk<AllServicePostUseCases>()
    private val mockGetAllPostsUseCase = mockk<GetAllServicePostsUseCase>()
    private val mockChatUseCases = mockk<AllChatUseCases>()
    private val mockSessionManager = mockk<SessionManager>()
    private val mockStompManager = mockk<StompManager>(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        every { mockSessionManager.user } returns MutableStateFlow(AuthenticatedUser("user-123"))
        every { mockStompManager.posts } returns MutableSharedFlow()

        every { mockServiceUseCases.getAllServicePosts } returns mockGetAllPostsUseCase
        coEvery { mockGetAllPostsUseCase() } returns Result.success(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `viewModel kiszűri a user posztokat`() = runTest {
        val stompPostsFlow = MutableSharedFlow<ServicePost>()
        every { mockStompManager.posts } returns stompPostsFlow

        val posts = listOf(
            ServicePost(id = "1", ownerId = "user-123", title = "My Post", price = 10.0, latitude = 47.4980, longitude = 19.0403, category = "Test", type = PostType.OFFER, description = "Test", companyId = null, ownerName = "József", ownerUrl = "", mainImage = "main-image-url", gallery = listOf("gallery-image-url")),
            ServicePost(id = "2", ownerId = "other-456", title = "Other Post", price = 20.0, latitude = 47.4980, longitude = 19.0403, category = "Test", type = PostType.OFFER, description = "Test", companyId = null, ownerName = "Pista", ownerUrl = "", mainImage = "main-image-url", gallery = listOf("gallery-image-url"))
        )

        coEvery { mockServiceUseCases.getAllServicePosts() } returns Result.success(posts)

        viewModel = MapViewViewModel(mockServiceUseCases, mockChatUseCases, mockSessionManager, mockStompManager)

        viewModel.state.test {
            val loading = awaitItem()
            assert(loading is MapViewState.Loading)

            val successState = awaitItem()
            assert(successState is MapViewState.Success)

            val success = successState as MapViewState.Success

            println("Filtered posts count: ${success.posts.size}")

            assert(success.posts.size == 1) { "A szűrés után 1 posztnak kellene maradnia, de ${success.posts.size} van." }
            assert(success.posts[0].ownerId == "other-456")

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `új WebSocket poszt érkezése frissíti a listát`() = runTest {
        val stompFlow = MutableSharedFlow<ServicePost>()
        every { mockStompManager.posts } returns stompFlow

        viewModel = MapViewViewModel(mockServiceUseCases, mockChatUseCases, mockSessionManager, mockStompManager)
        advanceUntilIdle()

        val newPost = ServicePost(id = "99", ownerId = "other", title = "New", price = 10.0, latitude = 47.4980, longitude = 19.0403, category = "Test", type = PostType.OFFER, description = "Test", companyId = null, ownerName = "József", ownerUrl = "", mainImage = "main-image-url", gallery = listOf("gallery-image-url"))

        stompFlow.emit(newPost)
        advanceUntilIdle()

        val state = viewModel.state.value as MapViewState.Success
        assert(state.posts.any { it.id == "99" })
    }

    @Test
    fun `szűrés típus alapján működik`() = runTest {
        val posts = listOf(
            ServicePost(id = "1", ownerId = "other", title = "Offer", price = 10.0, latitude = 47.4, longitude = 19.0, category = "Test", type = PostType.OFFER, description = "Test", companyId = null, ownerName = "A", ownerUrl = "", mainImage = "", gallery = emptyList()),
            ServicePost(id = "2", ownerId = "other", title = "Request", price = 20.0, latitude = 47.4, longitude = 19.0, category = "Test", type = PostType.REQUEST, description = "Test", companyId = null, ownerName = "B", ownerUrl = "", mainImage = "", gallery = emptyList())
        )
        coEvery { mockGetAllPostsUseCase() } returns Result.success(posts)

        viewModel = MapViewViewModel(mockServiceUseCases, mockChatUseCases, mockSessionManager, mockStompManager)

        viewModel.state.test {
            awaitItem()
            awaitItem()

            viewModel.onEvent(MapViewEvent.UpdateFilters(type = "REQUEST"))

            var state = awaitItem() as MapViewState.Success
            if (state.posts.size > 1) {
                state = awaitItem() as MapViewState.Success
            }

            assert(state.posts.all { it.type == PostType.REQUEST })
            assert(state.posts.size == 1)
            cancelAndIgnoreRemainingEvents()
        }
    }
}