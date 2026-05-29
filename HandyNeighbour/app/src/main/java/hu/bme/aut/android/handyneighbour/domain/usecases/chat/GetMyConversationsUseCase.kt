package hu.bme.aut.android.handyneighbour.domain.usecases.chat

import hu.bme.aut.android.handyneighbour.data.repository.chat.IChatRepository
import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationItem

class GetMyConversationsUseCase(private val repository: IChatRepository) {
    suspend operator fun invoke(): Result<List<ConversationItem>> {
        return try {
            repository.getMyConversations()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
