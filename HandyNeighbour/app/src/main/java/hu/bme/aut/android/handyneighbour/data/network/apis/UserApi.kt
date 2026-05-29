package hu.bme.aut.android.handyneighbour.data.network.apis

import hu.bme.aut.android.handyneighbour.domain.model.user.OutgoingUserDetail
import hu.bme.aut.android.handyneighbour.domain.model.user.PreferenceOptions
import hu.bme.aut.android.handyneighbour.domain.model.user.UserDetailDto
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface UserApi {
    @GET("/api/users/me")
    suspend fun getMyData(): UserDetailDto

    @POST("/api/users/update-preference")
    suspend fun updatePreference(@Body user: OutgoingUserDetail): UserDetailDto


    @GET("/api/users/get-preference-options")
    suspend fun getPreferenceOptions(): PreferenceOptions

    @Multipart
    @POST("/api/users/avatar")
    suspend fun updateAvatar(@Part photo: MultipartBody.Part): Response<ResponseBody>
}