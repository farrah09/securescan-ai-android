package dev.fabbas.securescan.core.domain

import dev.fabbas.securescan.core.model.ScanAnalysisResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ScanResultStore {
    private val _current = MutableStateFlow<ScanAnalysisResult?>(null)
    val current: StateFlow<ScanAnalysisResult?> = _current.asStateFlow()

    fun store(result: ScanAnalysisResult) {
        _current.value = result
    }

    fun clear() {
        _current.value = null
    }
}
