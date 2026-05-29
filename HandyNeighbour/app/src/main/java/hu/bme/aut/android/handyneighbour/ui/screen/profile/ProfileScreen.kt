package hu.bme.aut.android.handyneighbour.ui.screen.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.bme.aut.android.handyneighbour.ui.common.HandyAppBar
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import hu.bme.aut.android.handyneighbour.ui.common.ProfilePicturePicker
import hu.bme.aut.android.handyneighbour.ui.util.ImageUrlHelper


@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToInbox: () -> Unit,
    onNavigateToCompany: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showPicker by remember { mutableStateOf(false) }

    // Photo Picker for Avatar
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let { viewModel.onEvent(ProfileEvent.UploadAvatar(it)) } }
    )

    LaunchedEffect(key1 = true) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is ProfileViewEvent.SignedOut -> onLogout()
                is ProfileViewEvent.Error -> snackbarHostState.showSnackbar(
                    event.message.asString(
                        context
                    )
                )

                else -> {}
            }
        }
    }

    ProfilePicturePicker(
        show = showPicker,
        onClose = { showPicker = false },
        onImageCropped = { uri ->
            viewModel.onEvent(ProfileEvent.UploadAvatar(uri))
            showPicker = false
        }
    )

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            HandyAppBar(
                title = "Profile & Settings",
                onNavigateBack = onNavigateBack,
                actions = {
                    // Header Action Buttons
                    if (!state.isEditing) {
                        IconButton(onClick = { viewModel.onEvent(ProfileEvent.ToggleEdit) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    } else {
                        Row {
                            IconButton(onClick = { viewModel.onEvent(ProfileEvent.ToggleEdit) }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Cancel",
                                    tint = Color.Red
                                )
                            }
                            IconButton(
                                onClick = { viewModel.onEvent(ProfileEvent.Save) },
                                enabled = !state.isSaving
                            ) {
                                if (state.isSaving) CircularProgressIndicator(
                                    modifier = Modifier.size(
                                        20.dp
                                    )
                                )
                                else Icon(
                                    Icons.Default.Save,
                                    contentDescription = "Save",
                                    tint = Color(0xFF4CAF50)
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToMap,
                    icon = { Icon(Icons.Default.Map, null) },
                    label = { Text("Map") })
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToInbox,
                    icon = { Icon(Icons.Default.Email, null) },
                    label = { Text("Inbox") })
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") })
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToCompany,
                    icon = { Icon(Icons.Default.Business, null) },
                    label = { Text("Company") }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8FAFC)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Identity card
            item {
                IdentityCard(
                    state = state,
                    onAvatarClick = { showPicker = true },
                    onEvent = viewModel::onEvent
                )
            }

            // Preferences card
            item {
                PreferencesCard(state, onEvent = viewModel::onEvent)
            }

            // Logout button
            item {
                Button(
                    onClick = { viewModel.onEvent(ProfileEvent.SignOut) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Log Out", fontWeight = FontWeight.Bold)
                }
            }

            // My posts header
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "My Service Posts",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            "${state.myPosts.size}",
                            modifier = Modifier.padding(horizontal = 8.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            // Post list
            items(state.myPosts) { post ->
                PostCard(post)
            }

            if (state.myPosts.isEmpty() && !state.isLoading) {
                item {
                    Text(
                        "You haven't posted any services yet.",
                        color = Color.Gray,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PostCard(post: ServicePost) {
    val imageUrlHelper = remember { ImageUrlHelper() }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = imageUrlHelper.getPostPictureUrl(post.id, true, post.mainImage),
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    post.title,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(post.category, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text(
                    "${post.price.toInt()} HUF",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun IdentityCard(state: ProfileState, onAvatarClick: () -> Unit, onEvent: (ProfileEvent) -> Unit) {
    val imageUrlHelper = remember { ImageUrlHelper() }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar with Edit Overlay
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .clickable { onAvatarClick() }
            ) {
                AsyncImage(
                    model = imageUrlHelper.getUserAvatarUrl(
                        state.userId,
                        false,
                        state.user?.avatarUrl ?: ""
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Edit, null, tint = Color.White)
                }
            }

            Spacer(Modifier.height(16.dp))

            if (state.isEditing) {
                OutlinedTextField(
                    value = state.editFullName,
                    onValueChange = { onEvent(ProfileEvent.NameChanged(it)) },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.editPhoneNumber,
                    onValueChange = { onEvent(ProfileEvent.PhoneChanged(it)) },
                    label = { Text("Phone") },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    state.user?.fullName ?: "",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    state.user?.email ?: "",
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Text(
                    state.user?.phoneNumber ?: "No phone added",
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
