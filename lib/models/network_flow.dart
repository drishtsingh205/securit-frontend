class NetworkFlow {
  final int id;
  final int appUid;
  final String destinationIp;
  final int destinationPort;
  final String protocol;
  final int bytesSent;
  final int bytesReceived;
  final int packetCount;
  final int connectionDuration;
  final String? dnsDomain;
  final int startTimestamp;
  final int endTimestamp;
  final String? serverCountry;
  final bool isBackground;

  NetworkFlow({
    required this.id,
    required this.appUid,
    required this.destinationIp,
    required this.destinationPort,
    required this.protocol,
    required this.bytesSent,
    required this.bytesReceived,
    required this.packetCount,
    required this.connectionDuration,
    this.dnsDomain,
    required this.startTimestamp,
    required this.endTimestamp,
    this.serverCountry,
    this.isBackground = false,
  });

  factory NetworkFlow.fromMap(Map<String, dynamic> map) {
    return NetworkFlow(
      id: map['id'] as int,
      appUid: map['appUid'] as int,
      destinationIp: map['destinationIp'] as String,
      destinationPort: map['destinationPort'] as int,
      protocol: map['protocol'] as String,
      bytesSent: map['bytesSent'] as int,
      bytesReceived: map['bytesReceived'] as int,
      packetCount: map['packetCount'] as int,
      connectionDuration: map['connectionDuration'] as int,
      dnsDomain: map['dnsDomain'] as String?,
      startTimestamp: map['startTimestamp'] as int,
      endTimestamp: map['endTimestamp'] as int,
      serverCountry: map['serverCountry'] as String?,
      isBackground: (map['isBackground'] ?? false) as bool,
    );
  }
}
