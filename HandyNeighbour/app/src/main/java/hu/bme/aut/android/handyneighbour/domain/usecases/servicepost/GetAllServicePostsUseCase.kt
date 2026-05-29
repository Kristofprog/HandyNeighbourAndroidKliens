package hu.bme.aut.android.handyneighbour.domain.usecases.servicepost

import hu.bme.aut.android.handyneighbour.data.repository.servicepost.IPostRepository
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import java.io.IOException

class GetAllServicePostsUseCase(private val repository: IPostRepository) {

    suspend operator fun invoke(): Result<List<ServicePost>>{
        return try {
            repository.getAllPosts()
        } catch (e: IOException) {
            Result.failure(e)
        }
    }

}