package hu.bme.aut.android.handyneighbour.domain.model.company

import java.time.LocalDateTime

data class Company(
    val id: String,
    val name: String,
    val description: String,
    val logoUrl: String?,
    val ownerId: String,
    val createdAt: LocalDateTime,
)

data class OutgoingCompany(
    val name: String,
    val description: String,
    val logoUrl: String? = null
)