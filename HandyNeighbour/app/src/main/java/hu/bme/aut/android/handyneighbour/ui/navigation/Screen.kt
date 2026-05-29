package hu.bme.aut.android.handyneighbour.ui.navigation

import androidx.navigation3.runtime.NavKey
import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationType
import kotlinx.serialization.Serializable

sealed interface Screen : NavKey {
    @Serializable
    data object LoginScreenDestination : Screen

    @Serializable
    data object MapScreenDestination : Screen

    @Serializable
    object CreatePostScreenDestination : Screen

    @Serializable
    object ProfileScreenDestination : Screen

    @Serializable
    object CompanyScreenDestination : Screen

    @Serializable
    data class ChatScreenDestination(
        val conversationId: String,
    ) : Screen

    @Serializable
    object ChatListScreenDestination : Screen
}