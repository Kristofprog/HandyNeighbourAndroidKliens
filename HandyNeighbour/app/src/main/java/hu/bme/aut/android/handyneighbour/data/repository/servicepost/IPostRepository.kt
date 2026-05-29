package hu.bme.aut.android.handyneighbour.data.repository.servicepost

import hu.bme.aut.android.handyneighbour.domain.model.servicepost.OutgoingServicePost
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import okhttp3.MultipartBody
import java.io.File

interface IPostRepository {
    suspend fun createPost(post: OutgoingServicePost, mainImage: File?, gallery: List<File>): Result<ServicePost>

    suspend fun getAllPosts(): Result<List<ServicePost>>

    suspend fun getCompanyPosts(companyId: String): Result<List<ServicePost>>

    suspend fun getMyPosts(): Result<List<ServicePost>>

}