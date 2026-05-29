package hu.bme.aut.android.handyneighbour.ui.util

import hu.bme.aut.android.handyneighbour.data.network.NetworkConfig.BASE_URL
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class ImageUrlHelper @Inject constructor() {

    fun getChatPictureUrl(convId: String, fileName: String?): String? {
        if (fileName == null || fileName == "") return null
        return "$BASE_URL/api/images/conversations/$convId/$fileName"
    }

    fun getPostPictureUrl(postId: String, isThumb: Boolean, fileName: String?): String? {
        if (fileName == null) return null
        val prefix = if (isThumb) "thumb_" else ""
        return "$BASE_URL/api/images/posts/$postId/$prefix$fileName"
    }

    fun getUserAvatarUrl(userId: String, isThumb: Boolean, fileName: String?): String? {
        println("getUserAvatarUrl called with userId: $userId, isThumb: $isThumb, fileName: $fileName")
        if (fileName == null) return null
        val prefix = if (isThumb) "thumb_" else ""
        return "$BASE_URL/api/images/profiles/$userId/$prefix$fileName"
    }

    fun getGroupPicUrl(convId: String, fileName: String?, isThumb: Boolean): String? {
        if (fileName == null) return null
        val prefix = if (isThumb) "thumb_" else ""
        return "$BASE_URL/api/images/conversations/$convId/$prefix$fileName"
    }

    fun getCompanyLogoUrl(companyId: String, isThumb: Boolean, fileName: String?): String? {
        if (fileName == null) return null
        val prefix = if (isThumb) "thumb_" else ""
        return "$BASE_URL/api/images/companies/$companyId/$prefix$fileName"
    }
}