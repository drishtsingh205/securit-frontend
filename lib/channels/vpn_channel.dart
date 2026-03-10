import 'package:flutter/services.dart';
import '../models/app_metadata.dart';
import '../models/privacy_alert.dart';
import '../models/network_flow.dart';

class VpnChannel {
  static const _channel = MethodChannel('com.privacylens.app/vpn');

  static Future<bool> startVpn() async {
    try {
      final bool result = await _channel.invokeMethod('startVpn');
      return result;
    } on PlatformException catch (e) {
      print("Failed to start VPN: '${e.message}'.");
      return false;
    }
  }

  static Future<bool> stopVpn() async {
    try {
      final bool result = await _channel.invokeMethod('stopVpn');
      return result;
    } on PlatformException catch (e) {
      print("Failed to stop VPN: '${e.message}'.");
      return false;
    }
  }

  static Future<Map<String, dynamic>> getStats() async {
    try {
      final Map<dynamic, dynamic> stats = await _channel.invokeMethod('getStats');
      return Map<String, dynamic>.from(stats);
    } on PlatformException catch (e) {
      print("Failed to get stats: '${e.message}'.");
      return {};
    }
  }

  static Future<List<PrivacyAlert>> getAlerts() async {
    try {
      final List<dynamic> alerts = await _channel.invokeMethod('getAlerts');
      return alerts.map((a) => PrivacyAlert.fromMap(Map<String, dynamic>.from(a))).toList();
    } on PlatformException catch (e) {
      print("Failed to get alerts: '${e.message}'.");
      return [];
    }
  }

  static Future<List<AppMetadata>> getApps() async {
    try {
      final List<dynamic> apps = await _channel.invokeMethod('getApps');
      return apps.map((a) => AppMetadata.fromMap(Map<String, dynamic>.from(a))).toList();
    } on PlatformException catch (e) {
      print("Failed to get apps: '${e.message}'.");
      return [];
    }
  }

  static Future<List<NetworkFlow>> getAppDetail(String packageName) async {
    try {
      final List<dynamic> flows = await _channel.invokeMethod('getAppDetail', {'packageName': packageName});
      return flows.map((f) => NetworkFlow.fromMap(Map<String, dynamic>.from(f))).toList();
    } on PlatformException catch (e) {
      print("Failed to get app detail: '${e.message}'.");
      return [];
    }
  }
}
