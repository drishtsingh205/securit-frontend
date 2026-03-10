package com.privacylens.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "privacy_alerts")
data class PrivacyAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val appLabel: String,
    val severity: String, // "CRITICAL", "HIGH", "MEDIUM", "LOW"
    val timestamp: Long = System.currentTimeMillis(),
    val description: String,
    val destinationServer: String?,
    val protocol: String?
)
