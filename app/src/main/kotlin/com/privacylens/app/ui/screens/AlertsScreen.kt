package com.privacylens.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.privacylens.app.entities.PrivacyAlert
import com.privacylens.app.ui.viewmodel.DashboardViewModel

@Composable
fun AlertsScreen(viewModel: DashboardViewModel) {
    val alerts = viewModel.allAlerts.collectAsState(initial = emptyList()).value

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Privacy Alerts") })
        }
    ) { padding ->
        if (alerts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No privacy threats detected yet.")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
                items(alerts) { alert ->
                    AlertItem(alert)
                }
            }
        }
    }
}

@Composable
fun AlertItem(alert: PrivacyAlert) {
    val color = when (alert.severity) {
        "CRITICAL" -> Color.Red
        "HIGH" -> Color(0xFFFF8C00)
        "MEDIUM" -> Color.Yellow
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.05f)),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(color))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(alert.appLabel, style = MaterialTheme.typography.titleMedium)
                Text(alert.severity, color = color, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(alert.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Target: ${alert.destinationServer}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}
