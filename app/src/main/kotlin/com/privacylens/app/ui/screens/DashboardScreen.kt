package com.privacylens.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.privacylens.app.ui.viewmodel.DashboardViewModel
import com.privacylens.app.ui.viewmodel.DashboardUiState
import com.privacylens.app.ui.components.AppListItem

@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val state = viewModel.uiState.collectAsState().value

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("PrivacyLens Dashboard") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (state) {
                is DashboardUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is DashboardUiState.Success -> {
                    val stats = state.stats
                    val apps = viewModel.allApps.collectAsState(initial = emptyList()).value

                    LazyColumn(modifier = Modifier.padding(16.dp)) {
                        item {
                            RiskCard(stats.riskLevel, stats.criticalAlerts)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        item {
                            StatRow("Active Apps", stats.activeApps.toString())
                            StatRow("Data Usage", "${stats.totalDataUsage / 1024} KB")
                            Button(
                                onClick = { /* Trigger Report Export */ },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            ) {
                                Text("Generate Privacy Report (JSON)")
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                        item {
                            Text("Monitored Applications", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        items(apps) { app ->
                            AppListItem(app) {
                                // Navigation logic would go here
                            }
                        }
                    }
                }
                is DashboardUiState.Error -> {
                    Text("Error: ${state.message}", color = Color.Red)
                }
            }
        }
    }
}

@Composable
fun RiskCard(riskLevel: String, alertCount: Int) {
    val color = when (riskLevel) {
        "CRITICAL" -> Color.Red
        "HIGH" -> Color(0xFFFF8C00)
        "MEDIUM" -> Color.Yellow
        else -> Color.Green
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Overall Privacy Risk", style = MaterialTheme.typography.labelLarge)
            Text(riskLevel, style = MaterialTheme.typography.headlineLarge, color = color)
            Text("$alertCount Critical Alerts Detected", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
    }
}
