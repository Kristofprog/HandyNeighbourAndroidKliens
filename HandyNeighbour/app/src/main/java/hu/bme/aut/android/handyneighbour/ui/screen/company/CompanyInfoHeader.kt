package hu.bme.aut.android.handyneighbour.ui.screen.company

import android.R.attr.contentDescription
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import hu.bme.aut.android.handyneighbour.domain.model.company.Company
import hu.bme.aut.android.handyneighbour.ui.util.ImageUrlHelper

@Composable
fun CompanyInfoHeader(company: Company, isOwner: Boolean, onEditLogo: () -> Unit) {
    val imageUrlHelper = remember { ImageUrlHelper() }
    PaperCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                AsyncImage(
                    model = imageUrlHelper.getCompanyLogoUrl(company.id, false, company.logoUrl),
                    contentDescription = null,
                    modifier = Modifier.size(120.dp).clip(CircleShape).border(2.dp, Color(0xFFEEF2F6), CircleShape),
                    contentScale = ContentScale.Crop
                )
                if (isOwner) {
                    IconButton(
                        onClick = onEditLogo,
                        modifier = Modifier.size(32.dp).background(MaterialTheme.colorScheme.primary, CircleShape)
                    ) { Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
                }
            }
            Text(company.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            Text(company.description, textAlign = TextAlign.Center, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

