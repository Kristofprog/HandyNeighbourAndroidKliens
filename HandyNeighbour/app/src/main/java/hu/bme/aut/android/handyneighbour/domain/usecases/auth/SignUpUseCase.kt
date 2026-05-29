package hu.bme.aut.android.handyneighbour.domain.usecases.auth

import hu.bme.aut.android.handyneighbour.data.auth.IAuthRepository
import hu.bme.aut.android.handyneighbour.data.auth.model.RegisterRequest

class SignUpUseCase(private val repository: IAuthRepository) {
    suspend operator fun invoke(register: RegisterRequest): Result<String> {
        return try {
            val uid = repository.signUp(register)
            Result.success(uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
