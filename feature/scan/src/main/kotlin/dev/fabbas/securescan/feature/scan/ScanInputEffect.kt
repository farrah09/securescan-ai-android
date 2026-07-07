package dev.fabbas.securescan.feature.scan

sealed interface ScanInputEffect {
    data class NavigateToSummary(val reportId: Long) : ScanInputEffect
}
