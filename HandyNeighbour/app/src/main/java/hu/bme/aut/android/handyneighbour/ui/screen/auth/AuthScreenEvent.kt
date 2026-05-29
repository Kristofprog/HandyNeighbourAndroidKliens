package hu.bme.aut.android.handyneighbour.ui.screen.auth

sealed class AuthScreenEvent {
    data class ModeChanged(val mode: AuthMode) : AuthScreenEvent()
    data class FirstNameChanged(val value: String) : AuthScreenEvent()
    data class LastNameChanged(val value: String) : AuthScreenEvent()
    data class EmailChanged(val value: String) : AuthScreenEvent()
    data class PhoneChanged(val value: String) : AuthScreenEvent()
    data class PasswordChanged(val value: String) : AuthScreenEvent()
    data class ConfirmPasswordChanged(val value: String) : AuthScreenEvent()
    object TogglePasswordVisibility : AuthScreenEvent()
    object ToggleConfirmPasswordVisibility : AuthScreenEvent()
    object Submit : AuthScreenEvent()
}
