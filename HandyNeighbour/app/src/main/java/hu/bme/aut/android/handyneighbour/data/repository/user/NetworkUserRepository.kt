package hu.bme.aut.android.handyneighbour.data.repository.user

import hu.bme.aut.android.handyneighbour.data.network.apis.UserApi
import hu.bme.aut.android.handyneighbour.domain.model.user.OutgoingUserDetail
import hu.bme.aut.android.handyneighbour.domain.model.user.PreferenceOptions
import hu.bme.aut.android.handyneighbour.domain.model.user.UserDetailDto
import hu.bme.aut.android.handyneighbour.ui.util.MultipartHelper
import jakarta.inject.Inject
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class NetworkUserRepository @Inject constructor(
    private val userApi: UserApi
) : IUserRepository {
    override suspend fun getPreferenceOptions(): Result<PreferenceOptions> {
        return try {
            val response = userApi.getPreferenceOptions()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserDetail(): Result<UserDetailDto> {
        return try {
            val response = userApi.getMyData()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateUserProfile(user: OutgoingUserDetail): Result<UserDetailDto> {
        return try {
            val response = userApi.updatePreference(user)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun uploadAvatar(file: File): Result<String> {
        return try {
            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("file", file.name, requestFile)

            val response = userApi.updateAvatar(body)

            if (response.isSuccessful) {
                val fileName = response.body()?.string() ?: ""
                Result.success(fileName)
            } else {
                Result.failure(Exception("Upload failed with code: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
