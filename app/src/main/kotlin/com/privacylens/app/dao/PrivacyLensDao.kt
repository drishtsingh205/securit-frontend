package com.privacylens.app.dao

import androidx.room.*
import com.privacylens.app.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PrivacyLensDao {

    // App Metadata
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppMetadata(app: AppMetadata)

    @Query("SELECT * FROM app_metadata WHERE packageName = :packageName")
    suspend fun getAppMetadata(packageName: String): AppMetadata?

    @Query("SELECT * FROM app_metadata ORDER BY privacyRiskScore DESC")
    fun getAllApps(): Flow<List<AppMetadata>>

    // Network Flows
    @Insert
    suspend fun insertFlow(flow: NetworkFlow)

    @Query("SELECT * FROM network_flows WHERE appUid = :uid ORDER BY endTimestamp DESC")
    fun getFlowsForApp(uid: Int): Flow<List<NetworkFlow>>

    @Query("SELECT * FROM network_flows ORDER BY endTimestamp DESC LIMIT 100")
    fun getRecentFlows(): Flow<List<NetworkFlow>>

    // Privacy Alerts
    @Insert
    suspend fun insertAlert(alert: PrivacyAlert)

    @Query("SELECT * FROM privacy_alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<PrivacyAlert>>

    @Query("SELECT COUNT(*) FROM privacy_alerts WHERE severity IN ('HIGH', 'CRITICAL')")
    fun getCriticalAlertCount(): Flow<Int>

    // DNS Records
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDnsRecord(dnsRecord: DnsRecord)

    @Query("SELECT domain FROM dns_records WHERE ipAddress = :ip")
    suspend fun getDomainByIp(ip: String): String?
}
