package com.privacylens.app.repository

import com.privacylens.app.dao.PrivacyLensDao
import com.privacylens.app.entities.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrivacyLensRepository @Inject constructor(
    private val dao: PrivacyLensDao
) {
    fun getAllApps(): Flow<List<AppMetadata>> = dao.getAllApps()
    fun getRecentFlows(): Flow<List<NetworkFlow>> = dao.getRecentFlows()
    fun getAllAlerts(): Flow<List<PrivacyAlert>> = dao.getAllAlerts()
    fun getCriticalAlertCount(): Flow<Int> = dao.getCriticalAlertCount()
    
    fun getFlowsForApp(uid: Int): Flow<List<NetworkFlow>> = dao.getFlowsForApp(uid)
    
    suspend fun insertAppMetadata(app: AppMetadata) = dao.insertAppMetadata(app)
    suspend fun insertAlert(alert: PrivacyAlert) = dao.insertAlert(alert)
}
