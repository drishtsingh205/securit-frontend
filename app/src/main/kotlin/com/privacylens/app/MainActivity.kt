package com.privacylens.app

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import com.privacylens.app.repository.PrivacyLensRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

@AndroidEntryPoint
class MainActivity : FlutterActivity() {

    private val CHANNEL = "com.privacylens.app/vpn"
    
    @Inject
    lateinit var repository: PrivacyLensRepository

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL).setMethodCallHandler { call, result ->
            when (call.method) {
                "startVpn" -> {
                    val intent = VpnService.prepare(this)
                    if (intent != null) {
                        startActivityForResult(intent, 0)
                    } else {
                        startVpnService()
                    }
                    result.success(true)
                }
                "stopVpn" -> {
                    stopVpnService()
                    result.success(true)
                }
                "getStats" -> {
                    lifecycleScope.launch {
                        val apps = repository.getAllApps().first()
                        val flows = repository.getRecentFlows().first()
                        val bytesSent = flows.sumOf { it.bytesSent }
                        val bytesReceived = flows.sumOf { it.bytesReceived }
                        result.success(mapOf(
                            "activeApps" to apps.size,
                            "totalBytes" to (bytesSent + bytesReceived),
                            "bytesSent" to bytesSent,
                            "bytesReceived" to bytesReceived
                        ))
                    }
                }
                "getAlerts" -> {
                    lifecycleScope.launch {
                        val alerts = repository.getAllAlerts().first()
                        val resultList = alerts.map { alert ->
                            mapOf(
                                "id" to alert.id,
                                "packageName" to alert.packageName,
                                "appLabel" to alert.appLabel,
                                "severity" to alert.severity,
                                "timestamp" to alert.timestamp,
                                "description" to alert.description,
                                "destinationServer" to alert.destinationServer,
                                "protocol" to alert.protocol
                            )
                        }
                        result.success(resultList)
                    }
                }
                "getApps" -> {
                    lifecycleScope.launch {
                        val apps = repository.getAllApps().first()
                        val resultList = apps.map { app ->
                            mapOf(
                                "packageName" to app.packageName,
                                "appLabel" to app.appLabel,
                                "appIconPath" to app.appIconPath,
                                "uid" to app.uid,
                                "privacyRiskScore" to app.privacyRiskScore,
                                "lastAnalysisTimestamp" to app.lastAnalysisTimestamp
                            )
                        }
                        result.success(resultList)
                    }
                }
                "getAppDetail" -> {
                    val pkgName = call.argument<String>("packageName")
                    if (pkgName != null) {
                        lifecycleScope.launch {
                            val apps = repository.getAllApps().first()
                            val app = apps.find { it.packageName == pkgName }
                            if (app != null) {
                                val flows = repository.getFlowsForApp(app.uid).first()
                                val resultList = flows.map { flow ->
                                    mapOf(
                                        "id" to flow.id,
                                        "appUid" to flow.appUid,
                                        "destinationIp" to flow.destinationIp,
                                        "destinationPort" to flow.destinationPort,
                                        "protocol" to flow.protocol,
                                        "bytesSent" to flow.bytesSent,
                                        "bytesReceived" to flow.bytesReceived,
                                        "packetCount" to flow.packetCount,
                                        "connectionDuration" to flow.connectionDuration,
                                        "dnsDomain" to flow.dnsDomain,
                                        "startTimestamp" to flow.startTimestamp,
                                        "endTimestamp" to flow.endTimestamp,
                                        "serverCountry" to flow.serverCountry,
                                        "isBackground" to flow.isBackground
                                    )
                                }
                                result.success(resultList)
                            } else {
                                result.error("NOT_FOUND", "App not found", null)
                            }
                        }
                    } else {
                        result.error("INVALID_ARGUMENT", "Package name missing", null)
                    }
                }
                else -> result.notImplemented()
            }
        }
    }

    private fun startVpnService() {
        val vpnIntent = Intent(this, com.privacylens.app.vpn.PrivacyLensVpnService::class.java)
        startService(vpnIntent)
    }

    private fun stopVpnService() {
        val vpnIntent = Intent(this, com.privacylens.app.vpn.PrivacyLensVpnService::class.java)
        stopService(vpnIntent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == RESULT_OK) {
            startVpnService()
        }
    }
}
