import 'package:flutter/material.dart';
import '../channels/vpn_channel.dart';
import '../models/network_flow.dart';

class AppDetailScreen extends StatefulWidget {
  final String packageName;
  const AppDetailScreen({super.key, required this.packageName});

  @override
  State<AppDetailScreen> createState() => _AppDetailScreenState();
}

class _AppDetailScreenState extends State<AppDetailScreen> {
  List<NetworkFlow> flows = [];
  bool isLoading = true;

  @override
  void initState() {
    super.initState();
    _loadFlows();
  }

  Future<void> _loadFlows() async {
    final fetchedFlows = await VpnChannel.getAppDetail(widget.packageName);
    setState(() {
      flows = fetchedFlows;
      isLoading = false;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(widget.packageName),
        actions: [
          IconButton(
            icon: const Icon(Icons.refresh),
            onPressed: _loadFlows,
          ),
        ],
      ),
      body: isLoading
          ? const Center(child: CircularProgressIndicator())
          : Padding(
              padding: const EdgeInsets.all(20.0),
              child: Column(
                children: [
                  _buildRiskIndicator(85), // Placeholder risk score for now
                  const SizedBox(height: 24),
                  const Align(
                    alignment: Alignment.centerLeft,
                    child: Text(
                      "NETWORK ACTIVITY",
                      style: TextStyle(fontSize: 12, fontWeight: FontWeight.bold, color: Colors.white54, letterSpacing: 1.2),
                    ),
                  ),
                  const SizedBox(height: 12),
                  Expanded(
                    child: flows.isEmpty
                        ? const Center(child: Text("No network activity recorded", style: TextStyle(color: Colors.white54)))
                        : ListView.builder(
                            itemCount: flows.length,
                            itemBuilder: (context, index) {
                              final flow = flows[index];
                              return _buildFlowItem(
                                flow.dnsDomain ?? flow.destinationIp,
                                flow.protocol,
                                "${((flow.bytesSent + flow.bytesReceived) / 1024).toStringAsFixed(1)} KB",
                              );
                            },
                          ),
                  ),
                ],
              ),
            ),
    );
  }

  Widget _buildRiskIndicator(int score) {
    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: const Color(0xFF1E293B),
        borderRadius: BorderRadius.circular(16),
      ),
      child: Column(
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              const Text("Privacy Risk Level", style: TextStyle(color: Colors.white70)),
              Text("$score/100", style: const TextStyle(fontSize: 20, fontWeight: FontWeight.bold, color: Colors.redAccent)),
            ],
          ),
          const SizedBox(height: 12),
          ClipRRect(
            borderRadius: BorderRadius.circular(10),
            child: LinearProgressIndicator(
              value: score / 100,
              minHeight: 8,
              backgroundColor: Colors.white10,
              color: score > 70 ? Colors.redAccent : (score > 40 ? Colors.orangeAccent : Colors.greenAccent),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildFlowItem(String dest, String protocol, String size) {
    return Card(
      margin: const EdgeInsets.only(bottom: 8),
      color: Colors.white.withValues(alpha: 0.03),
      child: ListTile(
        title: Text(dest, style: const TextStyle(fontSize: 14, fontWeight: FontWeight.w500)),
        subtitle: Text(protocol, style: const TextStyle(fontSize: 12, color: Colors.white54)),
        trailing: Text(size, style: const TextStyle(fontSize: 13, fontWeight: FontWeight.bold, color: Colors.blue)),
      ),
    );
  }
}
