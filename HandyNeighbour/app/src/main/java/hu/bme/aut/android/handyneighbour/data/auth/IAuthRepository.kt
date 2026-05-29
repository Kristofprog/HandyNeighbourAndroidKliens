package hu.bme.aut.android.handyneighbour.data.auth

import hu.bme.aut.android.handyneighbour.data.auth.model.LoginRequest
import hu.bme.aut.android.handyneighbour.data.auth.model.RegisterRequest

interface IAuthRepository {
    suspend fun signUp(register: RegisterRequest): String

    suspend fun signIn(login: LoginRequest)

    suspend fun signOut()
}