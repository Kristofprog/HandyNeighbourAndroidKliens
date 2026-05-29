package hu.bme.aut.android.handyneighbour.ui.screen.chat

import android.R.attr.contentDescription
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import hu.bme.aut.android.handyneighbour.domain.model.message.Message
import hu.bme.aut.android.handyneighbour.ui.util.DateFormat
import hu.bme.aut.android.handyneighbour.ui.util.ImageUrlHelper

@Composable
fun MessageBubble(
    message: Message,
    isMe: Boolean,
    isFirstInGroup: Boolean,
    showAvatar: Boolean
) {
    val imageUrlHelper = remember { ImageUrlHelper() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (isFirstInGroup) 8.dp else 1.dp),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        if (!isMe && showAvatar) {
            // Space for avatar
        }

        Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
            Surface(
                color = if (isMe) Color(0xFF6366F1) else Color.White,
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (isMe) 18.dp else if (isFirstInGroup) 4.dp else 18.dp,
                    bottomEnd = if (isMe) (if (isFirstInGroup) 4.dp else 18.dp) else 18.dp
                ),
                shadowElevation = if (isMe) 2.dp else 1.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    // Image content
                    if (!message.imageUrl.isNullOrBlank() && message.content == "[Image]") {
                        AsyncImage(
                            model = imageUrlHelper.getChatPictureUrl(message.conversationId?:"", message.imageUrl),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(bottom = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                    
                    // Text content
                    if (message.content != "[Image]") {
                        Text(
                            text = message.content,
                            color = if (isMe) Color.White else Color(0xFF1E293B),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    // Timestamp
                    Text(
                        text = DateFormat.formatTime(message.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.align(Alignment.End),
                        color = (if (isMe) Color.White else Color.Gray).copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
