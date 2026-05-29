package hu.bme.aut.android.handyneighbour.ui.screen.auth

import com.google.common.truth.Truth.assertThat
import hu.bme.aut.android.handyneighbour.domain.usecases.auth.AllAuthenticationUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.validation.IsEmailValidUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.validation.PasswordsMatchUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private lateinit var viewModel: AuthViewModel
    private lateinit var authUseCases: AllAuthenticationUseCases
    private lateinit var isEmailValid: IsEmailValidUseCase
    private lateinit var passwordsMatch: PasswordsMatchUseCase

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        authUseCases = mock(AllAuthenticationUseCases::class.java)
        isEmailValid = mock(IsEmailValidUseCase::class.java)
        passwordsMatch = mock(PasswordsMatchUseCase::class.java)
        
        viewModel = AuthViewModel(authUseCases, isEmailValid, passwordsMatch)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `Amikor az EmailChanged event érkezik, state-ben az email mezőjének frissülnie kell`() = runTest {
        val testEmail = "test@example.com"
        viewModel.onEvent(AuthScreenEvent.EmailChanged(testEmail))
        
        assertThat(viewModel.state.value.email).isEqualTo(testEmail)
    }

    @Test
    fun `Ha a validáció sikertelen, akkor hiba üzenet kell megjelenjen`() = runTest {
        val invalidEmail = "invalid-email"
        `when`(isEmailValid(invalidEmail)).thenReturn(false)
        
        viewModel.onEvent(AuthScreenEvent.EmailChanged(invalidEmail))

        viewModel.onEvent(AuthScreenEvent.Submit)

        assertThat(viewModel.state.value.emailError).isNotNull()
    }
}
