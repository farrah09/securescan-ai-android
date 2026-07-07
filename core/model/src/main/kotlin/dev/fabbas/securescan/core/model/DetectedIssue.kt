package dev.fabbas.securescan.core.model

data class DetectedIssue(
    val title: String,
    val description: String,
    val severity: RiskSeverity,
)
