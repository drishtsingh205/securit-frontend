package com.privacylens.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_metadata")
data class AppMetadata(
    @PrimaryKey val packageName: String,
    val appLabel: String,
    val appIconPath: String?,
    val uid: Int,
    val privacyRiskScore: Int = 0,
    val lastAnalysisTimestamp: Long = System.currentTimeMillis()
)
