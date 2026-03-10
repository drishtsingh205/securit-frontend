package com.privacylens.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "network_flows")
data class NetworkFlow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val appUid: Int,
    val destinationIp: String,
    val destinationPort: Int,
    val protocol: String, // "TCP", "UDP", etc.
    val bytesSent: Long,
    val bytesReceived: Long,
    val packetCount: Int,
    val connectionDuration: Long,
    val dnsDomain: String?,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val serverCountry: String? = null,
    val isBackground: Boolean = false
)
