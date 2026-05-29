package hu.bme.aut.android.handyneighbour.domain.usecases.servicepost

import hu.bme.aut.android.handyneighbour.data.repository.servicepost.IPostRepository

class AllServicePostUseCases (
    val repository: IPostRepository,
    val createServicePost: CreateServicePostUseCase,
    val getAllServicePosts: GetAllServicePostsUseCase,
    val getCompanyPosts: GetCompanyPostsUseCase,
    val getMyServicePosts: GetMyServicePostsUseCase
)