class AppMetadata {
  final String packageName;
  final String appLabel;
  final String? appIconPath;
  final int uid;
  final int privacyRiskScore;
  final int lastAnalysisTimestamp;

  AppMetadata({
    required this.packageName,
    required this.appLabel,
    this.appIconPath,
    required this.uid,
    this.privacyRiskScore = 0,
    required this.lastAnalysisTimestamp,
  });

  factory AppMetadata.fromMap(Map<String, dynamic> map) {
    return AppMetadata(
      packageName: map['packageName'] as String,
      appLabel: map['appLabel'] as String,
      appIconPath: map['appIconPath'] as String?,
      uid: map['uid'] as int,
      privacyRiskScore: (map['privacyRiskScore'] ?? 0) as int,
      lastAnalysisTimestamp: map['lastAnalysisTimestamp'] as int,
    );
  }
}
