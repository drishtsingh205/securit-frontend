package com.privacylens.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.privacylens.app.entities.NetworkFlow

@Composable
fun AppDetailScreen(packageName: String, riskScore: Int, flows: List<NetworkFlow>) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("App Details: $packageName") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Privacy Risk Score: $riskScore / 100", style = MaterialTheme.typography.headlineSmall)
            LinearProgressIndicator(
                progress = { riskScore / 100f },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = if (riskScore > 70) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Network Activity (Last Flows)", style = MaterialTheme.typography.titleMedium)
            
            LazyColumn {
                items(flows) { flow ->
                    FlowItem(flow)
                }
            }
        }
    }
}

@Composable
fun FlowItem(flow: NetworkFlow) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Dest: ${flow.destinationIp}:${flow.destinationPort} (${flow.protocol})")
            Text("Data: ${flow.bytesSent + flow.bytesReceived} bytes")
            if (flow.dnsDomain != null) {
                Text("Domain: ${flow.dnsDomain}", color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
