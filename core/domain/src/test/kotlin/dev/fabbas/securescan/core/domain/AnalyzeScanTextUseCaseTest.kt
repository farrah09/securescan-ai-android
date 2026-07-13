package dev.fabbas.securescan.core.domain

import dev.fabbas.securescan.core.model.RiskSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AnalyzeScanTextUseCaseTest {

    private lateinit var useCase: AnalyzeScanTextUseCase

    @Before
    fun setUp() {
        useCase = AnalyzeScanTextUseCase()
    }

    // -- Empty / blank input ----------------------------------------------------------------

    @Test
    fun emptyInput_returnsScoreZeroAndInfoSeverity() {
        val result = useCase("")
        assertEquals(0, result.score)
        assertEquals(RiskSeverity.INFO, result.severity)
        assertTrue(result.detectedIssues.isEmpty())
        assertTrue(result.recommendedFixes.isEmpty())
    }

    @Test
    fun blankInput_returnsScoreZeroAndInfoSeverity() {
        val result = useCase("   \n\t  ")
        assertEquals(0, result.score)
        assertEquals(RiskSeverity.INFO, result.severity)
        assertTrue(result.detectedIssues.isEmpty())
    }

    @Test
    fun inputWithNoKnownSignals_returnsInfoSeverity() {
        val result = useCase("Application looks clean. No issues detected in static analysis.")
        assertEquals(RiskSeverity.INFO, result.severity)
        assertEquals(0, result.score)
        assertTrue(result.detectedIssues.isEmpty())
    }

    // -- Severity tiers by score ------------------------------------------------------------

    @Test
    fun lowRiskInput_returnsLowSeverity() {
        // 2 MEDIUM signals (+10 each) = 20 → LOW (20–39)
        val result = useCase("exported activity without permission check\noutdated dependency detected")
        assertEquals(RiskSeverity.LOW, result.severity)
        assertTrue(result.score in 20..39)
    }

    @Test
    fun mediumRiskInput_returnsMediumSeverity() {
        // 4 MEDIUM signals (+10 each) = 40 → MEDIUM (40–59)
        val result = useCase(
            "exported activity found\nweak encryption used\nmissing certificate pinning\noutdated dependency",
        )
        assertEquals(RiskSeverity.MEDIUM, result.severity)
        assertTrue(result.score in 40..59)
    }

    @Test
    fun highRiskInput_returnsHighSeverity() {
        // 3 HIGH signals (+20 each) = 60 → HIGH (60–79)
        val result = useCase(
            "insecure storage of user credentials\nrooted device bypass found\ncleartext traffic enabled",
        )
        assertEquals(RiskSeverity.HIGH, result.severity)
        assertTrue(result.score in 60..79)
    }

    @Test
    fun criticalRiskInput_returnsCriticalSeverity() {
        // 3 CRITICAL signals (+30 each) = 90 → CRITICAL (80–100)
        val result = useCase(
            "frida detected in target process\nobjection framework loaded\nhardcoded api key in strings.xml",
        )
        assertEquals(RiskSeverity.CRITICAL, result.severity)
        assertTrue(result.score in 80..100)
    }

    // -- Score arithmetic -------------------------------------------------------------------

    @Test
    fun multipleFindings_increaseScoreOverSingleFinding() {
        val single = useCase("logging enabled")
        val multiple = useCase("logging enabled\nbackup allowed")
        assertTrue(multiple.score > single.score)
    }

    @Test
    fun scoreNeverExceeds100() {
        // All signals present — raw sum would be far above 100
        val allSignals = useCase(
            "frida objection xposed ssl pinning bypass hardcoded api key hardcoded token " +
                "rooted device insecure storage cleartext traffic enabled debuggable true " +
                "missing obfuscation weak encryption exported activity missing certificate pinning " +
                "outdated dependency informational warning logging enabled backup allowed",
        )
        assertTrue("Score must be ≤ 100, was ${allSignals.score}", allSignals.score <= 100)
        assertEquals(100, allSignals.score)
    }

    @Test
    fun duplicateSignalInText_countedOnlyOnce() {
        val single = useCase("frida detected")
        val repeated = useCase("frida detected frida found again frida mentioned a third time")
        assertEquals(single.score, repeated.score)
        assertEquals(single.detectedIssues.size, repeated.detectedIssues.size)
    }

    // -- Detected issues --------------------------------------------------------------------

    @Test
    fun detectedIssues_containExpectedTitlesForMatchedSignals() {
        val result = useCase("frida detected\nhardcoded api key present in strings.xml")
        val titles = result.detectedIssues.map { it.title }
        assertTrue(titles.contains("Frida Framework Detected"))
        assertTrue(titles.contains("Hardcoded API Key Found"))
    }

    @Test
    fun detectedIssue_carriesCorrectSeverity() {
        val result = useCase("frida detected")
        val fridaIssue = result.detectedIssues.find { it.title == "Frida Framework Detected" }
        assertNotNull(fridaIssue)
        assertEquals(RiskSeverity.CRITICAL, fridaIssue!!.severity)
    }

    @Test
    fun lowSignalOnly_producesOneDetectedIssue() {
        val result = useCase("logging enabled in debug build")
        assertEquals(1, result.detectedIssues.size)
        assertEquals("Verbose Logging in Release", result.detectedIssues.first().title)
    }

    // -- Recommended fixes ------------------------------------------------------------------

    @Test
    fun recommendedFixes_presentForDetectedHighRisks() {
        val result = useCase("insecure storage detected\ncleartext traffic enabled")
        val fixTitles = result.recommendedFixes.map { it.title }
        assertTrue(fixTitles.any { "EncryptedSharedPreferences" in it || "encrypted" in it.lowercase() })
        assertTrue(fixTitles.any { "HTTPS" in it || "cleartext" in it.lowercase() })
    }

    @Test
    fun overlappingFixes_deduplicatedByTitle() {
        // frida, objection, and xposed all map to the same fix title
        val result = useCase("frida detected\nobjection framework\nxposed module found")
        val fixTitles = result.recommendedFixes.map { it.title }
        val antiTamperingCount = fixTitles.count { it.contains("anti-tampering", ignoreCase = true) }
        assertEquals(1, antiTamperingCount)
    }

    @Test
    fun noFix_whenOnlyInformationalFindingDetected() {
        val result = useCase("informational warning noted")
        assertTrue(result.recommendedFixes.isEmpty())
    }

    // -- Checklist --------------------------------------------------------------------------

    @Test
    fun emptyInput_producesFullChecklistAllPassing() {
        val result = useCase("")
        assertEquals(8, result.checklist.size)
        assertTrue(result.checklist.all { it.passed })
    }

    @Test
    fun cleanInput_allChecklistItemsPass() {
        val result = useCase("no security findings in this report")
        assertTrue(result.checklist.all { it.passed })
    }

    @Test
    fun sslPinningBypass_failsPinningChecklistItem() {
        val result = useCase("ssl pinning bypass found at runtime")
        val item = result.checklist.find { "pinning" in it.label.lowercase() }
        assertNotNull(item)
        assertFalse(item!!.passed)
    }

    @Test
    fun hardcodedSecrets_failsSecretsChecklistItem() {
        val result = useCase("hardcoded api key found in res/values/strings.xml")
        val item = result.checklist.find { "secret" in it.label.lowercase() }
        assertNotNull(item)
        assertFalse(item!!.passed)
    }

    @Test
    fun fridaDetected_failsAntiTamperingChecklistItem() {
        val result = useCase("frida server running on device")
        val item = result.checklist.find { "tamper" in it.label.lowercase() }
        assertNotNull(item)
        assertFalse(item!!.passed)
    }

    @Test
    fun checklistAlwaysHasEightItems() {
        listOf("", "frida", "logging enabled backup allowed outdated dependency").forEach { input ->
            val result = useCase(input)
            assertEquals("Checklist must always have 8 items for input: \"$input\"", 8, result.checklist.size)
        }
    }

    // -- Output ordering ----------------------------------------------------------------------
    // The Summary UI numbers recommended fixes by list position ("fix this first"), so the
    // engine's severity-first output order is a contract, not an implementation detail.

    @Test
    fun detectedIssues_emittedMostSevereFirst_regardlessOfTextOrder() {
        // Signals appear in the input in reverse severity order
        val result = useCase("backup allowed\nweak encryption\ninsecure storage\nfrida detected")

        val severities = result.detectedIssues.map { it.severity }
        assertEquals(
            listOf(RiskSeverity.CRITICAL, RiskSeverity.HIGH, RiskSeverity.MEDIUM, RiskSeverity.LOW),
            severities,
        )
    }

    @Test
    fun recommendedFixes_emittedInSeverityOrder_forPriorityDisplay() {
        val result = useCase("backup allowed\nweak encryption\ninsecure storage\nfrida detected")

        val fixTitles = result.recommendedFixes.map { it.title }
        assertEquals(
            listOf(
                "Add anti-tampering and runtime integrity checks",
                "Use Android EncryptedSharedPreferences or EncryptedFile",
                "Replace weak algorithms with AES-GCM or ChaCha20",
                "Disable or restrict Android backup",
            ),
            fixTitles,
        )
    }

    // -- Checklist precision ------------------------------------------------------------------

    @Test
    fun singleSignal_failsExactlyOneChecklistItem() {
        val result = useCase("insecure storage found in shared preferences")

        val failed = result.checklist.filter { !it.passed }
        assertEquals(1, failed.size)
        assertEquals("Encrypted data storage", failed.first().label)
    }

    @Test
    fun missingCertificatePinning_alsoFailsPinningChecklistItem() {
        // The pinning checklist item is driven by two distinct keywords;
        // "ssl pinning bypass" is tested above, this covers the second path
        val result = useCase("missing certificate pinning in the network layer")

        val item = result.checklist.find { "pinning" in it.label.lowercase() }
        assertNotNull(item)
        assertFalse(item!!.passed)
    }

    // -- Severity/score consistency -----------------------------------------------------------

    @Test
    fun severityAlwaysMatchesScoreTier() {
        listOf(
            "",
            "backup allowed",
            "exported activity\noutdated dependency",
            "insecure storage\ncleartext traffic enabled\nrooted device",
            "frida\nobjection\nxposed\nssl pinning bypass",
        ).forEach { input ->
            val result = useCase(input)
            assertEquals(
                "severity must match fromScore(${result.score}) for input: \"$input\"",
                RiskSeverity.fromScore(result.score),
                result.severity,
            )
        }
    }

    // -- Realistic report ---------------------------------------------------------------------

    @Test
    fun realisticMixedReport_producesExactExpectedScore() {
        // hardcoded api key (+30) + cleartext traffic enabled (+20)
        // + missing obfuscation (+10) + logging enabled (+5) = 65 → HIGH
        val report = """
            Static analysis of release build 2.4.1:
            - Found hardcoded API key in BuildConfig
            - cleartext traffic enabled via android:usesCleartextTraffic
            - R8 disabled, missing obfuscation of source
            - verbose logging enabled in production variant
        """.trimIndent()

        val result = useCase(report)

        assertEquals(65, result.score)
        assertEquals(RiskSeverity.HIGH, result.severity)
        assertEquals(4, result.detectedIssues.size)
        assertEquals(4, result.recommendedFixes.size)
    }

    // -- Case sensitivity -------------------------------------------------------------------

    @Test
    fun matchingIsCaseInsensitive() {
        val lower = useCase("insecure storage")
        val upper = useCase("INSECURE STORAGE")
        val mixed = useCase("Insecure Storage")
        assertEquals(lower.score, upper.score)
        assertEquals(lower.score, mixed.score)
        assertEquals(lower.detectedIssues.size, upper.detectedIssues.size)
    }

    // -- Boundary scores --------------------------------------------------------------------

    @Test
    fun scoreBoundary_79isHigh_80isCritical() {
        // Verify the fromScore boundary is correct for HIGH/CRITICAL
        assertEquals(RiskSeverity.HIGH, RiskSeverity.fromScore(79))
        assertEquals(RiskSeverity.CRITICAL, RiskSeverity.fromScore(80))
    }

    @Test
    fun scoreBoundary_19isInfo_20isLow() {
        assertEquals(RiskSeverity.INFO, RiskSeverity.fromScore(19))
        assertEquals(RiskSeverity.LOW, RiskSeverity.fromScore(20))
    }
}
