package com.privacylens.app.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.privacylens.app.dao.PrivacyLensDao
import com.privacylens.app.entities.*

@Database(
    entities = [
        AppMetadata::class,
        NetworkFlow::class,
        PrivacyAlert::class,
        DnsRecord::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PrivacyLensDatabase : RoomDatabase() {
    abstract fun privacyLensDao(): PrivacyLensDao
}
