package hu.bme.aut.android.handyneighbour.domain.model.servicepost

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class ServicePost (
    val id: String,
    val ownerId: String,
    val companyId: String?,
    val ownerName: String,
    val ownerUrl: String,
    val mainImage: String,
    val gallery: List<String>,
    val title: String,
    val category: String,
    val description: String,
    val price: Double,
    val latitude: Double,
    val longitude: Double,
    val type: PostType,
    @kotlinx.serialization.Transient
    val createdAt: LocalDateTime? = null
)

@Serializable
data class OutgoingServicePost (
    val companyId: String?,
    val title: String,
    val category: String,
    val description: String,
    val price: Double,
    val latitude: Double,
    val longitude: Double,
    val type: PostType
)
