package hu.bme.aut.android.handyneighbour.domain.usecases.chat

import hu.bme.aut.android.handyneighbour.data.repository.chat.IChatRepository

class AllChatUseCases (
    val repository: IChatRepository,
    val getConversationHistory: GetConversationHistoryUseCase,
    val getConversationWithUser: GetConversationWithUserUseCase,
    val getMyConversations: GetMyConversationsUseCase,
    val updateGroupPhoto: UpdateGroupPhotoUseCase,
    val updateGroupTitle: UpdateGroupTitleUseCase,
    val uploadChatImage: UploadChatImageUseCase
)