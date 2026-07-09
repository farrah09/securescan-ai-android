package dev.fabbas.securescan.feature.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.fabbas.securescan.core.domain.ScanResultStore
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
            if (result != null) SummaryUiState.Success(result) else SummaryUiState.NoResult
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = SummaryUiState.NoResult,
        )
}
