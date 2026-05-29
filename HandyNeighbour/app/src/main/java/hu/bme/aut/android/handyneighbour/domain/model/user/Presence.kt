package hu.bme.aut.android.handyneighbour.domain.model.user

import java.time.LocalDateTime

data class Presence (
    val userId: String,
    val online: Boolean,
    val lastSeen: LocalDateTime
)