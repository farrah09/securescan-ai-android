package dev.fabbas.securescan.feature.summary

import dev.fabbas.securescan.core.domain.AnalyzeScanTextUseCase
import dev.fabbas.securescan.core.domain.ScanResultStore
import dev.fabbas.securescan.core.model.DetectedIssue
import dev.fabbas.securescan.core.model.RiskSeverity
import dev.fabbas.securescan.core.model.ScanAnalysisResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SummaryViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val analyzeUseCase = AnalyzeScanTextUseCase()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_withNoStoredResult_isNoResult() {
        val store = ScanResultStore()
        val vm = SummaryViewModel(store)
        assertEquals(SummaryUiState.NoResult, vm.uiState.value)
    }

    @Test
    fun uiState_withStoredResult_isSuccess() {
        val store = ScanResultStore()
        val result = analyzeUseCase("frida detected and hardcoded api key found")
        store.store(result)

        val vm = SummaryViewModel(store)
        val state = vm.uiState.value

        assertTrue(state is SummaryUiState.Success)
        assertEquals(result, (state as SummaryUiState.Success).result)
    }

    @Test
    fun uiState_updatesWhenStoreReceivesNewResult() = runTest {
        val store = ScanResultStore()
        val vm = SummaryViewModel(store)

        assertEquals(SummaryUiState.NoResult, vm.uiState.value)

        val result = analyzeUseCase("insecure storage detected")
        store.store(result)

        val updated = vm.uiState.value
        assertTrue(updated is SummaryUiState.Success)
        assertEquals(result, (updated as SummaryUiState.Success).result)
    }

    @Test
    fun uiState_afterStoreClear_returnsToNoResult() = runTest {
        val store = ScanResultStore()
        val result = analyzeUseCase("logging enabled backup allowed")
        store.store(result)

        val vm = SummaryViewModel(store)
        assertTrue(vm.uiState.value is SummaryUiState.Success)

        store.clear()

        assertEquals(SummaryUiState.NoResult, vm.uiState.value)
    }

    @Test
    fun uiState_ordersDetectedIssuesBySeverity() {
        val store = ScanResultStore()
        store.store(
            ScanAnalysisResult(
                score = 65,
                severity = RiskSeverity.HIGH,
                detectedIssues = listOf(
                    DetectedIssue("Low issue", "desc", RiskSeverity.LOW),
                    DetectedIssue("Critical issue", "desc", RiskSeverity.CRITICAL),
                    DetectedIssue("Medium issue", "desc", RiskSeverity.MEDIUM),
                    DetectedIssue("High issue", "desc", RiskSeverity.HIGH),
                ),
                recommendedFixes = emptyList(),
                checklist = emptyList(),
            ),
        )

        val vm = SummaryViewModel(store)
        val issues = (vm.uiState.value as SummaryUiState.Success).result.detectedIssues

        assertEquals(
            listOf(
                RiskSeverity.CRITICAL,
                RiskSeverity.HIGH,
                RiskSeverity.MEDIUM,
                RiskSeverity.LOW,
            ),
            issues.map { it.severity },
        )
    }

    @Test
    fun successState_exposesCorrectScoreAndSeverity() {
        val store = ScanResultStore()
        // 3 CRITICAL signals (+30 each) = 90 → CRITICAL
        val result = analyzeUseCase("frida objection hardcoded api key")
        store.store(result)

        val vm = SummaryViewModel(store)
        val state = vm.uiState.value as SummaryUiState.Success

        assertTrue(state.result.score in 80..100)
        assertTrue(state.result.detectedIssues.isNotEmpty())
        assertTrue(state.result.recommendedFixes.isNotEmpty())
        assertEquals(8, state.result.checklist.size)
    }
}
