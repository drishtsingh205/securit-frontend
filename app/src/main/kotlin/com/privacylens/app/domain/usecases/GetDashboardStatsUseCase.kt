package com.privacylens.app.domain.usecases

import com.privacylens.app.repository.PrivacyLensRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

data class DashboardStats(
    val activeApps: Int,
    val totalDataUsage: Long,
    val criticalAlerts: Int,
    val riskLevel: String
)

class GetDashboardStatsUseCase @Inject constructor(
    private val repository: PrivacyLensRepository
) {
    operator fun invoke(): Flow<DashboardStats> {
        return combine(
            repository.getAllApps(),
            repository.getRecentFlows(),
            repository.getCriticalAlertCount()
        ) { apps, flows, alerts ->
            val totalBytes = flows.sumOf { it.bytesSent + it.bytesReceived }
            val risk = when {
                alerts > 10 -> "CRITICAL"
                alerts > 5 -> "HIGH"
                alerts > 0 -> "MEDIUM"
                else -> "LOW"
            }
            DashboardStats(
                activeApps = apps.size,
                totalDataUsage = totalBytes,
                criticalAlerts = alerts,
                riskLevel = risk
            )
        }
    }
}
