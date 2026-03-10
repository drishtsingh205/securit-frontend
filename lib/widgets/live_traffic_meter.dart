import 'package:flutter/material.dart';

class LiveTrafficMeter extends StatelessWidget {
  final int upSpeed;
  final int downSpeed;

  const LiveTrafficMeter({super.key, required this.upSpeed, required this.downSpeed});

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: const Color(0xFF1E293B),
        borderRadius: BorderRadius.circular(20),
      ),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceAround,
        children: [
          _buildIndicator("UPLOAD", "$upSpeed KB/s", Colors.cyan),
          Container(width: 1, height: 40, color: Colors.white10),
          _buildIndicator("DOWNLOAD", "$downSpeed KB/s", Colors.greenAccent),
        ],
      ),
    );
  }

  Widget _buildIndicator(String label, String value, Color color) {
    return Column(
      children: [
        Text(label, style: const TextStyle(fontSize: 10, color: Colors.white38)),
        const SizedBox(height: 4),
        Text(value, style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold, color: color)),
      ],
    );
  }
}
