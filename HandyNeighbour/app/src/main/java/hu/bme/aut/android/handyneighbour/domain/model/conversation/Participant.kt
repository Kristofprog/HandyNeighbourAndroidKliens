package hu.bme.aut.android.handyneighbour.domain.model.conversation

import java.time.LocalDateTime

data class Participant(
    val id: String,
    val name: String,
    val online: Boolean,
    val lastSeen: LocalDateTime?,
    val avatarUrl: String?
)
