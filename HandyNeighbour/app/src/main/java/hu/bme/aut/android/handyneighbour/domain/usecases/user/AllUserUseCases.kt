package hu.bme.aut.android.handyneighbour.domain.usecases.user

import hu.bme.aut.android.handyneighbour.data.repository.user.IUserRepository

class AllUserUseCases (
    val repository: IUserRepository,
    val getUserDetail: GetUserDetailUseCase,
    val getPreferenceOptions: GetPreferenceOptionsUseCase,
    val uploadAvatar: UploadAvatarUseCase,
    val updateUserProfile: UpdateUserProfileUseCase
)