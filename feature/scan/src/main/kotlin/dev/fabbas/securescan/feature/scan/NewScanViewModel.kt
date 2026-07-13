package dev.fabbas.securescan.feature.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.fabbas.securescan.core.domain.AnalyzeScanTextUseCase
import dev.fabbas.securescan.core.domain.ScanResultStore
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewScanViewModel @Inject constructor(
    private val analyzeScanText: AnalyzeScanTextUseCase,
    private val resultStore: ScanResultStore,
) : ViewModel() {

    private val _state = MutableStateFlow(ScanInputState())
    val state: StateFlow<ScanInputState> = _state.asStateFlow()

    private val _effects = Channel<ScanInputEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun handleIntent(intent: ScanInputIntent) {
        when (intent) {
            is ScanInputIntent.UpdateInput -> onInputChanged(intent.text)
            ScanInputIntent.LoadSample -> onLoadSample()
            ScanInputIntent.ClearInput -> onClearInput()
            ScanInputIntent.Analyze -> onAnalyze()
        }
    }

    private fun onInputChanged(text: String) {
        _state.value = ScanInputState(
            input = text,
            phase = when {
                text.isBlank() -> ScanInputState.Phase.Empty
                ScanInputValidator.validate(text) == null -> ScanInputState.Phase.Valid
                else -> ScanInputState.Phase.Editing
            },
        )
    }

    private fun onLoadSample() {
        _state.value = ScanInputState(
            input = SAMPLE_REPORT,
            phase = ScanInputState.Phase.Valid,
        )
    }

    private fun onClearInput() {
        _state.value = ScanInputState()
        resultStore.clear()
    }

    private fun onAnalyze() {
        val current = _state.value
        if (current.phase == ScanInputState.Phase.Valid) {
            viewModelScope.launch {
                val result = analyzeScanText(current.input)
                resultStore.store(result)
                _effects.send(ScanInputEffect.NavigateToSummary(reportId = 0L))
            }
        } else {
            val error = ScanInputValidator.validate(current.input) ?: ScanInputError.EmptyInput
            _state.value = current.copy(
                phase = ScanInputState.Phase.Invalid,
                error = error,
            )
        }
    }
}
