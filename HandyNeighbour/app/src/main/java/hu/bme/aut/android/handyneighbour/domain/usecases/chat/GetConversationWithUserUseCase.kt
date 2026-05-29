package hu.bme.aut.android.handyneighbour.domain.usecases.chat

import hu.bme.aut.android.handyneighbour.data.repository.chat.IChatRepository

class GetConversationWithUserUseCase(private val repository: IChatRepository) {
    suspend operator fun invoke(userId: String): Result<String?> {
        return try {
            repository.getConversationWithUser(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
