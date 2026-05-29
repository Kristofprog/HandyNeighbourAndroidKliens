package hu.bme.aut.android.handyneighbour.ui.common

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage

@Composable
fun ChatAvatar(
    urls: List<String>,
    initials: String,
    size: Dp = 50.dp
) {
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        when {
            // Empty - Showing Initials
            urls.isEmpty() -> {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = CircleShape,
                    color = Color(0xFFEEF2FF)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials.uppercase(),
                            style = TextStyle(
                                color = Color(0xFF6366F1),
                                fontWeight = FontWeight.Bold,
                                fontSize = (size.value * 0.4).sp
                            )
                        )
                    }
                }
            }

            // Single Avatar
            urls.size == 1 -> {
                AsyncImage(
                    model = urls[0],
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            // Avatar Group
            else -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    val avatarSize = size * 0.65f
                    urls.take(3).forEachIndexed { index, url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            modifier = Modifier
                                .size(avatarSize)
                                .offset(
                                    x = (index * (size.value * 0.2)).dp,
                                    y = (index * (size.value * 0.1)).dp
                                )
                                .zIndex(3f - index)
                                .border(2.dp, Color.White, CircleShape)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}
