package hu.bme.aut.android.handyneighbour.domain.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import hu.bme.aut.android.handyneighbour.data.repository.servicepost.IPostRepository
import hu.bme.aut.android.handyneighbour.data.repository.user.IUserRepository
import hu.bme.aut.android.handyneighbour.domain.usecases.user.AllUserUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.user.GetPreferenceOptionsUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.user.GetUserDetailUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.user.UpdateUserProfileUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.user.UploadAvatarUseCase
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UserUseCaseModule {

    @Provides
    @Singleton
    fun provideGetPreferenceOptionsUseCase(
        repository: IUserRepository
    ): GetPreferenceOptionsUseCase = GetPreferenceOptionsUseCase(repository)

    @Provides
    @Singleton
    fun provideGetUserDetailUseCase(
        repository: IUserRepository
    ): GetUserDetailUseCase = GetUserDetailUseCase(repository)

    @Provides
    @Singleton
    fun provideUploadAvatarUseCase(
        repository: IUserRepository
    ): UploadAvatarUseCase = UploadAvatarUseCase(repository)

    @Provides
    @Singleton
    fun provideUpdateUserProfileUseCase(
        repository: IUserRepository
    ): UpdateUserProfileUseCase = UpdateUserProfileUseCase(repository)

    @Provides
    @Singleton
    fun provideAllUserUseCases(
        repository: IUserRepository,
        getPreferenceOptions: GetPreferenceOptionsUseCase,
        getUserDetail: GetUserDetailUseCase,
        uploadAvatar: UploadAvatarUseCase,
        updateUserProfile: UpdateUserProfileUseCase
    ): AllUserUseCases = AllUserUseCases(
        repository,
        getUserDetail,
        getPreferenceOptions,
        uploadAvatar,
        updateUserProfile
    )
}