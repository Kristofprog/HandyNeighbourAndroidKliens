package hu.bme.aut.android.handyneighbour.ui.util

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

object MultipartHelper {

    //Converts an object to a JSON Multipart Part
    inline fun <reified T> createPartFromObject(obj: T, partName: String): MultipartBody.Part {
        val json = Json.encodeToString(obj)
        val requestBody = json.toRequestBody("application/json".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, null, requestBody)
    }

    //Converts a File to an Image Multipart Part
    fun createPartFromFile(file: File, partName: String): MultipartBody.Part {
        val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, requestBody)
    }
}
