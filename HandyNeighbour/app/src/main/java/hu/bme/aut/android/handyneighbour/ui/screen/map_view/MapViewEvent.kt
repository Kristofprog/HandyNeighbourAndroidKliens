package hu.bme.aut.android.handyneighbour.ui.screen.map_view

import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost

sealed class MapViewEvent {
    data class SelectMarker(val post: ServicePost) : MapViewEvent()
    data class ViewDetails(val post: ServicePost) : MapViewEvent()

    object ToggleFilter : MapViewEvent()
    object DismissPost : MapViewEvent()

    object DismissViewDetails : MapViewEvent()

    data class SendMessage(val message: String, val post: ServicePost) : MapViewEvent()

    // Filter updates
    data class UpdateFilters(
        val type: String? = null,
        val category: String? = null,
        val priceRange: ClosedFloatingPointRange<Float>? = null
    ) : MapViewEvent()

    object Refresh : MapViewEvent()
}