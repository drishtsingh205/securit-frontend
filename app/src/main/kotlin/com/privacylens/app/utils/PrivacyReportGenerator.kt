package com.privacylens.app.utils

import com.privacylens.app.entities.NetworkFlow
import com.privacylens.app.entities.PrivacyAlert
import org.json.JSONArray
import org.json.JSONObject

object PrivacyReportGenerator {

    fun generateJsonReport(
        appsCount: Int,
        totalBytes: Long,
        alerts: List<PrivacyAlert>,
        flows: List<NetworkFlow>
    ): String {
        val root = JSONObject()
        root.put("report_type", "PrivacyLens Behavioral Analysis")
        root.put("timestamp", System.currentTimeMillis())
        root.put("overall_stats", JSONObject().apply {
            put("analyzed_apps", appsCount)
            put("total_data_monitored_bytes", totalBytes)
            put("threats_detected", alerts.size)
        })

        val alertsArray = JSONArray()
        alerts.forEach { alert ->
            alertsArray.put(JSONObject().apply {
                put("app", alert.appLabel)
                put("severity", alert.severity)
                put("description", alert.description)
                put("destination", alert.destinationServer)
            })
        }
        root.put("alerts", alertsArray)

        val flowSummary = JSONArray()
        flows.take(10).forEach { flow ->
            flowSummary.put(JSONObject().apply {
                put("ip", flow.destinationIp)
                put("port", flow.destinationPort)
                put("protocol", flow.protocol)
                put("bytes", flow.bytesSent + flow.bytesReceived)
            })
        }
        root.put("recent_flows_sample", flowSummary)

        return root.toString(4)
    }
}
