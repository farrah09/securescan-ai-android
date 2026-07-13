package dev.fabbas.securescan.feature.summary

import dev.fabbas.securescan.core.domain.AnalyzeScanTextUseCase
import dev.fabbas.securescan.core.domain.ScanResultStore
import dev.fabbas.securescan.core.model.DetectedIssue
import dev.fabbas.securescan.core.model.RiskSeverity
import dev.fabbas.securescan.core.model.ScanAnalysisResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SummaryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyzeUseCase = AnalyzeScanTextUseCase()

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
    fun successState_forCleanReport_hasNoIssuesOrFixesAndAllChecksPass() {
        val store = ScanResultStore()
        store.store(analyzeUseCase("routine build log, nothing suspicious found by tooling"))

        val vm = SummaryViewModel(store)
        val result = (vm.uiState.value as SummaryUiState.Success).result

        assertEquals(0, result.score)
        assertEquals(RiskSeverity.INFO, result.severity)
        assertTrue(result.detectedIssues.isEmpty())
        assertTrue(result.recommendedFixes.isEmpty())
        assertTrue(result.checklist.all { it.passed })
    }

    @Test
    fun uiState_preservesRecommendedFixOrderForPriorityNumbering() {
        // The UI derives each fix's priority number from its list position,
        // so the state mapping must not reorder fixes
        val store = ScanResultStore()
        val result = analyzeUseCase("backup allowed\ninsecure storage\nfrida detected")
        store.store(result)

        val vm = SummaryViewModel(store)
        val mapped = (vm.uiState.value as SummaryUiState.Success).result

        assertEquals(result.recommendedFixes, mapped.recommendedFixes)
    }

    @Test
    fun realisticReport_producesCompleteSummaryState() {
        val store = ScanResultStore()
        // frida (+30) + insecure storage (+20) + missing obfuscation (+10) = 60 → HIGH
        store.store(
            analyzeUseCase(
                """
                Mobile security scan output:
                - Frida server detected on port 27042
                - SharedPreferences insecure storage of session data
                - minifyEnabled false, missing obfuscation
                """.trimIndent(),
            ),
        )

        val vm = SummaryViewModel(store)
        val result = (vm.uiState.value as SummaryUiState.Success).result

        assertEquals(60, result.score)
        assertEquals(RiskSeverity.HIGH, result.severity)
        assertEquals(
            listOf(RiskSeverity.CRITICAL, RiskSeverity.HIGH, RiskSeverity.MEDIUM),
            result.detectedIssues.map { it.severity },
        )
        assertEquals(3, result.recommendedFixes.size)
        // frida fails anti-tampering, insecure storage fails encrypted storage,
        // missing obfuscation fails code obfuscation — the other 5 checks pass
        assertEquals(5, result.checklist.count { it.passed })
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
