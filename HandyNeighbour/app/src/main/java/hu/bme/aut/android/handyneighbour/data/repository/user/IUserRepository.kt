package hu.bme.aut.android.handyneighbour.data.repository.user

import hu.bme.aut.android.handyneighbour.domain.model.user.OutgoingUserDetail
import hu.bme.aut.android.handyneighbour.domain.model.user.PreferenceOptions
import hu.bme.aut.android.handyneighbour.domain.model.user.UserDetailDto
import java.io.File

interface IUserRepository {
    suspend fun getPreferenceOptions(): Result<PreferenceOptions>

    suspend fun getUserDetail(): Result<UserDetailDto>

    suspend fun updateUserProfile(user: OutgoingUserDetail): Result<UserDetailDto>

    suspend fun uploadAvatar(file: File): Result<String>
}