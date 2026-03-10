package com.privacylens.app.packet

data class PacketMetadata(
    val sourceIp: String,
    val destinationIp: String,
    val sourcePort: Int,
    val destinationPort: Int,
    val protocol: Protocol,
    val size: Int,
    val tcpFlags: String? = null,
    val dnsQueryDomain: String? = null
)

enum class Protocol {
    TCP, UDP, ICMP, OTHER
}
