package hu.bme.aut.android.handyneighbour.ui.common

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker

enum class PermissionStatus {
    Requesting, // Initial state Asking system immediately
    Rationale,  // User denied once Show explanation
    ShowMap     // Final state Show map (either with or without location)
}

@Composable
fun SmartLocationWrapper(
    content: @Composable (isLocationEnabled: Boolean) -> Unit
) {
    val context = LocalContext.current
    // Checking for either Fine or Coarse location to allow the map to load.
    val initialPermission = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PermissionChecker.PERMISSION_GRANTED

    var status by remember {
        mutableStateOf(if (initialPermission) PermissionStatus.ShowMap else PermissionStatus.Requesting)
    }
    // Tracks the final result passed to the child
    var isLocationGranted by remember { mutableStateOf(initialPermission) }
    // System Permission Launcher
    // Handles the result coming back from the Android OS dialog.
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (granted) {
            isLocationGranted = true
            status = PermissionStatus.ShowMap
        } else {
            if (status == PermissionStatus.Requesting) {
                status = PermissionStatus.Rationale
            } else {
                isLocationGranted = false
                status = PermissionStatus.ShowMap
            }
        }
    }
    // Trigger immediate request for location permissions
    LaunchedEffect(Unit) {
        if (!initialPermission) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }
    // Render based on State Machine
    when (status) {
        PermissionStatus.Requesting -> {
            Box(modifier = Modifier.fillMaxSize())
        }

        PermissionStatus.Rationale -> {
            //User denied once. Explaining why the app needs it before asking again.
            RationaleScreen(
                onGrantClick = {
                    permissionLauncher.launch(
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                    )
                },
                onDenyClick = {
                    //User explicitly refused. Showing map without location mode.
                    isLocationGranted = false
                    status = PermissionStatus.ShowMap
                },
                onOpenSettingsClick = {
                    //Logic to open Android Settings for this specific App
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    context.startActivity(intent)
                }
            )
        }

        PermissionStatus.ShowMap -> {
            content(isLocationGranted)
        }
    }
}

@Composable
fun RationaleScreen(
    onGrantClick: () -> Unit,
    onDenyClick: () -> Unit,
    onOpenSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Location Required",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "We use location to find posts around you. Without it, the map will default to Budapest.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(32.dp))
        //Primary Action
        Button(
            onClick = onGrantClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Allow Access")
        }
        //Secondary Action
        TextButton(onClick = onDenyClick) {
            Text("Continue without Location")
        }

        Spacer(modifier = Modifier.height(32.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        //Settings Option
        Text(
            text = "You can always change this in Settings later.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )

        TextButton(onClick = onOpenSettingsClick) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Open App Settings")
        }
    }
}