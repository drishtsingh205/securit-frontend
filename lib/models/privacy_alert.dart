class PrivacyAlert {
  final int id;
  final String packageName;
  final String appLabel;
  final String severity;
  final int timestamp;
  final String description;
  final String? destinationServer;
  final String? protocol;

  PrivacyAlert({
    required this.id,
    required this.packageName,
    required this.appLabel,
    required this.severity,
    required this.timestamp,
    required this.description,
    this.destinationServer,
    this.protocol,
  });

  factory PrivacyAlert.fromMap(Map<String, dynamic> map) {
    return PrivacyAlert(
      id: map['id'] as int,
      packageName: map['packageName'] as String,
      appLabel: map['appLabel'] as String,
      severity: map['severity'] as String,
      timestamp: map['timestamp'] as int,
      description: map['description'] as String,
      destinationServer: map['destinationServer'] as String?,
      protocol: map['protocol'] as String?,
    );
  }
}
