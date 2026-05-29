package hu.bme.aut.android.handyneighbour.domain.model.servicepost

import kotlinx.serialization.Serializable

@Serializable
enum class PostType {
    OFFER,  // I am a provider (Blue Marker)
    REQUEST // I need help (Red Marker)
}
