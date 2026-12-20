package com.whery.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.whery.app.ui.theme.*

@Composable
fun WheryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(selected = selected, onClick = onClick, color = androidx.compose.ui.graphics.Color.Transparent,
        shape = RoundedCornerShape(24.dp)) {
        Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
            Surface(shape = RoundedCornerShape(24.dp),
                color = if (selected) WheryBlue else WherySoft,
                contentColor = if (selected) androidx.compose.ui.graphics.Color.White else WherySecondary) {
                Text(label, Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun WheryStatus(label: String, found: Boolean = false) {
    Surface(color = if (found) WheryGreenSoft else WheryBlueSoft,
        contentColor = if (found) WheryGreen else WheryBlue, shape = RoundedCornerShape(7.dp)) {
        Text(label, Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun WheryEmpty(title: String, description: String, modifier: Modifier = Modifier,
               icon: ImageVector = Icons.Outlined.Search, action: String? = null, onAction: () -> Unit = {}) {
    Column(modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(64.dp).background(WheryBlueSoft, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = WheryBlue, modifier = Modifier.size(28.dp))
        }
        Text(title, style = MaterialTheme.typography.titleMedium, color = WheryInk, textAlign = TextAlign.Center)
        Text(description, style = MaterialTheme.typography.bodySmall, color = WheryMuted, textAlign = TextAlign.Center)
        if (action != null) TextButton(onClick = onAction) { Text(action) }
    }
}
