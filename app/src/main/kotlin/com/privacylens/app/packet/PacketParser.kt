package com.privacylens.app.packet

import java.nio.ByteBuffer

object PacketParser {

    fun parse(buffer: ByteBuffer, size: Int): PacketMetadata? {
        if (size < 20) return null // Minimum IPv4 header size

        val version = (buffer.get(0).toInt() shr 4) and 0x0F
        if (version != 4) return null // Only supporting IPv4 for this MVP

        val ihl = (buffer.get(0).toInt() and 0x0F) * 4
        val totalLength = buffer.getShort(2).toInt() and 0xFFFF
        val protocolNum = buffer.get(9).toInt() and 0xFF
        
        val srcIp = parseIp(buffer, 12)
        val destIp = parseIp(buffer, 16)

        buffer.position(ihl) // Move to Transport Layer header

        return when (protocolNum) {
            6 -> parseTcp(buffer, srcIp, destIp, totalLength)
            17 -> parseUdp(buffer, srcIp, destIp, totalLength)
            else -> PacketMetadata(srcIp, destIp, 0, 0, Protocol.OTHER, totalLength)
        }
    }

    private fun parseTcp(buffer: ByteBuffer, srcIp: String, destIp: String, size: Int): PacketMetadata {
        val srcPort = buffer.getShort().toInt() and 0xFFFF
        val destPort = buffer.getShort().toInt() and 0xFFFF
        // Skip seq, ack, offset, flags for now, but in real app we'd extract them
        return PacketMetadata(srcIp, destIp, srcPort, destPort, Protocol.TCP, size)
    }

    private fun parseUdp(buffer: ByteBuffer, srcIp: String, destIp: String, size: Int): PacketMetadata {
        val srcPort = buffer.getShort().toInt() and 0xFFFF
        val destPort = buffer.getShort().toInt() and 0xFFFF
        
        var dnsDomain: String? = null
        if (destPort == 53 || srcPort == 53) {
            dnsDomain = tryParseDns(buffer)
        }

        return PacketMetadata(srcIp, destIp, srcPort, destPort, Protocol.UDP, size, dnsQueryDomain = dnsDomain)
    }

    private fun tryParseDns(buffer: ByteBuffer): String? {
        // Very simplified DNS parser to extract the first query domain
        // Position is currenty after UDP ports (4 bytes) + Length (2) + Checksum (2) = 8 bytes from UDP start
        try {
            buffer.position(buffer.position() + 8) // Skip UDP header
            val transactionId = buffer.getShort()
            val flags = buffer.getShort()
            val questions = buffer.getShort()
            if (questions > 0) {
                // Skip Questions count, Answer RRs, Authority RRs, Additional RRs
                buffer.getShort() // Answers
                buffer.getShort() // Authority
                buffer.getShort() // Additional
                
                return readDnsName(buffer)
            }
        } catch (e: Exception) {
            // Parsing error or not a standard DNS packet
        }
        return null
    }

    private fun readDnsName(buffer: ByteBuffer): String {
        val sb = StringBuilder()
        var len = buffer.get().toInt() and 0xFF
        while (len > 0) {
            for (i in 0 until len) {
                sb.append(buffer.get().toInt().toChar())
            }
            len = buffer.get().toInt() and 0xFF
            if (len > 0) sb.append(".")
        }
        return sb.toString()
    }

    private fun parseIp(buffer: ByteBuffer, offset: Int): String {
        return "${buffer.get(offset).toInt() and 0xFF}.${buffer.get(offset + 1).toInt() and 0xFF}." +
               "${buffer.get(offset + 2).toInt() and 0xFF}.${buffer.get(offset + 3).toInt() and 0xFF}"
    }
}
