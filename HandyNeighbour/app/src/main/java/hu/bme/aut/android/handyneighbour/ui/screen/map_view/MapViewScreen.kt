package hu.bme.aut.android.handyneighbour.ui.screen.map_view

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import hu.bme.aut.android.handyneighbour.ui.common.HandyAppBar
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.rememberCameraPositionState
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.PostType
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import hu.bme.aut.android.handyneighbour.ui.common.SmartLocationWrapper
import kotlinx.coroutines.tasks.await
@SuppressLint("MissingPermission")
@Composable
fun MapViewScreen(
    viewModel: MapViewViewModel = hiltViewModel(),
    onNavigateToCreatePost: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToInbox: () -> Unit,
    onNavigateToCompany: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val budapest = LatLng(47.4979, 19.0402)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(budapest, 13f)
    }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    LaunchedEffect(cameraPositionState.isMoving) {
        if (!cameraPositionState.isMoving) {
            val projection = cameraPositionState.projection
            val center = cameraPositionState.position.target

            if (projection != null) {
                // Calculating radius by getting distance from center to corner
                val visibleRegion = projection.visibleRegion
                val farLeft = visibleRegion.farLeft
                val results = FloatArray(1)
                android.location.Location.distanceBetween(
                    center.latitude, center.longitude,
                    farLeft.latitude, farLeft.longitude,
                    results
                )
                val radiusKm = results[0] / 1000.0

                viewModel.onMapIdle(center.latitude, center.longitude, radiusKm)
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            HandyAppBar(
                title = "Handy Neighbour",
                actions = {
                    IconButton(onClick = {viewModel.onEvent(MapViewEvent.ToggleFilter)}) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter"
                        )
                    }
                }
            )
        },

        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToCreatePost,
                icon = { Icon(Icons.Default.Add, "Add") },
                text = { Text(text = "New Post") },
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        },

        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = { /* Already on Map */ },
                    icon = { Icon(Icons.Default.Map, null) },
                    label = { Text("Map") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToInbox,
                    icon = { Icon(Icons.Default.Email, null) },
                    label = { Text("Inbox") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToProfile,
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToCompany,
                    icon = { Icon(Icons.Default.Business, null) },
                    label = { Text("Company") }
                )
            }
        }
    ) { innerPadding ->
        SmartLocationWrapper { isLocationEnabled ->
            LaunchedEffect(isLocationEnabled) {
                if (isLocationEnabled) {
                    try {
                        val location = fusedLocationClient.lastLocation.await()
                        if (location != null) {
                            val userLatLng = LatLng(location.latitude, location.longitude)
                            cameraPositionState.animate(
                                CameraUpdateFactory.newLatLngZoom(userLatLng, 15f)
                            )
                        }
                    } catch (e: Exception) {
                    }
                }
            }
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {

                when (val currentState = state) {
                    is MapViewState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    is MapViewState.Error -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = "Error",
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Something went wrong.",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentState.error.message ?: "Unknown error",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = { viewModel.onEvent(MapViewEvent.Refresh) }
                            ) {
                                Text("Retry")
                            }
                        }
                    }

                    is MapViewState.Success -> {
                        val uiSettings = remember(isLocationEnabled) {
                            MapUiSettings(
                                zoomControlsEnabled = false,
                                mapToolbarEnabled = false,
                                myLocationButtonEnabled = isLocationEnabled,
                                compassEnabled = true
                            )
                        }

                        GoogleMap(
                            modifier = Modifier.fillMaxSize(),
                            cameraPositionState = cameraPositionState,
                            uiSettings = uiSettings,
                            properties = MapProperties(isMyLocationEnabled = isLocationEnabled),
                            onMapClick = { viewModel.onEvent(MapViewEvent.DismissPost) }
                        ) {
                            currentState.posts.forEach { post: ServicePost ->

                                val position = LatLng(post.latitude, post.longitude)

                                Marker(
                                    state = MarkerState(position = position),
                                    title = post.ownerName,
                                    snippet = "${post.category}: ${post.title}",

                                    icon = BitmapDescriptorFactory.defaultMarker(
                                        if (post.type == PostType.OFFER)
                                            BitmapDescriptorFactory.HUE_AZURE // Blue for Providers
                                        else
                                            BitmapDescriptorFactory.HUE_RED   // Red for Requesters
                                    ),
                                    onClick = {
                                        viewModel.onEvent(MapViewEvent.SelectMarker(post))
                                        false
                                    }
                                )
                            }
                        }

                        if (currentState.isFilterOpen) {
                            MapFilterBar(
                                state = currentState,
                                onEvent = viewModel::onEvent,
                                modifier = Modifier.align(Alignment.TopCenter)
                            )
                        }

                        if (currentState.selectedPost != null) {
                            PostInfoWindowCard(
                                post = currentState.selectedPost,
                                onClose = { viewModel.onEvent(MapViewEvent.DismissPost) },
                                onAboutClick = { post ->
                                    viewModel.onEvent(MapViewEvent.ViewDetails(post))
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 16.dp)
                            )
                        }
                        if (currentState.viewingPost != null) {
                            PostDetailsSheet(
                                post = currentState.viewingPost,
                                onDismiss = { viewModel.onEvent(MapViewEvent.DismissViewDetails) },
                                isSending = currentState.isSending,
                                sendSuccess = currentState.sendSuccess,
                                onSendMessage = { message, post ->
                                    viewModel.onEvent(MapViewEvent.SendMessage(message, post))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}