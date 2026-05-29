package hu.bme.aut.android.handyneighbour.data.repository.chat

import hu.bme.aut.android.handyneighbour.data.network.apis.ChatApi
import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationItem
import hu.bme.aut.android.handyneighbour.domain.model.message.Message
import hu.bme.aut.android.handyneighbour.ui.util.MultipartHelper
import jakarta.inject.Inject
import java.io.File

class NetworkChatRepository @Inject constructor(
    private val chatApi: ChatApi
) : IChatRepository {
    override suspend fun getMyConversations(): Result<List<ConversationItem>> {
        return try {
            val conversations = chatApi.getMyConversations()
            Result.success(conversations)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getConversationWithUser(userId: String): Result<String?> {
        return try {
            val conversationId = chatApi.getConversationWithUser(userId)
            Result.success(conversationId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getConversationHistory(
        conversationId: String,
        idFrom: String,
        count: Int
    ): Result<List<Message>> {
        return try {
            val messages = chatApi.getConversationHistory(conversationId, idFrom, count)
            Result.success(messages)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateGroupTitle(
        conversationId: String,
        title: String
    ): Result<Unit> {
        return try {
            chatApi.updateGroupTitle(conversationId, title)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateGroupPhoto(
        conversationId: String,
        file: File
    ): Result<Unit> {
        return try {
            val groupPhoto = MultipartHelper.createPartFromFile(file, "file")
            chatApi.updateGroupPhoto(conversationId, groupPhoto)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun uploadChatImage(
        conversationId: String,
        file: File
    ): Result<String> {
        return try {
            val chatImage = MultipartHelper.createPartFromFile(file, "file")
            val response = chatApi.uploadChatImage(conversationId, chatImage)

            if (response.isSuccessful) {
                val responseBody = response.body()?.string() ?: ""
                val jsonObject = org.json.JSONObject(responseBody)
                val fileName = jsonObject.getString("imageUrl")
                Result.success(fileName)
            } else {
                Result.failure(Exception("Upload failed with code: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
