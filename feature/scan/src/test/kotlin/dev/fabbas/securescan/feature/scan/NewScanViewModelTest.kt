package dev.fabbas.securescan.feature.scan

import dev.fabbas.securescan.core.domain.AnalyzeScanTextUseCase
import dev.fabbas.securescan.core.domain.ScanResultStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class NewScanViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var useCase: AnalyzeScanTextUseCase
    private lateinit var resultStore: ScanResultStore
    private lateinit var viewModel: NewScanViewModel

    @Before
    fun setUp() {
        useCase = AnalyzeScanTextUseCase()
        resultStore = ScanResultStore()
        viewModel = NewScanViewModel(useCase, resultStore)
    }

    // -- Initial state ----------------------------------------------------------------------

    @Test
    fun initialState_isEmptyPhase() {
        val state = viewModel.state.value
        assertEquals(ScanInputState.Phase.Empty, state.phase)
        assertEquals("", state.input)
        assertNull(state.error)
    }

    // -- Input changes ----------------------------------------------------------------------

    @Test
    fun updateInput_withValidLength_transitionsToValidPhase() {
        val validInput = "a".repeat(ScanInputValidator.MIN_CHARS)
        viewModel.handleIntent(ScanInputIntent.UpdateInput(validInput))
        assertEquals(ScanInputState.Phase.Valid, viewModel.state.value.phase)
    }

    @Test
    fun updateInput_withShortText_transitionsToEditingPhase() {
        viewModel.handleIntent(ScanInputIntent.UpdateInput("short"))
        assertEquals(ScanInputState.Phase.Editing, viewModel.state.value.phase)
    }

    @Test
    fun updateInput_withBlankText_transitionsToEmptyPhase() {
        viewModel.handleIntent(ScanInputIntent.UpdateInput("   "))
        assertEquals(ScanInputState.Phase.Empty, viewModel.state.value.phase)
    }

    // -- Analyze action ---------------------------------------------------------------------

    @Test
    fun analyze_withValidInput_storesResultInStore() = runTest {
        val validInput = "frida detected\n" + "a".repeat(50)
        viewModel.handleIntent(ScanInputIntent.UpdateInput(validInput))
        viewModel.handleIntent(ScanInputIntent.Analyze)

        val stored = resultStore.current.value
        assertNotNull(stored)
        assertTrue(stored!!.score > 0)
    }

    @Test
    fun analyze_withValidInput_sendsNavigationEffect() = runTest {
        val validInput = "a".repeat(ScanInputValidator.MIN_CHARS)
        viewModel.handleIntent(ScanInputIntent.UpdateInput(validInput))
        viewModel.handleIntent(ScanInputIntent.Analyze)

        val effect = viewModel.effects.first()
        assertTrue(effect is ScanInputEffect.NavigateToSummary)
    }

    @Test
    fun analyze_withEmptyPhase_doesNotNavigate_setsErrorState() = runTest {
        // State is Empty (default) — no input entered
        viewModel.handleIntent(ScanInputIntent.Analyze)

        val state = viewModel.state.value
        assertEquals(ScanInputState.Phase.Invalid, state.phase)
        assertNotNull(state.error)
        assertTrue(state.error is ScanInputError.EmptyInput)
    }

    @Test
    fun analyze_withEditingPhase_doesNotNavigate_setsTooShortError() = runTest {
        viewModel.handleIntent(ScanInputIntent.UpdateInput("short"))
        viewModel.handleIntent(ScanInputIntent.Analyze)

        val state = viewModel.state.value
        assertEquals(ScanInputState.Phase.Invalid, state.phase)
        assertTrue(state.error is ScanInputError.TooShort)
    }

    @Test
    fun analyze_withInvalidInput_doesNotWriteToStore() = runTest {
        viewModel.handleIntent(ScanInputIntent.Analyze)
        assertNull(resultStore.current.value)
    }

    @Test
    fun analyze_storedResultMatchesEngineOutputForSameInput() = runTest {
        val input = "insecure storage of session data detected, cleartext traffic enabled " +
            "on all debug endpoints of the release candidate build"
        viewModel.handleIntent(ScanInputIntent.UpdateInput(input))
        viewModel.handleIntent(ScanInputIntent.Analyze)

        // The store must carry the engine output unmodified — the Summary feature
        // depends on this seam for its data
        assertEquals(useCase(input), resultStore.current.value)
    }

    @Test
    fun analyze_secondRun_overwritesPreviousResult() = runTest {
        val criticalInput = "frida detected on device " + "x".repeat(ScanInputValidator.MIN_CHARS)
        viewModel.handleIntent(ScanInputIntent.UpdateInput(criticalInput))
        viewModel.handleIntent(ScanInputIntent.Analyze)
        val firstScore = resultStore.current.value!!.score

        val lowInput = "logging enabled in build " + "x".repeat(ScanInputValidator.MIN_CHARS)
        viewModel.handleIntent(ScanInputIntent.UpdateInput(lowInput))
        viewModel.handleIntent(ScanInputIntent.Analyze)

        val second = resultStore.current.value
        assertNotNull(second)
        assertEquals(useCase(lowInput), second)
        assertTrue(second!!.score < firstScore)
    }

    // -- Load sample ------------------------------------------------------------------------

    @Test
    fun loadSample_transitionsToValidPhase() {
        viewModel.handleIntent(ScanInputIntent.LoadSample)
        assertEquals(ScanInputState.Phase.Valid, viewModel.state.value.phase)
        assertTrue(viewModel.state.value.input.isNotBlank())
    }

    // -- Clear input ------------------------------------------------------------------------

    @Test
    fun clearInput_resetsStateAndStore() = runTest {
        // First analyze to populate the store
        val validInput = "a".repeat(ScanInputValidator.MIN_CHARS)
        viewModel.handleIntent(ScanInputIntent.UpdateInput(validInput))
        viewModel.handleIntent(ScanInputIntent.Analyze)
        assertNotNull(resultStore.current.value)

        viewModel.handleIntent(ScanInputIntent.ClearInput)

        assertEquals(ScanInputState.Phase.Empty, viewModel.state.value.phase)
        assertEquals("", viewModel.state.value.input)
        assertNull(resultStore.current.value)
    }
}
