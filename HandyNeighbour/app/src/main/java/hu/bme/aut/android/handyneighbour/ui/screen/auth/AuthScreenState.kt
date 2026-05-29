package hu.bme.aut.android.handyneighbour.ui.screen.auth

data class AuthScreenState(
    val mode: AuthMode = AuthMode.LOGIN,
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val passwordVisibility: Boolean = false,
    val confirmPasswordVisibility: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val phoneError: String? = null,
    val confirmPasswordError: String? = null,
    val globalError: String? = null,
    val successMessage: String? = null
)
