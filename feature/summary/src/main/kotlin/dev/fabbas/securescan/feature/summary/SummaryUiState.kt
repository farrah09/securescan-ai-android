package dev.fabbas.securescan.feature.summary

import dev.fabbas.securescan.core.model.ScanAnalysisResult

sealed interface SummaryUiState {
    data object NoResult : SummaryUiState
    data class Success(val result: ScanAnalysisResult) : SummaryUiState
}
