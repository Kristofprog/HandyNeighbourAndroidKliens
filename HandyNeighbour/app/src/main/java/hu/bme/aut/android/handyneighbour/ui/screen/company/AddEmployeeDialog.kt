package hu.bme.aut.android.handyneighbour.ui.screen.company

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.handyneighbour.ui.common.ChatAvatar
import hu.bme.aut.android.handyneighbour.ui.util.ImageUrlHelper

@Composable
fun AddEmployeeDialog(state: CompanyState, onEvent: (CompanyEvent) -> Unit) {
    val imageUrlHelper = remember { ImageUrlHelper() }
    AlertDialog(
        onDismissRequest = { onEvent(CompanyEvent.ToggleAddUserModal) },
        title = { Text("Add New Employee") },
        text = {
            Column {
                OutlinedTextField(
                    value = state.searchTerm,
                    onValueChange = { onEvent(CompanyEvent.SearchTermChanged(it)) },
                    placeholder = { Text("Search by name...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    val filtered = state.potentialEmployees.filter { 
                        it.name.contains(state.searchTerm, ignoreCase = true) 
                    }
                    items(filtered) { user ->
                        ListItem(
                            headlineContent = { Text(user.name) },
                            leadingContent = { ChatAvatar(listOfNotNull(imageUrlHelper.getUserAvatarUrl(user.id, true, user.avatarUrl)), user.name[0].toString(), 32.dp) },
                            trailingContent = {
                                IconButton(onClick = { onEvent(CompanyEvent.AddEmployee(user.id)) }) {
                                    Icon(Icons.Default.PersonAdd, null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onEvent(CompanyEvent.ToggleAddUserModal) }) { Text("Close") } }
    )
}