package hu.bme.aut.android.handyneighbour.data.network.apis

import hu.bme.aut.android.handyneighbour.domain.model.servicepost.OutgoingServicePost
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import okhttp3.MultipartBody
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface PostApi {
    @Multipart
    @POST("/api/posts")
    suspend fun createPost(
        @Part post: MultipartBody.Part,
        @Part mainImage: MultipartBody.Part?,
        @Part gallery: List<MultipartBody.Part>?
    ): ServicePost

    @GET("/api/posts/my-posts")
    suspend fun getMyPosts(): List<ServicePost>

    @GET("/api/posts/companys-posts")
    suspend fun getCompanyPosts(
        @Query("companyId") companyId: String
    ): List<ServicePost>

    @GET("/api/posts/by-proximity")
    suspend fun getPostsByProximity(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("radius") radius: Double
    ): List<ServicePost>

    @GET("/api/posts/all-posts-except-mine")
    suspend fun getAllPostsExceptMine(): List<ServicePost>
}