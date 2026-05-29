package hu.bme.aut.android.handyneighbour.ui.screen.company

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.bme.aut.android.handyneighbour.ui.common.HandyAppBar
import hu.bme.aut.android.handyneighbour.ui.common.ProfilePicturePicker
import hu.bme.aut.android.handyneighbour.ui.screen.profile.PostCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCreatePost: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToChatList: () -> Unit,
    onNavigateToProfile: () -> Unit,
    viewModel: CompanyViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showLogoPicker by remember { mutableStateOf(false) }

    ProfilePicturePicker(
        show = showLogoPicker,
        onClose = { showLogoPicker = false },
        onImageCropped = { uri ->
            viewModel.onEvent(CompanyEvent.LogoSelected(uri))
            showLogoPicker = false
        }
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            HandyAppBar(
                title = "My Company",
                onNavigateBack = onNavigateBack
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToMap,
                    icon = { Icon(Icons.Default.Map, null) },
                    label = { Text("Map") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToChatList,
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
                    selected = true,
                    onClick = { /* Already here */ },
                    icon = { Icon(Icons.Default.Business, null) },
                    label = { Text("Company") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                state.company == null -> {
                    NoCompanyView(onOpenCreate = { viewModel.onEvent(CompanyEvent.ToggleCreateModal) })
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF8FAFC)),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item { Spacer(Modifier.height(8.dp)) }

                        // Info Card
                        item {
                            CompanyInfoHeader(
                                company = state.company!!,
                                isOwner = state.isOwner,
                                onEditLogo = { showLogoPicker = true }
                            )
                        }

                        // Employees Section
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Employees", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                                if (state.isOwner) {
                                    Button(
                                        onClick = { viewModel.onEvent(CompanyEvent.ToggleAddUserModal) },
                                        contentPadding = PaddingValues(horizontal = 12.dp)
                                    ) {
                                        Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                                        Text("Add Member")
                                    }
                                }
                            }
                        }

                        items(state.employees) { employee ->
                            EmployeeListItem(employee, employee.id == state.company?.ownerId)
                        }

                        // Posts Section
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Company Posts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                                if (state.isOwner) {
                                    OutlinedButton(onClick = onNavigateToCreatePost) {
                                        Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                                        Text("New Post")
                                    }
                                }
                            }
                        }

                        if (state.posts.isEmpty()) {
                            item { EmptyPostsPlaceholder() }
                        } else {
                            items(state.posts) { post ->
                                PostCard(post)
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isCreateModalOpen) {
        CreateCompanyDialog(state, viewModel::onEvent, onPickLogo = { showLogoPicker = true })
    }

    if (state.isAddUserModalOpen) {
        AddEmployeeDialog(state, viewModel::onEvent)
    }
}