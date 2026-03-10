package com.privacylens.app.detection

import com.privacylens.app.dao.PrivacyLensDao
import com.privacylens.app.entities.*
import com.privacylens.app.flow.FlowAggregator
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.sqrt

@Singleton
class BehavioralAnalysisEngine @Inject constructor(
    private val dao: PrivacyLensDao
) {

    suspend fun analyzeFlow(flow: NetworkFlow) {
        detectDnsIntelligenceRisk(flow)
        detectAnomaly(flow)
    }

    private suspend fun detectDnsIntelligenceRisk(flow: NetworkFlow) {
        if (flow.dnsDomain == null && flow.protocol == "TCP") {
            // Check if this IP was ever resolved by a DNS query
            val domain = dao.getDomainByIp(flow.destinationIp)
            if (domain == null) {
                // Possible hardcoded tracker endpoint
                dao.insertAlert(PrivacyAlert(
                    packageName = "com.app.uid.${flow.appUid}", // Simplified mapping
                    appLabel = "App UID ${flow.appUid}",
                    severity = "HIGH",
                    description = "Connection to IP ${flow.destinationIp} without DNS lookup. Possible hardcoded tracker.",
                    destinationServer = flow.destinationIp,
                    protocol = flow.protocol
                ))
            }
        }
    }

    private suspend fun detectAnomaly(flow: NetworkFlow) {
        // Z-SCORE Anomaly Detection for Data Usage
        val pastFlows = dao.getFlowsForApp(flow.appUid).first().take(100)
        if (pastFlows.size < 10) return // Need baseline

        val mean = pastFlows.map { it.bytesSent }.average()
        val stdDev = calculateStdDev(pastFlows.map { it.bytesSent.toDouble() }, mean)

        if (stdDev > 0) {
            val zScore = (flow.bytesSent - mean) / stdDev
            if (abs(zScore) > 3.0) { // Standard Z-score threshold for outliers
                dao.insertAlert(PrivacyAlert(
                    packageName = "com.app.uid.${flow.appUid}",
                    appLabel = "App UID ${flow.appUid}",
                    severity = "MEDIUM",
                    description = "Anomalous data usage detected: Sending ${flow.bytesSent} bytes. Normal average: ${mean.toInt()}.",
                    destinationServer = flow.destinationIp,
                    protocol = flow.protocol
                ))
            }
        }
    }

    private fun calculateStdDev(values: List<Double>, mean: Double): Double {
        val variance = values.map { (it - mean) * (it - mean) }.average()
        return sqrt(variance)
    }
}
