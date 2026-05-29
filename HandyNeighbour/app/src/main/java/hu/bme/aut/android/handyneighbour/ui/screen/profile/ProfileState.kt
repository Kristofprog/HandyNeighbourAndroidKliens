package hu.bme.aut.android.handyneighbour.ui.screen.profile

import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import hu.bme.aut.android.handyneighbour.domain.model.user.PreferenceOptions
import hu.bme.aut.android.handyneighbour.domain.model.user.UserDetailDto

data class ProfileState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isEditing: Boolean = false,

    // User Data
    val userId: String,
    val user: UserDetailDto? = null,
    val myPosts: List<ServicePost> = emptyList(),
    val preferenceOptions: PreferenceOptions? = null,

    // Form Data
    val editFullName: String = "",
    val editPhoneNumber: String = "",
    val editNotifyOnMatch: Boolean = true,
    val editMaxMatchDistance: Float = 5f,
    val editInterestedCategories: List<String> = emptyList()
)