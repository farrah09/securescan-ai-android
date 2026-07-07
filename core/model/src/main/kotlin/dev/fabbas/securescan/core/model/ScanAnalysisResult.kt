package dev.fabbas.securescan.core.model

data class ScanAnalysisResult(
    val score: Int,
    val severity: RiskSeverity,
    val detectedIssues: List<DetectedIssue>,
    val recommendedFixes: List<RecommendedFix>,
    val checklist: List<SecurityChecklistItem>,
)
