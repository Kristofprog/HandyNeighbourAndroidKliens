package hu.bme.aut.android.handyneighbour.domain.usecases.validation

import jakarta.inject.Inject

class IsEmailValidUseCase @Inject constructor() {
    private val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()

    operator fun invoke(email: String): Boolean {
        return email.isNotBlank() && emailRegex.matches(email)
    }
}
