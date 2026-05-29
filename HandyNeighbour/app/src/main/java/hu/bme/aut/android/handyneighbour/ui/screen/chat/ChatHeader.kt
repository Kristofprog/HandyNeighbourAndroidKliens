package hu.bme.aut.android.handyneighbour.ui.screen.chat

import java.time.LocalDateTime
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationType
import hu.bme.aut.android.handyneighbour.ui.common.ChatAvatar
import hu.bme.aut.android.handyneighbour.ui.util.DateFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatHeader(
    title: String,
    type: ConversationType,
    avatarUrls: List<String>,
    initials: String,
    isOnline: Boolean,
    lastSeen: LocalDateTime?,
    memberCount: Int,
    onBack: () -> Unit,
    onSettingsClick: () -> Unit
) {
    LaunchedEffect(avatarUrls, initials, isOnline, lastSeen, memberCount, type, title) {
        println("Avatar URLs: $avatarUrls")
        println("Initials: $initials")
        println("Is Online: $isOnline")
        println("Last Seen: $lastSeen")
        println("Member Count: $memberCount")
        println("Type: $type")
        println("Title: $title")
    }
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ChatAvatar(urls = avatarUrls, initials = initials, size = 40.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        if (type == ConversationType.PRIVATE) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnline) Color(0xFF10B981) else Color(0xFFFF2400))
                            )
                        }
                    }
                    Text(
                        text = if (type == ConversationType.PRIVATE) {
                            if (isOnline) "Active now" else "Last seen ${DateFormat.formatLastSeen(lastSeen)}"
                        } else "$memberCount members",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOnline && type == ConversationType.PRIVATE) Color(0xFF10B981) else Color.Gray
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
        actions = {
            if (type == ConversationType.GROUP) {
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            }
        }
    )
}
