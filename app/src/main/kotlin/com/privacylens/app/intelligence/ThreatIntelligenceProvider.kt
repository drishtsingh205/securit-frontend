package com.privacylens.app.intelligence

import com.privacylens.app.dao.PrivacyLensDao
import com.privacylens.app.entities.NetworkFlow
import com.privacylens.app.entities.PrivacyAlert
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThreatIntelligenceProvider @Inject constructor(
    private val dao: PrivacyLensDao
) {

    // These would be loaded from local files/SQLite in a real app
    private val blocklistedDomains = mutableSetOf<String>()
    private val blocklistedIps = mutableSetOf<String>()

    suspend fun checkThreat(flow: NetworkFlow) {
        if (blocklistedIps.contains(flow.destinationIp) || (flow.dnsDomain != null && blocklistedDomains.contains(flow.dnsDomain))) {
            dao.insertAlert(PrivacyAlert(
                packageName = "com.app.uid.${flow.appUid}",
                appLabel = "App UID ${flow.appUid}",
                severity = "CRITICAL",
                description = "Connection to known tracker/malware endpoint: ${flow.dnsDomain ?: flow.destinationIp}",
                destinationServer = flow.dnsDomain ?: flow.destinationIp,
                protocol = flow.protocol
            ))
        }

        // Simulating GeoIP check
        if (isSuspiciousRegion(flow.destinationIp)) {
            dao.insertAlert(PrivacyAlert(
                packageName = "com.app.uid.${flow.appUid}",
                appLabel = "App UID ${flow.appUid}",
                severity = "HIGH",
                description = "Data sent to suspicious server location: Russia/China (Simulated)",
                destinationServer = flow.destinationIp,
                protocol = flow.protocol
            ))
        }
    }

    private fun isSuspiciousRegion(ip: String): Boolean {
        // Logic to check against MaxMind GeoLite database
        // Placeholder for final project simulation
        return ip.startsWith("95.") || ip.startsWith("103.") 
    }

    fun updateBlocklists(domains: List<String>, ips: List<String>) {
        blocklistedDomains.addAll(domains)
        blocklistedIps.addAll(ips)
    }
}
