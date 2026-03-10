import 'package:flutter/material.dart';
import '../channels/vpn_channel.dart';
import '../models/privacy_alert.dart';
import 'package:intl/intl.dart';

class AlertsScreen extends StatefulWidget {
  const AlertsScreen({super.key});

  @override
  State<AlertsScreen> createState() => _AlertsScreenState();
}

class _AlertsScreenState extends State<AlertsScreen> {
  List<PrivacyAlert> alerts = [];
  bool isLoading = true;

  @override
  void initState() {
    super.initState();
    _loadAlerts();
  }

  Future<void> _loadAlerts() async {
    final fetchedAlerts = await VpnChannel.getAlerts();
    setState(() {
      alerts = fetchedAlerts;
      isLoading = false;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text("Privacy Threats"),
        actions: [
          IconButton(
            icon: const Icon(Icons.refresh),
            onPressed: _loadAlerts,
          ),
        ],
      ),
      body: isLoading
          ? const Center(child: CircularProgressIndicator())
          : alerts.isEmpty
              ? _buildEmptyState()
              : ListView.builder(
                  padding: const EdgeInsets.all(16),
                  itemCount: alerts.length,
                  itemBuilder: (context, index) {
                    return _buildAlertCard(alerts[index]);
                  },
                ),
    );
  }

  Widget _buildEmptyState() {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(Icons.security, size: 64, color: Colors.green.withValues(alpha: 0.5)),
          const SizedBox(height: 16),
          const Text("No privacy threats detected", style: TextStyle(color: Colors.white70)),
        ],
      ),
    );
  }

  Widget _buildAlertCard(PrivacyAlert alert) {
    Color severityColor = Colors.blue;
    IconData icon = Icons.info_outline;

    switch (alert.severity) {
      case 'CRITICAL':
        severityColor = Colors.red;
        icon = Icons.gpp_maybe_rounded;
        break;
      case 'HIGH':
        severityColor = Colors.orange;
        icon = Icons.warning_amber_rounded;
        break;
      case 'MEDIUM':
        severityColor = Colors.yellow;
        icon = Icons.priority_high;
        break;
    }

    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      child: ListTile(
        leading: Icon(icon, color: severityColor),
        title: Text(alert.appLabel, style: const TextStyle(fontWeight: FontWeight.bold)),
        subtitle: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const SizedBox(height: 4),
            Text(alert.description),
            const SizedBox(height: 4),
            Text(
              DateFormat('MMM d, HH:mm').format(DateTime.fromMillisecondsSinceEpoch(alert.timestamp)),
              style: const TextStyle(fontSize: 12, color: Colors.white54),
            ),
          ],
        ),
        trailing: const Icon(Icons.chevron_right),
        onTap: () {
          // Future: Navigate to detail
        },
      ),
    );
  }
}
