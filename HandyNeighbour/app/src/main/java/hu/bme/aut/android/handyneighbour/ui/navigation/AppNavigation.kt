package hu.bme.aut.android.handyneighbour.ui.navigation


import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import hu.bme.aut.android.handyneighbour.MainActivity
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.domain.util.CurrentChatManager
import hu.bme.aut.android.handyneighbour.ui.screen.auth.AuthScreen
import hu.bme.aut.android.handyneighbour.ui.screen.chat.ChatScreen
import hu.bme.aut.android.handyneighbour.ui.screen.chatlist.ChatListScreen
import hu.bme.aut.android.handyneighbour.ui.screen.company.CompanyScreen
import hu.bme.aut.android.handyneighbour.ui.screen.map_view.MapViewScreen
import hu.bme.aut.android.handyneighbour.ui.screen.profile.ProfileScreen
import hu.bme.aut.android.handyneighbour.ui.screen.servicepost_create.CreatePostScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    pendingChat: Pair<String, String>? = null,
    sessionManager: SessionManager,
) {
    val user by sessionManager.user.collectAsStateWithLifecycle()
    val isLoggedIn = user != null

    val startDestination = if (isLoggedIn) {
        Screen.MapScreenDestination
    } else {
        Screen.LoginScreenDestination
    }

    val backStack = rememberNavBackStack(startDestination)

    LaunchedEffect(pendingChat) {
        if (pendingChat != null && isLoggedIn) {
            backStack.add(
                Screen.ChatScreenDestination(
                    conversationId = pendingChat.first,
                )
            )
        }
    }

    val context = LocalContext.current

    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {

            // Auth
            entry<Screen.LoginScreenDestination> {
                AuthScreen(
                    onSuccess = {
                        backStack.clear()
                        backStack.add(Screen.MapScreenDestination)
                    }
                )
            }

            // Map
            entry<Screen.MapScreenDestination> {
                MapViewScreen(
                    onNavigateToCreatePost = {
                        backStack.add(Screen.CreatePostScreenDestination)
                    },
                    onNavigateToProfile = {
                        backStack.add(Screen.ProfileScreenDestination)
                    },
                    onNavigateToInbox = {
                        backStack.add(Screen.ChatListScreenDestination)
                    },
                    onNavigateToCompany = {
                        backStack.add(Screen.CompanyScreenDestination)
                    }
                )
            }

            // Create Post
            entry<Screen.CreatePostScreenDestination> {
                CreatePostScreen(
                    onNavigateBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }

            // Profile Screen
            entry<Screen.ProfileScreenDestination> {
                ProfileScreen(
                    onNavigateBack = {
                        backStack.removeLastOrNull()
                    },
                    onLogout = {
                        sessionManager.logout()

                        val intent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        context.startActivity(intent)
                    },
                    onNavigateToMap = {
                        backStack.add(Screen.MapScreenDestination)
                    },
                    onNavigateToInbox = {
                        backStack.add(Screen.ChatListScreenDestination)
                    },
                    onNavigateToCompany = {
                        backStack.add(Screen.CompanyScreenDestination)
                    }
                )
            }

            entry<Screen.CompanyScreenDestination> {
                CompanyScreen(
                    onNavigateBack = {
                        backStack.removeLastOrNull()
                    },
                    onNavigateToCreatePost = {
                        backStack.add(Screen.CreatePostScreenDestination)
                    },
                    onNavigateToMap = {
                        backStack.add(Screen.MapScreenDestination)
                    },
                    onNavigateToChatList = {
                        backStack.add(Screen.ChatListScreenDestination)
                    },
                    onNavigateToProfile = {
                        backStack.add(Screen.ProfileScreenDestination)
                    }
                )

            }

            // Chat Screen
            entry<Screen.ChatScreenDestination> { destination ->
                DisposableEffect(destination.conversationId) {
                    // The screen opens
                    CurrentChatManager.activeChatId = destination.conversationId

                    onDispose {
                        CurrentChatManager.activeChatId = null
                    }
                }
                ChatScreen(
                    conversationId = destination.conversationId,
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }

            entry<Screen.ChatListScreenDestination> {
                ChatListScreen(
                    onNavigateBack = {
                        backStack.removeLastOrNull()
                    },
                    onNavigateToMap = {
                        backStack.add(Screen.MapScreenDestination)
                    },
                    onNavigateToProfile = {
                        backStack.add(Screen.ProfileScreenDestination)
                    },
                    onNavigateToChat = { conversationId ->
                        backStack.add(
                            Screen.ChatScreenDestination(conversationId)
                        )
                    },
                    onNavigateToCompany = {
                        backStack.add(Screen.CompanyScreenDestination)
                    }
                )
            }
        }
    )
}