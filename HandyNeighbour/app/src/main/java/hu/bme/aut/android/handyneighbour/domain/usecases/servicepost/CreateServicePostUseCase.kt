package hu.bme.aut.android.handyneighbour.domain.usecases.servicepost

import hu.bme.aut.android.handyneighbour.data.repository.servicepost.IPostRepository
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.OutgoingServicePost
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import java.io.File

class CreateServicePostUseCase(private val repository: IPostRepository) {

    suspend operator fun invoke(post: OutgoingServicePost, mainImage: File, gallery: List<File>) : Result<ServicePost> {
        return try {
            repository.createPost(post, mainImage, gallery)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
