package hu.bme.aut.android.handyneighbour.domain.usecases.chat

import hu.bme.aut.android.handyneighbour.data.repository.chat.IChatRepository
import java.io.File

class UpdateGroupPhotoUseCase(private val repository: IChatRepository) {
    suspend operator fun invoke(conversationId: String, file: File): Result<Unit> {
        return try {
            repository.updateGroupPhoto(conversationId, file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
