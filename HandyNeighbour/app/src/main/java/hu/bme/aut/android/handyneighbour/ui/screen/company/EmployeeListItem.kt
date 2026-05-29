package hu.bme.aut.android.handyneighbour.ui.screen.company

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.handyneighbour.domain.model.company.EmployeeDto
import hu.bme.aut.android.handyneighbour.ui.common.ChatAvatar
import hu.bme.aut.android.handyneighbour.ui.util.ImageUrlHelper

@Composable
fun EmployeeListItem(employee: EmployeeDto, isOwner: Boolean) {

    val imageUrlHelper = remember { ImageUrlHelper() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChatAvatar(
            urls = listOfNotNull(
                imageUrlHelper.getUserAvatarUrl(employee.id, true, employee.avatarUrl)
            ),
            initials = employee.name.take(1),
            size = 48.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(employee.name, fontWeight = FontWeight.Bold)
            Text(
                employee.phoneNumber ?: "No phone",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
        if (isOwner) {
            Surface(
                color = Color(0xFFF1F5F9),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "Owner",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}