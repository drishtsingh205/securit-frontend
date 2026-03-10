import 'package:flutter/material.dart';
import 'dart:async';
import '../channels/vpn_channel.dart';
import '../models/app_metadata.dart';
import '../widgets/live_traffic_meter.dart';
import 'alerts_screen.dart';
import 'reports_screen.dart';
import 'app_detail_screen.dart';

class DashboardScreen extends StatefulWidget {
  const DashboardScreen({super.key});

  @override
  State<DashboardScreen> createState() => _DashboardScreenState();
}

class _DashboardScreenState extends State<DashboardScreen> {
  bool isVpnActive = false;
  Map<String, dynamic> stats = {"activeApps": 0, "totalBytes": 0};
  List<AppMetadata> apps = [];
  Timer? _statsTimer;
  
  int lastBytesSent = 0;
  int lastBytesReceived = 0;
  int upSpeed = 0;
  int downSpeed = 0;

  @override
  void initState() {
    super.initState();
    _refreshStats();
    _startStatsTimer();
  }

  @override
  void dispose() {
    _statsTimer?.cancel();
    super.dispose();
  }

  void _startStatsTimer() {
    _statsTimer = Timer.periodic(const Duration(seconds: 3), (timer) {
      if (isVpnActive) {
        _refreshStats();
      }
    });
  }

  void _refreshStats() async {
    final newStats = await VpnChannel.getStats();
    final fetchedApps = await VpnChannel.getApps();
    
    if (mounted) {
      setState(() {
        final currentSent = newStats["bytesSent"] ?? 0;
        final currentReceived = newStats["bytesReceived"] ?? 0;
        
        if (lastBytesSent > 0 || lastBytesReceived > 0) {
          // Speed = bytes / seconds (timer is 3s)
          upSpeed = ((currentSent - lastBytesSent) / 3 / 1024).round();
          downSpeed = ((currentReceived - lastBytesReceived) / 3 / 1024).round();
        }
        
        lastBytesSent = currentSent;
        lastBytesReceived = currentReceived;
        stats = newStats;
        apps = fetchedApps;
      });
    }
  }

  void _toggleVpn() async {
    if (isVpnActive) {
      await VpnChannel.stopVpn();
    } else {
      await VpnChannel.startVpn();
    }
    setState(() {
      isVpnActive = !isVpnActive;
      if (!isVpnActive) {
        upSpeed = 0;
        downSpeed = 0;
      }
    });
    _refreshStats();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('PrivacyLens'),
        centerTitle: true,
        backgroundColor: Colors.transparent,
        elevation: 0,
        actions: [
          IconButton(
            icon: const Icon(Icons.assessment_outlined),
            onPressed: () => Navigator.push(
              context,
              MaterialPageRoute(builder: (context) => const ReportsScreen()),
            ),
          ),
        ],
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(20.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            InkWell(
              onTap: () => Navigator.push(
                context,
                MaterialPageRoute(builder: (context) => const AlertsScreen()),
              ),
              child: _buildRiskCard(),
            ),
            const SizedBox(height: 24),
            LiveTrafficMeter(upSpeed: upSpeed, downSpeed: downSpeed),
            const SizedBox(height: 24),
            _buildStatRow("Monitored Apps", stats["activeApps"]?.toString() ?? "0"),
            _buildStatRow("Data Analyzed", "${((stats["totalBytes"] ?? 0) / 1024).toStringAsFixed(1)} KB"),
            const SizedBox(height: 32),
            const Text(
              "APPLICATIONS",
              style: TextStyle(fontSize: 12, fontWeight: FontWeight.bold, color: Colors.white54, letterSpacing: 1.2),
            ),
            const SizedBox(height: 12),
            ...apps.map((app) => _buildAppItem(app)).toList(),
            if (apps.isEmpty)
              const Center(
                child: Padding(
                  padding: EdgeInsets.symmetric(vertical: 20),
                  child: Text("No apps detected yet", style: TextStyle(color: Colors.white30)),
                ),
              ),
            const SizedBox(height: 32),
            SizedBox(
              width: double.infinity,
              height: 56,
              child: ElevatedButton(
                onPressed: _toggleVpn,
                style: ElevatedButton.styleFrom(
                  backgroundColor: isVpnActive ? Colors.red : Colors.blue,
                  shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                ),
                child: Text(
                  isVpnActive ? "STOP MONITORING" : "START PRIVACY PROTECTION",
                  style: const TextStyle(fontWeight: FontWeight.bold),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildAppItem(AppMetadata app) {
    return Card(
      margin: const EdgeInsets.only(bottom: 8),
      child: ListTile(
        leading: CircleAvatar(
          backgroundColor: Colors.blue.withValues(alpha: 0.1),
          child: const Icon(Icons.android, color: Colors.blue),
        ),
        title: Text(app.appLabel, style: const TextStyle(fontWeight: FontWeight.w600)),
        subtitle: Text(app.packageName, style: const TextStyle(fontSize: 12, color: Colors.white54)),
        trailing: Container(
          padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
          decoration: BoxDecoration(
            color: _getRiskColor(app.privacyRiskScore).withValues(alpha: 0.1),
            borderRadius: BorderRadius.circular(8),
          ),
          child: Text(
            "${app.privacyRiskScore}",
            style: TextStyle(color: _getRiskColor(app.privacyRiskScore), fontWeight: FontWeight.bold),
          ),
        ),
        onTap: () => Navigator.push(
          context,
          MaterialPageRoute(builder: (context) => AppDetailScreen(packageName: app.packageName)),
        ),
      ),
    );
  }

  Color _getRiskColor(int score) {
    if (score > 70) return Colors.red;
    if (score > 40) return Colors.orange;
    return Colors.green;
  }

  Widget _buildRiskCard() {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(24),
      decoration: BoxDecoration(
        gradient: LinearGradient(
          colors: [Colors.blue.withValues(alpha: 0.2), Colors.cyan.withValues(alpha: 0.1)],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
        borderRadius: BorderRadius.circular(24),
        border: Border.all(color: Colors.blue.withValues(alpha: 0.3)),
      ),
      child: Column(
        children: const [
          Text("Privacy Status", style: TextStyle(color: Colors.white70)),
          SizedBox(height: 8),
          Text("SECURE", style: TextStyle(fontSize: 40, fontWeight: FontWeight.bold, color: Colors.greenAccent)),
          SizedBox(height: 8),
          Text("Tap to view recent threats", style: TextStyle(color: Colors.white54)),
        ],
      ),
    );
  }

  Widget _buildStatRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8.0),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(label, style: const TextStyle(fontSize: 16, color: Colors.white70)),
          Text(value, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold, color: Colors.blue)),
        ],
      ),
    );
  }
}
