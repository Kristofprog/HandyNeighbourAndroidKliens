package hu.bme.aut.android.handyneighbour.domain.usecases.validation

import jakarta.inject.Inject

class PasswordsMatchUseCase @Inject constructor() {
    operator fun invoke(password: String, confirmPassword: String): Boolean =
        password == confirmPassword
}