package hu.bme.aut.android.handyneighbour.domain.usecases.servicepost

import hu.bme.aut.android.handyneighbour.data.repository.servicepost.IPostRepository
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost

class GetMyServicePostsUseCase(private val repository: IPostRepository) {
    suspend operator fun invoke(): Result<List<ServicePost>> {
        return try {
            repository.getMyPosts()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
