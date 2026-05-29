package hu.bme.aut.android.handyneighbour.ui.screen.company

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun CreateCompanyDialog(
    state: CompanyState,
    onEvent: (CompanyEvent) -> Unit,
    onPickLogo: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onEvent(CompanyEvent.ToggleCreateModal) },
        title = { Text("Create New Company", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo Preview
                Box(
                    Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1F5F9))
                        .clickable { onPickLogo() }, contentAlignment = Alignment.Center
                ) {
                    if (state.pendingLogoUri != null) {
                        AsyncImage(
                            model = state.pendingLogoUri,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.Business,
                            null,
                            modifier = Modifier.size(50.dp),
                            tint = Color.LightGray
                        )
                    }
                }
                Text("Upload Logo", style = MaterialTheme.typography.labelSmall)

                OutlinedTextField(
                    value = state.createName,
                    onValueChange = { onEvent(CompanyEvent.NameChanged(it)) },
                    label = { Text("Company Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.createDescription,
                    onValueChange = { onEvent(CompanyEvent.DescriptionChanged(it)) },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onEvent(CompanyEvent.CreateCompany) },
                enabled = state.createName.isNotBlank() && state.pendingLogoUri != null && !state.isSaving
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else Text("Create")
            }
        },
        dismissButton = { TextButton(onClick = { onEvent(CompanyEvent.ToggleCreateModal) }) { Text("Cancel") } }
    )
}