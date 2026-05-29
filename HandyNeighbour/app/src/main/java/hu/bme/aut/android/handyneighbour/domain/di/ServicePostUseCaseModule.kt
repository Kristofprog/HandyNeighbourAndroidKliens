package hu.bme.aut.android.handyneighbour.domain.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import hu.bme.aut.android.handyneighbour.data.repository.servicepost.IPostRepository
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.AllServicePostUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.CreateServicePostUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.GetAllServicePostsUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.GetCompanyPostsUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.GetMyServicePostsUseCase
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ServicePostUseCaseModule {

    @Provides
    @Singleton
    fun provideCreateServicePostUseCase(
        repository: IPostRepository
    ): CreateServicePostUseCase = CreateServicePostUseCase(repository)

    @Provides
    @Singleton
    fun provideGetAllServicePostsUseCase(
        repository: IPostRepository
    ): GetAllServicePostsUseCase = GetAllServicePostsUseCase(repository)

    @Provides
    @Singleton
    fun provideGetCompanyPostsUseCase(
        repository: IPostRepository
    ): GetCompanyPostsUseCase = GetCompanyPostsUseCase(repository)

    @Provides
    @Singleton
    fun provideGetMyServicePostsUseCase(
        repository: IPostRepository
    ): GetMyServicePostsUseCase = GetMyServicePostsUseCase(repository)

    @Provides
    @Singleton
    fun provideAllServicePostUseCases(
        repository: IPostRepository,
        createServicePostUseCase: CreateServicePostUseCase,
        getAllServicePostsUseCase: GetAllServicePostsUseCase,
        getCompanyPostsUseCase: GetCompanyPostsUseCase,
        getMyServicePostsUseCase: GetMyServicePostsUseCase
    ): AllServicePostUseCases = AllServicePostUseCases(
        repository,
        createServicePostUseCase,
        getAllServicePostsUseCase,
        getCompanyPostsUseCase,
        getMyServicePostsUseCase,
    )
}