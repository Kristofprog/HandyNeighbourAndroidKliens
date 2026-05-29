package hu.bme.aut.android.handyneighbour.domain.usecases.chat

import hu.bme.aut.android.handyneighbour.data.repository.chat.IChatRepository
import java.io.File

class UploadChatImageUseCase(private val repository: IChatRepository) {
    suspend operator fun invoke(conversationId: String, chatImage: File): Result<String> {
        return try {
            repository.uploadChatImage(conversationId, chatImage)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
