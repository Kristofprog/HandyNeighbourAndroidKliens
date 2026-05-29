package hu.bme.aut.android.handyneighbour.domain.usecases.auth

import hu.bme.aut.android.handyneighbour.data.auth.IAuthRepository

class SignOutUseCase(private val repository: IAuthRepository) {
    suspend operator fun invoke(): Result<Unit> {
        return try {
            repository.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
