package hu.bme.aut.android.handyneighbour.ui.screen.profile

import android.net.Uri

sealed class ProfileEvent {
    // Lifecycle Actions
    object ToggleEdit : ProfileEvent()
    object Save : ProfileEvent()
    object SignOut : ProfileEvent()

    // Avatar Actions
    data class UploadAvatar(val uri: Uri) : ProfileEvent()

    // Identity Field Updates
    data class NameChanged(val value: String) : ProfileEvent()
    data class PhoneChanged(val value: String) : ProfileEvent()

    // Preference Updates
    data class NotifyToggle(val value: Boolean) : ProfileEvent()
    data class RadiusChanged(val value: Float) : ProfileEvent()
    data class CategoriesChanged(val value: List<String>) : ProfileEvent()
}