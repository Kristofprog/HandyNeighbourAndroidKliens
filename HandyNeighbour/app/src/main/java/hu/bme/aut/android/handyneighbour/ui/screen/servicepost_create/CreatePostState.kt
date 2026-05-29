package hu.bme.aut.android.handyneighbour.ui.screen.servicepost_create

import android.net.Uri

data class CreatePostState(
    val hasCompany: Boolean = false,
    val postAsCompany: Boolean = false,
    val companyId: String? = null,
    val images: List<Uri> = emptyList(),
    val mainImageIndex: Int = 0,
    val title: String = "",
    val category: String = "",
    val description: String = "",
    val price: String = "",
    val isProvider: Boolean = true,
    val isLoading: Boolean = false,
    val selectedLatitude: Double? = null,
    val selectedLongitude: Double? = null,
    val isLocationPickerOpen: Boolean = false
)