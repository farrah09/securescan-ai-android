package dev.fabbas.securescan.feature.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.fabbas.securescan.core.domain.ScanResultStore
import dev.fabbas.securescan.core.model.ScanAnalysisResult
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SummaryViewModel @Inject constructor(
    resultStore: ScanResultStore,
) : ViewModel() {

    val uiState: StateFlow<SummaryUiState> = resultStore.current
        .map { result ->
            if (result != null) SummaryUiState.Success(result.sortedForDisplay())
            else SummaryUiState.NoResult
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = SummaryUiState.NoResult,
        )
}

// Relies on RiskSeverity declaration order: CRITICAL is first, so the most
// severe issues always render at the top regardless of engine output order.
private fun ScanAnalysisResult.sortedForDisplay(): ScanAnalysisResult =
    copy(detectedIssues = detectedIssues.sortedBy { it.severity })
