package hu.bme.aut.android.handyneighbour.domain.usecases.user

import hu.bme.aut.android.handyneighbour.data.repository.user.IUserRepository
import java.io.File

class UploadAvatarUseCase(private val repository: IUserRepository) {
    suspend operator fun invoke(file: File): Result<String> {
        return try {
            repository.uploadAvatar(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
