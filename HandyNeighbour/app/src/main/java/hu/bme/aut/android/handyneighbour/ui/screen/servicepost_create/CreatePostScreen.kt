package hu.bme.aut.android.handyneighbour.ui.screen.servicepost_create

import android.Manifest
import android.annotation.SuppressLint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.bme.aut.android.handyneighbour.ui.common.HandyAppBar
import hu.bme.aut.android.handyneighbour.ui.util.UiEvent
import kotlinx.coroutines.launch
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.tasks.await

@SuppressLint("MissingPermission")
@Composable
fun CreatePostScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreatePostViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.any { it }
        if (granted) {
            scope.launch {
                try {
                    val loc = fusedLocationClient.lastLocation.await()
                    if (loc != null) {
                        viewModel.onEvent(
                            CreatePostEvent.LocationSelected(
                                loc.latitude,
                                loc.longitude
                            )
                        )
                    }
                } catch (e: Exception) {
                }
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
        onResult = { uris -> viewModel.onEvent(CreatePostEvent.ImagesSelected(uris)) }
    )

    if (state.isLocationPickerOpen) {
        LocationPicker(
            initialLocation = if (state.selectedLatitude != null)
                LatLng(state.selectedLatitude!!, state.selectedLongitude!!) else null,
            onConfirm = { latLng ->
                viewModel.onEvent(
                    CreatePostEvent.LocationSelected(
                        latLng.latitude,
                        latLng.longitude
                    )
                )
            },
            onDismiss = {
                viewModel.onEvent(CreatePostEvent.ToggleLocationPicker)
            }
        )
        return
    }

    // Handle Events (Success/Error)
    LaunchedEffect(key1 = true) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.Success -> {
                    onNavigateBack()
                }

                is UiEvent.Failure -> {
                    scope.launch {
                        snackbarHostState.showSnackbar(event.message.asString(context))
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            HandyAppBar(
                title = "Create New Post",
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.secondaryContainer),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // shared sytle
            val commonTextFieldColors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Post Type Switch
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.onEvent(CreatePostEvent.IsProviderChanged(!state.isProvider)) },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = state.isProvider,
                            onCheckedChange = { viewModel.onEvent(CreatePostEvent.IsProviderChanged(it)) }
                        )
                        Column {
                            Text(
                                text = if (state.isProvider) "Offering" else "Looking",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = if (state.isProvider) "Blue marker" else "Red marker",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // Post as Company
                if (state.hasCompany) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.onEvent(CreatePostEvent.PostAsCompanyChanged(!state.postAsCompany)) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = state.postAsCompany,
                                onCheckedChange = { viewModel.onEvent(CreatePostEvent.PostAsCompanyChanged(it)) }
                            )
                            Column {
                                Text(
                                    text = "As Company",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = "Business info",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            // Title
            OutlinedTextField(
                modifier = Modifier.width(TextFieldDefaults.MinWidth),
                value = state.title,
                label = {
                    Text(if (state.isProvider) "e.g. I am an experienced electrician" else "e.g. I need an electrician")
                },
                onValueChange = { viewModel.onEvent(CreatePostEvent.TitleChanged(it)) },
                leadingIcon = { Icon(Icons.Default.Title, null) },
                colors = commonTextFieldColors,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Category
            OutlinedTextField(
                modifier = Modifier.width(TextFieldDefaults.MinWidth),
                value = state.category,
                label = { Text("Category (e.g. Electrician)") },
                onValueChange = { viewModel.onEvent(CreatePostEvent.CategoryChanged(it)) },
                leadingIcon = { Icon(Icons.Default.Category, null) },
                colors = commonTextFieldColors,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Price
            OutlinedTextField(
                modifier = Modifier.width(TextFieldDefaults.MinWidth),
                value = state.price,
                label = { Text("Estimated Price (HUF)") },
                onValueChange = { viewModel.onEvent(CreatePostEvent.PriceChanged(it)) },
                leadingIcon = { Icon(Icons.Default.AttachMoney, null) },
                colors = commonTextFieldColors,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(15.dp))

            // Description
            OutlinedTextField(
                modifier = Modifier
                    .width(TextFieldDefaults.MinWidth)
                    .height(120.dp),
                value = state.description,
                onValueChange = { viewModel.onEvent(CreatePostEvent.DescriptionChanged(it)) },
                label = { Text("Description") },
                colors = commonTextFieldColors,
            )

            Spacer(modifier = Modifier.height(24.dp))
            Divider()
            Spacer(modifier = Modifier.height(15.dp))

            Text("Location", style = MaterialTheme.typography.titleMedium)

            // Status Text
            if (state.selectedLatitude != null) {
                Text(
                    "Selected: ${
                        state.selectedLatitude.toString().take(7)
                    }, ${state.selectedLongitude.toString().take(7)}",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text("No location selected", color = Color.DarkGray)
            }

            Spacer(modifier = Modifier.height(15.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Use GPS
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                ) {
                    Icon(Icons.Default.MyLocation, null)
                    Spacer(Modifier.width(8.dp))
                    Text("GPS")
                }

                // Pick On Map
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.onEvent(CreatePostEvent.ToggleLocationPicker) }
                ) {
                    Icon(Icons.Default.Map, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Pick on Map")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Divider()
            Spacer(modifier = Modifier.height(24.dp))


            Text("Photos", style = MaterialTheme.typography.titleMedium)
            Text(
                "The first image (starred) will be the main thumbnail.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Image add
            Surface(
                modifier = Modifier
                    .width(TextFieldDefaults.MinWidth)
                    .height(100.dp)
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.CloudUpload, null, tint = MaterialTheme.colorScheme.primary)
                    Text("Tap to add images", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Image Preview Grid
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(state.images) { index, uri ->
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = 2.dp,
                                color = if (state.mainImageIndex == index) Color(0xFFFFB300) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                    ) {
                        // The Image
                        AsyncImage(
                            model = uri,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        // Actions Overlay
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopEnd)
                                .background(Color.Black.copy(alpha = 0.3f)),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Set Main Button
                            IconButton(
                                modifier = Modifier.size(30.dp),
                                onClick = { viewModel.onEvent(CreatePostEvent.SetMainImage(index)) }
                            ) {
                                Icon(
                                    imageVector = if (state.mainImageIndex == index) Icons.Default.Star else Icons.Default.StarOutline,
                                    contentDescription = null,
                                    tint = if (state.mainImageIndex == index) Color(0xFFFFB300) else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Remove Button
                            IconButton(
                                modifier = Modifier.size(30.dp),
                                onClick = { viewModel.onEvent(CreatePostEvent.ImageRemoved(index)) }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    null,
                                    tint = Color.Red,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (state.mainImageIndex == index) {
                            Surface(
                                color = Color(0xFFFFB300),
                                modifier = Modifier.align(Alignment.BottomStart)
                            ) {
                                Text(
                                    "MAIN",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Submit Button
            Button(
                onClick = { viewModel.onEvent(CreatePostEvent.Submit) },
                enabled = !state.isLoading,
                modifier = Modifier
                    .width(TextFieldDefaults.MinWidth)
                    .height(50.dp),
                shape = RectangleShape
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(text = "Post to Map")
                }
            }
        }
    }
}