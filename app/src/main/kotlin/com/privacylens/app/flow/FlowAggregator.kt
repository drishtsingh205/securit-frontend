package com.privacylens.app.flow

import com.privacylens.app.dao.PrivacyLensDao
import com.privacylens.app.entities.NetworkFlow
import com.privacylens.app.packet.PacketMetadata
import kotlinx.coroutines.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlowAggregator @Inject constructor(
    private val dao: PrivacyLensDao,
    private val appAttributionEngine: AppAttributionEngine
) {
    private val activeFlows = mutableMapOf<String, NetworkFlow>()
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    init {
        startFlushJob()
    }

    fun processPacket(packet: PacketMetadata) {
        val key = "${packet.destinationIp}:${packet.destinationPort}:${packet.protocol}"
        
        synchronized(activeFlows) {
            val existing = activeFlows[key]
            if (existing != null) {
                activeFlows[key] = existing.copy(
                    bytesSent = existing.bytesSent + (if (packet.sourcePort != 0) packet.size else 0),
                    bytesReceived = existing.bytesReceived + (if (packet.sourcePort == 0) packet.size else 0),
                    packetCount = existing.packetCount + 1,
                    endTimestamp = System.currentTimeMillis()
                )
            } else {
                val appInfo = appAttributionEngine.findAppForConnection(
                    packet.destinationIp, packet.destinationPort, packet.protocol.name
                )
                
                activeFlows[key] = NetworkFlow(
                    appUid = appInfo?.uid ?: -1,
                    destinationIp = packet.destinationIp,
                    destinationPort = packet.destinationPort,
                    protocol = packet.protocol.name,
                    bytesSent = packet.size.toLong(),
                    bytesReceived = 0,
                    packetCount = 1,
                    connectionDuration = 0,
                    dnsDomain = packet.dnsQueryDomain,
                    startTimestamp = System.currentTimeMillis(),
                    endTimestamp = System.currentTimeMillis()
                )
            }
        }
    }

    private fun startFlushJob() {
        scope.launch {
            while (isActive) {
                delay(5000)
                flushFlows()
            }
        }
    }

    private suspend fun flushFlows() {
        val flowsToSave = mutableListOf<NetworkFlow>()
        synchronized(activeFlows) {
            flowsToSave.addAll(activeFlows.values)
            activeFlows.clear()
        }
        
        flowsToSave.forEach { flow ->
            dao.insertFlow(flow)
        }
    }
}
