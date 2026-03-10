package com.privacylens.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.privacylens.app.entities.AppMetadata

@Composable
fun AppListItem(app: AppMetadata, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(app.appLabel, style = MaterialTheme.typography.bodyLarge)
                Text(app.packageName, style = MaterialTheme.typography.bodySmall)
            }
            Text("Score: ${app.privacyRiskScore}", color = if (app.privacyRiskScore > 50) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        }
    }
}
