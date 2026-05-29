package hu.bme.aut.android.handyneighbour.domain.model.user

import androidx.compose.ui.semantics.Role
import java.time.LocalDateTime

data class User (
    val id: String,
    val role: Role,
    val email: String,
    val fullName: String,
    val phoneNumber: String,
    val registrationDate: LocalDateTime,
    val avatarUrl: String?
)

data class OutgoingUser(
    val email: String,
    val fullName: String,
    val phoneNumber: String,
    val password: String
)

data class PreferenceOptions (
    val maxRadius: Double,
    val options: List<String>
)

data class UserDetailDto (
    val email: String,
    val fullName: String,
    val phoneNumber: String,
    val avatarUrl: String?,
    val notifyOnMatch: Boolean,
    val maxMatchDistanceKm: Double,
    val interestedCategories: List<String>
)

data class OutgoingUserDetail(
    val fullName: String,
    val phoneNumber: String,
    val notifyOnMatch: Boolean,
    val maxMatchDistanceKm: Double,
    val interestedCategories: List<String>
)