package hu.bme.aut.android.handyneighbour.data.auth

import hu.bme.aut.android.handyneighbour.data.network.apis.AuthApi
import hu.bme.aut.android.handyneighbour.data.auth.model.LoginRequest
import hu.bme.aut.android.handyneighbour.data.auth.model.RegisterRequest
import javax.inject.Inject

class NetworkAuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) : IAuthRepository {

    override suspend fun signIn(login: LoginRequest) {
        try {
            val response = authApi.login(login)
            tokenManager.saveToken(response.token)
        } catch (e: Exception) {
            throw Exception("Login failed: ${e.message}")
        }
    }

    override suspend fun signUp(register: RegisterRequest): String {
        val response = authApi.register(register)

        if (response.isSuccessful) {
            val successMessage = response.body()?.string() ?: ""
            return successMessage
        } else {
            val errorMsg = response.errorBody()?.string() ?: "Registration failed"
            throw Exception(errorMsg)
        }
    }

    override suspend fun signOut() {
        tokenManager.clearToken()
    }
}
