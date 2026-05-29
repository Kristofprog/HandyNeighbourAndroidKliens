package hu.bme.aut.android.handyneighbour.data.auth

import android.content.Context
import androidx.core.content.edit
import jakarta.inject.Inject

class TokenManager @Inject constructor(
    context: Context
) {
    private val prefs = context.getSharedPreferences("prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit { putString("jwt_token", token) }
    }

    fun getToken(): String? = prefs.getString("jwt_token", null)

    fun clearToken() {
        prefs.edit { remove("jwt_token") }
    }
}
