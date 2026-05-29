package hu.bme.aut.android.handyneighbour.data.repository.chat

import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationItem
import hu.bme.aut.android.handyneighbour.domain.model.message.Message
import java.io.File

interface IChatRepository {
    suspend fun getMyConversations(): Result<List<ConversationItem>>

    suspend fun getConversationWithUser(userId: String): Result<String?>

    suspend fun getConversationHistory(conversationId: String, idFrom: String, count: Int): Result<List<Message>>

    suspend fun updateGroupTitle(conversationId: String, title: String): Result<Unit>

    suspend fun updateGroupPhoto(conversationId: String, file: File): Result<Unit>

    suspend fun uploadChatImage(conversationId: String, file: File): Result<String>
}
