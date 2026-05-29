package hu.bme.aut.android.handyneighbour.domain.usecases.chat

import hu.bme.aut.android.handyneighbour.data.repository.chat.IChatRepository
import hu.bme.aut.android.handyneighbour.domain.model.message.Message

class GetConversationHistoryUseCase(private val repository: IChatRepository) {
    suspend operator fun invoke(conversationId: String, idFrom: String, count: Int): Result<List<Message>> {
        return try {
            repository.getConversationHistory(conversationId, idFrom, count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
