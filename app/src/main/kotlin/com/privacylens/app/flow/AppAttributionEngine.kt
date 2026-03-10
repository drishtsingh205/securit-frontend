package com.privacylens.app.flow

import android.content.Context
import android.content.pm.PackageManager
import java.io.File
import java.util.Scanner

class AppAttributionEngine(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val uidCache = mutableMapOf<Int, AppInfo>()

    data class AppInfo(
        val packageName: String,
        val label: String,
        val uid: Int
    )

    fun findAppForConnection(destIp: String, destPort: Int, protocol: String): AppInfo? {
        val uid = when (protocol.uppercase()) {
            "TCP" -> findUidInProcNet("/proc/net/tcp", destIp, destPort)
            "UDP" -> findUidInProcNet("/proc/net/udp", destIp, destPort)
            else -> -1
        }

        if (uid == -1) return null

        return uidCache.getOrPut(uid) {
            val packages = packageManager.getPackagesForUid(uid)
            val pkgName = packages?.firstOrNull() ?: "unknown"
            val label = try {
                packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkgName, 0)).toString()
            } catch (e: Exception) {
                pkgName
            }
            AppInfo(pkgName, label, uid)
        }
    }

    private fun findUidInProcNet(path: String, destIp: String, destPort: Int): Int {
        try {
            val file = File(path)
            if (!file.exists()) return -1

            val hexIp = ipToHex(destIp)
            val hexPort = String.format("%04X", destPort)
            val target = "$hexIp:$hexPort"

            Scanner(file).use { scanner ->
                if (scanner.hasNextLine()) scanner.nextLine() // Skip header
                while (scanner.hasNextLine()) {
                    val line = scanner.nextLine().trim()
                    val parts = line.split(Regex("\\s+"))
                    if (parts.size > 7) {
                        val remoteAddress = parts[2]
                        if (remoteAddress == target) {
                            return parts[7].toInt() // UID is at index 7
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return -1
    }

    private fun ipToHex(ip: String): String {
        val parts = ip.split(".")
        if (parts.size != 4) return ""
        return String.format("%02X%02X%02X%02X", 
            parts[0].toInt(), parts[1].toInt(), parts[2].toInt(), parts[3].toInt())
    }
}
