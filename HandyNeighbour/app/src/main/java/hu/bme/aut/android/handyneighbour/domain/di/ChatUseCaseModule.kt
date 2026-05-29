package hu.bme.aut.android.handyneighbour.domain.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import hu.bme.aut.android.handyneighbour.data.repository.chat.IChatRepository
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.AllChatUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.GetConversationHistoryUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.GetConversationWithUserUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.GetMyConversationsUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.UpdateGroupPhotoUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.UpdateGroupTitleUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.UploadChatImageUseCase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ChatUseCaseModule {

    @Provides
    @Singleton
    fun provideGetConversationHistoryUseCase(
        repository: IChatRepository
    ): GetConversationHistoryUseCase = GetConversationHistoryUseCase(repository)

    @Provides
    @Singleton
    fun provideGetConversationWithUserUseCase(
        repository: IChatRepository
    ): GetConversationWithUserUseCase = GetConversationWithUserUseCase(repository)

    @Provides
    @Singleton
    fun provideGetMyConversationsUseCase(
        repository: IChatRepository
    ): GetMyConversationsUseCase = GetMyConversationsUseCase(repository)

    @Provides
    @Singleton
    fun provideUpdateGroupPhotoUseCase(
        repository: IChatRepository
    ): UpdateGroupPhotoUseCase = UpdateGroupPhotoUseCase(repository)


    @Provides
    @Singleton
    fun provideUpdateGroupTitleUseCase(
        repository: IChatRepository
    ): UpdateGroupTitleUseCase = UpdateGroupTitleUseCase(repository)


    @Provides
    @Singleton
    fun provideUploadChatImageUseCase(
        repository: IChatRepository
    ): UploadChatImageUseCase = UploadChatImageUseCase(repository)

    @Provides
    @Singleton
    fun provideAllChatUseCases(
        repository: IChatRepository,
        getConversationHistory: GetConversationHistoryUseCase,
        getConversationWithUser: GetConversationWithUserUseCase,
        getMyConversations: GetMyConversationsUseCase,
        updateGroupPhoto: UpdateGroupPhotoUseCase,
        updateGroupTitle: UpdateGroupTitleUseCase,
        uploadChatImage: UploadChatImageUseCase
    ): AllChatUseCases = AllChatUseCases(
        repository,
        getConversationHistory,
        getConversationWithUser,
        getMyConversations,
        updateGroupPhoto,
        updateGroupTitle,
        uploadChatImage
    )
}