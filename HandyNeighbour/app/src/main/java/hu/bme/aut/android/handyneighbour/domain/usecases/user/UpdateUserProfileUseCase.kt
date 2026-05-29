package hu.bme.aut.android.handyneighbour.domain.usecases.user

import hu.bme.aut.android.handyneighbour.data.repository.user.IUserRepository
import hu.bme.aut.android.handyneighbour.domain.model.user.OutgoingUserDetail
import hu.bme.aut.android.handyneighbour.domain.model.user.UserDetailDto

class UpdateUserProfileUseCase(private val repository: IUserRepository) {
    suspend operator fun invoke(userDetail: OutgoingUserDetail): Result<UserDetailDto> {
        return try {
            repository.updateUserProfile(userDetail)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
