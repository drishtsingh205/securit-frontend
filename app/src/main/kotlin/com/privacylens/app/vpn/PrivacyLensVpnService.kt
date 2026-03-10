package com.privacylens.app.vpn

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import android.util.Log
import com.privacylens.app.packet.PacketParser
import com.privacylens.app.flow.FlowAggregator
import kotlinx.coroutines.*
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicBoolean
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PrivacyLensVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private val isRunning = AtomicBoolean(false)
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @Inject
    lateinit var flowAggregator: FlowAggregator

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (isRunning.compareAndSet(false, true)) {
            setupVpn()
            startCapture()
        }
        return START_STICKY
    }

    private fun setupVpn() {
        val builder = Builder()
        builder.addAddress("10.0.0.2", 32)
        builder.addRoute("0.0.0.0", 0)
        builder.addRoute("::", 0)
        builder.setMtu(1500)
        builder.setSession("PrivacyLens VPN")
        
        vpnInterface = builder.establish()
    }

    private fun startCapture() {
        serviceScope.launch {
            val input = FileInputStream(vpnInterface?.fileDescriptor)
            val output = FileOutputStream(vpnInterface?.fileDescriptor)
            val buffer = ByteBuffer.allocate(16384)

            while (isRunning.get()) {
                val read = input.read(buffer.array())
                if (read > 0) {
                    val data = buffer.duplicate()
                    data.limit(read)
                    
                    // Parse packet metadata
                    val metadata = PacketParser.parse(data, read)
                    if (metadata != null) {
                        flowAggregator.processPacket(metadata)
                    }

                    // Normally we would forward to internet here.
                    // For local analysis, we act as a transparent proxy.
                }
                buffer.clear()
            }
        }
    }

    override fun onDestroy() {
        isRunning.set(false)
        serviceScope.cancel()
        vpnInterface?.close()
        vpnInterface = null
        super.onDestroy()
    }
}
