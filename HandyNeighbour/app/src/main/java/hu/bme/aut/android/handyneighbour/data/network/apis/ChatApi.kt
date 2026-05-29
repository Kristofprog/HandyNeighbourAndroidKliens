package hu.bme.aut.android.handyneighbour.data.network.apis

import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationItem
import hu.bme.aut.android.handyneighbour.domain.model.message.Message
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ChatApi {
    @GET("/api/conversations/my-conversations")
    suspend fun getMyConversations(): List<ConversationItem>

    @GET("/api/conversations/with")
    suspend fun getConversationWithUser(
            @Query("userId") userId: String
    ): String

    @GET("/api/messages/history")
    suspend fun getConversationHistory(
            @Query("conversationId") conversationId: String,
            @Query("id_from") idFrom: String,
            @Query("count") count: Int
    ): List<Message>

    @POST("/api/conversations/{conversationId}/title")
    suspend fun updateGroupTitle(
        @Path("conversationId") conversationId: String,
        @Query("newTitle") newTitle: String
    )

    @Multipart
    @POST("/api/conversations/{conversationId}/picture")
    suspend fun updateGroupPhoto(
        @Path("conversationId")conversationId: String,
        @Part photo: MultipartBody.Part
    )

    @Multipart
    @POST("/api/messages/{conversationId}/images")
    suspend fun uploadChatImage(
        @Path("conversationId") conversationId: String,
        @Part photo: MultipartBody.Part
    ): Response<ResponseBody>
}