package dev.fabbas.securescan.feature.scan

sealed interface ScanInputIntent {
    data class UpdateInput(val text: String) : ScanInputIntent
    data object LoadSample : ScanInputIntent
    data object ClearInput : ScanInputIntent
    data object Analyze : ScanInputIntent
}
