package hu.bme.aut.android.handyneighbour.data.network.apis

import hu.bme.aut.android.handyneighbour.domain.model.notification.Notification
import retrofit2.http.GET

interface NotificationApi {
    @GET("/api/notifications/history")
    suspend fun getNotificationHistory(): List<Notification>
}