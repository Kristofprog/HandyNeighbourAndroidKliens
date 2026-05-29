package hu.bme.aut.android.handyneighbour.data.network.apis

import hu.bme.aut.android.handyneighbour.data.auth.model.AuthResponse
import hu.bme.aut.android.handyneighbour.data.auth.model.LoginRequest
import hu.bme.aut.android.handyneighbour.data.auth.model.RegisterRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("/api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ResponseBody>
}
