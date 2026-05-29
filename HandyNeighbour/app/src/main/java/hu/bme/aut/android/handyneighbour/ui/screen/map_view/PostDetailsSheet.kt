package hu.bme.aut.android.handyneighbour.ui.screen.map_view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import hu.bme.aut.android.handyneighbour.ui.common.ChatAvatar
import hu.bme.aut.android.handyneighbour.ui.util.ImageUrlHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailsSheet(
    post: ServicePost,
    onDismiss: () -> Unit,
    onSendMessage: (String, ServicePost) -> Unit,
    isSending: Boolean = false,
    sendSuccess: Boolean = false
) {
    val imageUrlHelper = remember { ImageUrlHelper() }
    var messageInput by remember(post.id) { mutableStateOf("") }
    var activeImgIndex by remember { mutableStateOf<Int?>(null) }

    // Prepare image list
    val allImageUrls = remember(post) {
        val list = mutableListOf(imageUrlHelper.getPostPictureUrl(post.id, false, post.mainImage))
        post.gallery.forEach { img ->
            list.add(imageUrlHelper.getPostPictureUrl(post.id, false, img))
        }
        list
    }

    val avatarUrl = imageUrlHelper.getUserAvatarUrl(post.ownerId, true, post.ownerUrl)

    LaunchedEffect(sendSuccess) {
        if (sendSuccess) {
            messageInput = ""
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChatAvatar(
                    urls = listOfNotNull(avatarUrl).filter { it.isNotBlank() },
                    initials = post.ownerName.firstOrNull()?.toString() ?: "?",
                    size = 40.dp
                )
                Spacer(Modifier.width(12.dp))
                Text(post.ownerName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null) }
            }

            // Main Image Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clickable { activeImgIndex = 0 }
            ) {
                AsyncImage(
                    model = allImageUrls[0],
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Price Tag
                Surface(
                    color = Color(0xFF6366F1),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)
                ) {
                    Text(
                        "${post.price.toInt()} Ft",
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Gallery Thumbnails
            if (post.gallery.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(post.gallery) { index, imgName ->
                        AsyncImage(
                            model = imageUrlHelper.getPostPictureUrl(post.id, true, imgName),
                            contentDescription = null,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { activeImgIndex = index + 1 },
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            // Info Section
            Column(modifier = Modifier.padding(16.dp)) {
                Text(post.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                // Category Pill
                Surface(color = Color(0xFFF5F3FF), shape = RoundedCornerShape(20.dp)) {
                    Text(
                        post.category,
                        color = Color(0xFF6366F1),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Text(
                    text = post.description.ifEmpty { "No description provided." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF4B5563),
                    modifier = Modifier.padding(vertical = 16.dp),
                    lineHeight = 24.sp
                )
            }

            // Quick Message Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC))
                    .padding(24.dp)
            ) {
                Text("QUICK MESSAGE", style = MaterialTheme.typography.labelLarge, color = Color(0xFF64748B))
                Spacer(Modifier.height(12.dp))

                if (!sendSuccess) {
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        modifier = Modifier.fillMaxWidth().background(Color.White),
                        placeholder = { Text("Ask about this service...") },
                        minLines = 3
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onSendMessage(messageInput, post) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = messageInput.isNotBlank() && !isSending
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Send Message")
                        }
                    }
                } else {
                    // Success Banner
                    Surface(
                        color = Color(0xFFF0FDF4),
                        border = BorderStroke(1.dp, Color(0xFFDCFCE7)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Message sent to ${post.ownerName}!",
                            color = Color(0xFF15803D),
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    // Lightbox Overlay
    if (activeImgIndex != null && allImageUrls.isNotEmpty()) {
        PostImageLightbox(
            images = allImageUrls.filterNotNull(),
            initialIndex = activeImgIndex!!,
            onDismiss = { activeImgIndex = null }
        )
    }
}
