package hu.bme.aut.android.handyneighbour

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import dagger.hilt.android.AndroidEntryPoint
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.ui.main.MainViewModel
import hu.bme.aut.android.handyneighbour.ui.navigation.AppNavigation
import hu.bme.aut.android.handyneighbour.ui.theme.HandyNeighbourTheme
import jakarta.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    @Inject lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "ViewModel is: $mainViewModel")
        enableEdgeToEdge()

        val conversationId = intent.getStringExtra("conversationId")
        val pendingChat = if (conversationId != null) Pair(conversationId, "") else null

        setContent {
            HandyNeighbourTheme {
                NotificationPermissionEffect()

                AppNavigation(
                    pendingChat = pendingChat,
                    sessionManager = sessionManager
                )
            }
        }
    }

    @Composable
    private fun NotificationPermissionEffect() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted ->
            }

            LaunchedEffect(Unit) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}