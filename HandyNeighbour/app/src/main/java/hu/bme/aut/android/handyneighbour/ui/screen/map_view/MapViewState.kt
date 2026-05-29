package hu.bme.aut.android.handyneighbour.ui.screen.map_view

import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost

sealed class MapViewState {
    object Loading : MapViewState()

    data class Success(
        val posts: List<ServicePost>,
        //Two-level selection
        val selectedPost: ServicePost? = null, // The InfoWindow
        val viewingPost: ServicePost? = null,  // The Full Detail Sheet

        //Filter values for the UI
        val isFilterOpen: Boolean = false,
        val filterType: String = "ALL", // "ALL", "OFFER", "REQUEST"
        val filterCategory: String = "ALL",
        val priceRange: ClosedFloatingPointRange<Float> = 0f..1000000f,

        //Computed lists for the Filter Bar
        val availableCategories: List<String> = emptyList(),
        val maxPrice: Float = 1000000f,

        //Sending message
        val isSending: Boolean = false,
        val sendSuccess: Boolean = false
    ) : MapViewState()

    data class Error(val error: Throwable) : MapViewState()
}