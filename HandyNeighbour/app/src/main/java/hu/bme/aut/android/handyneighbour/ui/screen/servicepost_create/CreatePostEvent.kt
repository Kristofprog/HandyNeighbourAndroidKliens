package hu.bme.aut.android.handyneighbour.ui.screen.servicepost_create

import android.net.Uri

sealed class CreatePostEvent {
    data class TitleChanged(val text: String) : CreatePostEvent()
    data class CategoryChanged(val text: String) : CreatePostEvent()
    data class DescriptionChanged(val text: String) : CreatePostEvent()
    data class PriceChanged(val text: String) : CreatePostEvent()
    data class IsProviderChanged(val isProvider: Boolean) : CreatePostEvent()
    data class LocationSelected(val lat: Double, val lng: Double) : CreatePostEvent()
    data class ImagesSelected(val uris: List<Uri>) : CreatePostEvent()
    data class ImageRemoved(val index: Int) : CreatePostEvent()
    data class SetMainImage(val index: Int) : CreatePostEvent()
    data class PostAsCompanyChanged(val postAsCompany: Boolean) : CreatePostEvent()
    object ToggleLocationPicker : CreatePostEvent()
    object Submit : CreatePostEvent()
}