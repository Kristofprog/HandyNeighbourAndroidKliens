package hu.bme.aut.android.handyneighbour.domain.usecases.chat

import hu.bme.aut.android.handyneighbour.data.repository.chat.IChatRepository

class UpdateGroupTitleUseCase(private val repository: IChatRepository) {
    suspend operator fun invoke(conversationId: String, title: String): Result<Unit> {
        return try {
            repository.updateGroupTitle(conversationId, title)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
