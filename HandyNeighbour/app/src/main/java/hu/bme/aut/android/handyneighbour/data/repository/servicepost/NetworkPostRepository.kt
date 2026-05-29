package hu.bme.aut.android.handyneighbour.data.repository.servicepost

import hu.bme.aut.android.handyneighbour.data.network.apis.PostApi
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.OutgoingServicePost
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import hu.bme.aut.android.handyneighbour.ui.util.MultipartHelper
import jakarta.inject.Inject
import java.io.File

class NetworkPostRepository @Inject constructor(
    private val postApi: PostApi
) : IPostRepository {
    override suspend fun createPost(
        post: OutgoingServicePost,
        mainImage: File?,
        gallery: List<File>
    ): Result<ServicePost> {
        return try {
            // Using helper for the Object part
            val postPart = MultipartHelper.createPartFromObject(post, "post")

            // Using helper for the File parts
            val mainImagePart = mainImage?.let {
                MultipartHelper.createPartFromFile(it, "mainImage")
            }

            val galleryParts = gallery.map { file ->
                MultipartHelper.createPartFromFile(file, "gallery")
            }

            val result = postApi.createPost(
                post = postPart,
                mainImage = mainImagePart,
                gallery = galleryParts.ifEmpty { null }
            )

            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAllPosts(): Result<List<ServicePost>> {
        return try {
            val response = postApi.getAllPostsExceptMine()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCompanyPosts(companyId: String): Result<List<ServicePost>> {
        return try {
            val response = postApi.getCompanyPosts(companyId)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    override suspend fun getMyPosts(): Result<List<ServicePost>> {
        return try {
            val response = postApi.getMyPosts()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
