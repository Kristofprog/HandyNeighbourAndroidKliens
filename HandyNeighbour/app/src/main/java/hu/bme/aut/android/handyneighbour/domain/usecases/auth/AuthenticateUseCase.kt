package hu.bme.aut.android.handyneighbour.domain.usecases.auth

import hu.bme.aut.android.handyneighbour.data.auth.IAuthRepository
import hu.bme.aut.android.handyneighbour.data.auth.model.LoginRequest

class AuthenticateUseCase(private val repository: IAuthRepository) {
    suspend operator fun invoke(login: LoginRequest): Result<Unit> {
        return try {
            repository.signIn(login)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
