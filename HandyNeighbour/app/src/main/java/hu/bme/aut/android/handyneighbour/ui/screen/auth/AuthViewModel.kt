package hu.bme.aut.android.handyneighbour.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.handyneighbour.data.auth.model.LoginRequest
import hu.bme.aut.android.handyneighbour.data.auth.model.RegisterRequest
import hu.bme.aut.android.handyneighbour.domain.usecases.auth.AllAuthenticationUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.validation.IsEmailValidUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.validation.PasswordsMatchUseCase
import hu.bme.aut.android.handyneighbour.ui.model.UiText
import hu.bme.aut.android.handyneighbour.ui.util.UiEvent
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authUseCases: AllAuthenticationUseCases,
    private val isEmailValid: IsEmailValidUseCase,
    private val passwordsMatch: PasswordsMatchUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthScreenState())
    val state = _state.asStateFlow()

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onEvent(event: AuthScreenEvent) {
        when (event) {
            is AuthScreenEvent.ModeChanged -> {
                _state.update { 
                    AuthScreenState(mode = event.mode) 
                }
            }
            is AuthScreenEvent.FirstNameChanged -> {
                _state.update { it.copy(firstName = event.value, firstNameError = null) }
            }
            is AuthScreenEvent.LastNameChanged -> {
                _state.update { it.copy(lastName = event.value, lastNameError = null) }
            }
            is AuthScreenEvent.EmailChanged -> {
                _state.update { it.copy(email = event.value, emailError = null) }
            }
            is AuthScreenEvent.PhoneChanged -> {
                _state.update { it.copy(phone = event.value, phoneError = null) }
            }
            is AuthScreenEvent.PasswordChanged -> {
                _state.update { it.copy(password = event.value, passwordError = null) }
            }
            is AuthScreenEvent.ConfirmPasswordChanged -> {
                _state.update { it.copy(confirmPassword = event.value, confirmPasswordError = null) }
            }
            is AuthScreenEvent.TogglePasswordVisibility -> {
                _state.update { it.copy(passwordVisibility = !it.passwordVisibility) }
            }
            is AuthScreenEvent.ToggleConfirmPasswordVisibility -> {
                _state.update { it.copy(confirmPasswordVisibility = !it.confirmPasswordVisibility) }
            }
            is AuthScreenEvent.Submit -> {
                onSubmit()
            }
        }
    }

    private fun validate(): Boolean {
        var isValid = true
        val currentState = state.value
        
        if (!isEmailValid(currentState.email)) {
            _state.update { it.copy(emailError = "Invalid email address.") }
            isValid = false
        }
        
        if (currentState.password.length < 6) {
            _state.update { it.copy(passwordError = "Min 6 characters.") }
            isValid = false
        }

        if (currentState.mode == AuthMode.REGISTER) {
            if (currentState.firstName.isBlank()) {
                _state.update { it.copy(firstNameError = "Required.") }
                isValid = false
            }
            if (currentState.lastName.isBlank()) {
                _state.update { it.copy(lastNameError = "Required.") }
                isValid = false
            }
            if (currentState.phone.length < 10) {
                _state.update { it.copy(phoneError = "Invalid phone.") }
                isValid = false
            }
            if (!passwordsMatch(currentState.password, currentState.confirmPassword)) {
                _state.update { it.copy(confirmPasswordError = "No match.") }
                isValid = false
            }
        }
        
        return isValid
    }

    private fun onSubmit() {
        if (!validate()) return

        val currentState = state.value
        _state.update { it.copy(isLoading = true, globalError = null, successMessage = null) }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (currentState.mode == AuthMode.LOGIN) {
                    val result =
                        authUseCases.authenticate(
                            LoginRequest(
                                currentState.email,
                                currentState.password
                            )
                        )
                    result.onSuccess {
                        _state.update { it.copy(successMessage = "Welcome back!") }
                        _uiEvent.send(UiEvent.Success)
                    }.onFailure { e ->
                        _state.update { it.copy(globalError = e.message ?: "Login failed") }
                        _uiEvent.send(
                            UiEvent.Failure(
                                UiText.DynamicString(
                                    e.message ?: "Login failed"
                                )
                            )
                        )
                    }
                } else {
                    val authResult = authUseCases.signUp(
                        RegisterRequest(
                            fullName = "${currentState.firstName} ${currentState.lastName}",
                            email = currentState.email,
                            phoneNumber = currentState.phone,
                            password = currentState.password
                        )
                    )
                    authResult.onSuccess {
                        _state.update { it.copy(successMessage = "Account created!") }
                        // Switch to login after successful registration
                        kotlinx.coroutines.delay(2000)
                        onEvent(AuthScreenEvent.ModeChanged(AuthMode.LOGIN))
                    }.onFailure { e ->
                        _state.update { it.copy(globalError = "Failed to save profile") }
                    }
                }.onFailure { e ->
                    _state.update { it.copy(globalError = e.message ?: "Sign up failed") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(globalError = e.message ?: "An error occurred") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}
