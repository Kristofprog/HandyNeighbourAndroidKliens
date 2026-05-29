package hu.bme.aut.android.handyneighbour.domain.usecases.user

import hu.bme.aut.android.handyneighbour.data.repository.user.IUserRepository
import hu.bme.aut.android.handyneighbour.domain.model.user.PreferenceOptions

class GetPreferenceOptionsUseCase(private val repository: IUserRepository) {
    suspend operator fun invoke(): Result<PreferenceOptions> {
        return try {
            repository.getPreferenceOptions()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
