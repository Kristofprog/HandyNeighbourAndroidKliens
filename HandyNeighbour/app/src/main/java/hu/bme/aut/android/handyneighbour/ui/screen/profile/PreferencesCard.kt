package hu.bme.aut.android.handyneighbour.ui.screen.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PreferencesCard(state: ProfileState, onEvent: (ProfileEvent) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Service Preferences", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(24.dp))

            // Notifications Switch
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Smart Notifications", fontWeight = FontWeight.Bold)
                    Text(
                        "Notify me on nearby matches",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                Switch(
                    checked = if (state.isEditing) state.editNotifyOnMatch else state.user?.notifyOnMatch ?: true,
                    onCheckedChange = { onEvent(ProfileEvent.NotifyToggle(it)) },
                    enabled = state.isEditing
                )
            }

            HorizontalDivider(Modifier.padding(vertical = 16.dp))

            // Radius Slider
            val radius = if (state.isEditing) state.editMaxMatchDistance else state.user?.maxMatchDistanceKm?.toFloat() ?: 5f
            Text("Max radius: ${"%.1f".format(radius)} km", fontWeight = FontWeight.SemiBold)
            Slider(
                value = radius,
                onValueChange = { onEvent(ProfileEvent.RadiusChanged(it)) },
                enabled = state.isEditing,
                valueRange = 0.1f..(state.preferenceOptions?.maxRadius?.toFloat() ?: 50f)
            )

            Spacer(Modifier.height(16.dp))

            // Category Chips
            Text("Interested Categories", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val activeList = if (state.isEditing) state.editInterestedCategories else state.user?.interestedCategories ?: emptyList()
                activeList.forEach { category ->
                    SuggestionChip(
                        onClick = { if (state.isEditing) onEvent(ProfileEvent.CategoriesChanged(activeList - category)) },
                        label = { Text(category) }
                    )
                }
            }
        }
    }
}
