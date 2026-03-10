package com.privacylens.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dns_records")
data class DnsRecord(
    @PrimaryKey val ipAddress: String,
    val domain: String,
    val timestamp: Long = System.currentTimeMillis()
)
