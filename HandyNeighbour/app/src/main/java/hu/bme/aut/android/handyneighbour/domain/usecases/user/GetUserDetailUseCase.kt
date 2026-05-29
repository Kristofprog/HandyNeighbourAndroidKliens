package hu.bme.aut.android.handyneighbour.domain.usecases.user

import hu.bme.aut.android.handyneighbour.data.repository.user.IUserRepository
import hu.bme.aut.android.handyneighbour.domain.model.user.UserDetailDto

class GetUserDetailUseCase(private val repository: IUserRepository) {
    suspend operator fun invoke(): Result<UserDetailDto> {
        return try {
            repository.getUserDetail()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
