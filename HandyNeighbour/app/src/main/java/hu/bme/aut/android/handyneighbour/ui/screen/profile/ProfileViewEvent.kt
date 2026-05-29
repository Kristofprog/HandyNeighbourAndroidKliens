package hu.bme.aut.android.handyneighbour.ui.screen.profile

import hu.bme.aut.android.handyneighbour.ui.model.UiText

sealed class ProfileViewEvent {
    object SignedOut : ProfileViewEvent()
    object SaveSuccess : ProfileViewEvent()
    data class Error(val message: UiText) : ProfileViewEvent()
}