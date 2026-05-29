package hu.bme.aut.android.handyneighbour.ui.screen.chat

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.bme.aut.android.handyneighbour.domain.model.conversation.ConversationType
import hu.bme.aut.android.handyneighbour.ui.common.GroupSettingsDialog
import hu.bme.aut.android.handyneighbour.ui.common.ProfilePicturePicker
import hu.bme.aut.android.handyneighbour.ui.common.TypingDots
import hu.bme.aut.android.handyneighbour.ui.util.DateFormat
import hu.bme.aut.android.handyneighbour.ui.util.DateFormat.formatDividerDate
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.TextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    conversationId: String,
    onNavigateBack: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Photo Picker Launcher
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { viewModel.onEvent(ChatEvent.SendImage(it)) } }

    // Logic for Scroll to Bottom Button
    val showScrollButton by remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem != null && lastVisibleItem.index < state.messages.size - 1
        }
    }

    val reachedTop by remember {
        derivedStateOf {
            // Trigger when the user is at the first item and that item is visible
            val layoutInfo = listState.layoutInfo
            val visibleItemsInfo = layoutInfo.visibleItemsInfo
            if (visibleItemsInfo.isNotEmpty()) {
                visibleItemsInfo.first().index == 0 && visibleItemsInfo.first().offset >= 0
            } else {
                false
            }
        }
    }

    LaunchedEffect(reachedTop) {
        if (reachedTop && !state.isLoading && !state.loadingMore && state.hasMore && state.messages.isNotEmpty()) {
            viewModel.onEvent(ChatEvent.LoadMore)
        }
    }

    LaunchedEffect(conversationId) {
        viewModel.initialize(conversationId)
    }

    LaunchedEffect(state) {
        println("Avatars: ${state.avatarUrls}")
        println("Initials: ${state.fallbackInitials}")
        println("Is Online: ${state.isOnline}")
        println("Last Seen: ${state.lastSeen}")
        println("Participants: ${state.participants}")
    }


    // Auto-scroll logic
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    var showGroupImagePicker by remember { mutableStateOf(false) }

    GroupSettingsDialog(
        show = state.isGroupSettingsOpen,
        onClose = { viewModel.onEvent(ChatEvent.ToggleGroupSettings) },
        title = state.chatTitle,
        currentAvatarUrl = state.avatarUrls.firstOrNull(),
        pendingImageUri = state.pendingGroupImageUri,
        isSaving = state.isSaving,
        onSave = { newTitle ->
            viewModel.onEvent(ChatEvent.SaveGroupSettings(newTitle))
        },
        onPickImage = { showGroupImagePicker = true }
    )

    ProfilePicturePicker(
        show = showGroupImagePicker,
        onClose = { showGroupImagePicker = false },
        onImageCropped = { uri ->
            viewModel.onEvent(ChatEvent.GroupImageSelected(uri))
            showGroupImagePicker = false
        }
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ChatHeader(
                title = state.chatTitle,
                type = state.chatType,
                avatarUrls = state.avatarUrls,
                initials = state.fallbackInitials,
                isOnline = state.isOnline,
                lastSeen = state.lastSeen,
                memberCount = state.participants.size,
                onBack = onNavigateBack,
                onSettingsClick = {
                    viewModel.onEvent(ChatEvent.ToggleGroupSettings)
                },
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(top = padding.calculateTopPadding())
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .imePadding()
                .navigationBarsPadding()
        ) {
            Column {
                // Error Banner
                if (state.error != null) {
                    ErrorBanner(message = state.error!!, onDismiss = { viewModel.onEvent(ChatEvent.DismissError) })
                }

                // Message Area
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    if (state.loadingMore) {
                        item { Box(Modifier.fillMaxWidth(), Alignment.Center) { CircularProgressIndicator(modifier = Modifier.size(24.dp)) } }
                    }

                    itemsIndexed(
                        items = state.messages,
                        key = { _, msg -> msg.id }
                    ) { index, msg ->
                        val prevMsg = if (index > 0) state.messages[index - 1] else null
                        val isMe = msg.senderId == state.currentUserId

                        // Grouping Logic
                        val isNewDay = prevMsg == null || !isSameDay(prevMsg.createdAt, msg.createdAt)
                        val isTimeGap = prevMsg != null && Duration.between(prevMsg.createdAt, msg.createdAt).toMinutes() > 20
                        val isSameSender = prevMsg?.senderId == msg.senderId
                        val isFirstInGroup = !isSameSender || isNewDay || isTimeGap

                        if (isNewDay) {
                            DateDivider(msg.createdAt)
                        }

                        MessageBubble(
                            message = msg,
                            isMe = isMe,
                            isFirstInGroup = isFirstInGroup,
                            showAvatar = !isMe && isFirstInGroup
                        )
                    }
                }

                // Typing Indicator
                if (state.typingText != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC))
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        TypingIndicator(state.typingText!!)
                    }
                }

                // Input Area
                ChatInputBar(
                    input = state.input,
                    onInputChanged = { viewModel.onEvent(ChatEvent.MessageChanged(it)) },
                    onSend = { viewModel.onEvent(ChatEvent.SendMessage) },
                    onPickImage = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    isUploading = state.isUploading
                )
            }

            // Scroll to Bottom Button
            if (showScrollButton) {
                Button(
                    onClick = { scope.launch { listState.animateScrollToItem(state.messages.size - 1) } },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 100.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                    shape = CircleShape
                ) {
                    Text("↓ Scroll to bottom", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun ErrorBanner(message: String, onDismiss: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(message, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onDismiss) { Text("Dismiss", color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
fun DateDivider(dateTime: LocalDateTime) {
    Box(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
        Surface(color = Color(0xFFE2E8F0), shape = RoundedCornerShape(12.dp)) {
            Text(
                text = formatDividerDate(dateTime),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B)
            )
        }
    }
}

@Composable
fun TypingIndicator(text: String) {
    Row(
        modifier = Modifier
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TypingDots()

        Spacer(Modifier.width(12.dp))

        Text(
            text = text,
            style = androidx.compose.ui.text.TextStyle(
                fontSize = 13.sp,
                color = Color(0xFF64748B),
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

fun isSameDay(d1: LocalDateTime, d2: LocalDateTime): Boolean {
    return d1.toLocalDate() == d2.toLocalDate()
}
