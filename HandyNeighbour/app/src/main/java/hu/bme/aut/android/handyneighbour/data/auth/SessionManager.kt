package hu.bme.aut.android.handyneighbour.data.auth

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import android.util.Base64
import hu.bme.aut.android.handyneighbour.data.network.StompManager
import jakarta.inject.Inject

data class AuthenticatedUser(val id: String)
class SessionManager @Inject constructor(
    private val tokenManager: TokenManager,
    private val stompManager: StompManager
) {
    
    private val _user = MutableStateFlow<AuthenticatedUser?>(null)
    val user: StateFlow<AuthenticatedUser?> = _user.asStateFlow()

    init {
        tokenManager.getToken()?.let { decodeAndSetUser(it) }
    }

    fun decodeAndSetUser(token: String) {
        try {
            val parts = token.split(".")
            if (parts.size >= 2) {
                val payload = String(Base64.decode(parts[1], Base64.DEFAULT))
                val jsonObject = JSONObject(payload)

                val userId = jsonObject.getString("sub")
                _user.value = AuthenticatedUser(id = userId)
                stompManager.connect()
            }
        } catch (e: Exception) {
            _user.value = null
        }
    }

    fun logout() {
        tokenManager.clearToken()
        _user.value = null
    }

    val isLoggedIn: Boolean get() = _user.value != null
}