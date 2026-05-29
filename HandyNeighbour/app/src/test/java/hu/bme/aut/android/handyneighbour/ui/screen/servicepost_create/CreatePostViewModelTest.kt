package hu.bme.aut.android.handyneighbour.ui.screen.servicepost_create

import android.content.Context
import android.net.Uri
import app.cash.turbine.test
import hu.bme.aut.android.handyneighbour.data.auth.AuthenticatedUser
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.data.repository.company.ICompanyRepository
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.AllServicePostUseCases
import hu.bme.aut.android.handyneighbour.ui.model.UiText
import hu.bme.aut.android.handyneighbour.ui.util.UiEvent
import hu.bme.aut.android.handyneighbour.ui.util.UriToFileHelper
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class CreatePostViewModelTest {
    private val mockServiceUseCases = mockk<AllServicePostUseCases>(relaxed = true)
    private val mockCompanyRepo = mockk<ICompanyRepository>(relaxed = true)
    private val mockSession = mockk<SessionManager>(relaxed = true)
    private val context = mockk<Context>(relaxed = true)

    private lateinit var viewModel: CreatePostViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        mockkObject(UriToFileHelper)
        every { UriToFileHelper.getFile(any(), any()) } returns File("test.jpg")

        every { mockSession.user } returns MutableStateFlow(AuthenticatedUser("user-123"))

        coEvery { mockCompanyRepo.getMyCompany() } returns Result.success(null)

        viewModel = CreatePostViewModel(context, mockServiceUseCases, mockCompanyRepo, mockSession)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkObject(UriToFileHelper)
    }

    @Test
    fun `Cím változás esemény hatására a state frissül`() = runTest {
        val testTitle = "Kertgondozás"
        viewModel.onEvent(CreatePostEvent.TitleChanged(testTitle))

        assert(viewModel.state.value.title == testTitle)
    }

    @Test
    fun `Beküldés cím vagy kategória nélkül hiba eseményt vált ki`() = runTest {
        viewModel.uiEvent.test {
            viewModel.onEvent(CreatePostEvent.Submit)

            val event = awaitItem()
            assert(event is UiEvent.Failure)

            val message = (event as UiEvent.Failure).message
            if (message is UiText.DynamicString) {
                assert(message.value.contains("required", ignoreCase = true))
            }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `Sikeres beküldés érvényes adatokkal meghívja a use case-t`() = runTest {
        viewModel.onEvent(CreatePostEvent.TitleChanged("Fűnyírás"))
        viewModel.onEvent(CreatePostEvent.CategoryChanged("Kert"))
        viewModel.onEvent(CreatePostEvent.LocationSelected(47.0, 19.0))
        viewModel.onEvent(CreatePostEvent.ImagesSelected(listOf(mockk<Uri>(relaxed = true))))

        viewModel.onEvent(CreatePostEvent.Submit)

        advanceUntilIdle()

        coVerify { mockServiceUseCases.createServicePost(any(), any(), any()) }
    }
}
