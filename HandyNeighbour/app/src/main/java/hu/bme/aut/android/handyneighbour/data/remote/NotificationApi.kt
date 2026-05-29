package hu.bme.aut.android.handyneighbour.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

data class NotificationRequest(
    val receiverFcmToken: String,
    val title: String,
    val body: String,
    val chatId: String,
    val senderId: String
)

interface NotificationApi {
    @POST("send-notification")
    suspend fun sendNotification(@Body request: NotificationRequest)
}