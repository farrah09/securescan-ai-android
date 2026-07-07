package dev.fabbas.securescan.feature.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanInputValidatorTest {

    @Test
    fun `empty string returns EmptyInput error`() {
        assertTrue(ScanInputValidator.validate("") is ScanInputError.EmptyInput)
    }

    @Test
    fun `blank string with whitespace returns EmptyInput error`() {
        assertTrue(ScanInputValidator.validate("   ") is ScanInputError.EmptyInput)
        assertTrue(ScanInputValidator.validate("\n\t") is ScanInputError.EmptyInput)
    }

    @Test
    fun `short input returns TooShort with correct counts`() {
        val result = ScanInputValidator.validate("short")
        assertTrue(result is ScanInputError.TooShort)
        result as ScanInputError.TooShort
        assertEquals(5, result.current)
        assertEquals(ScanInputValidator.MIN_CHARS, result.minimum)
    }

    @Test
    fun `input at exactly minimum length is valid`() {
        val input = "a".repeat(ScanInputValidator.MIN_CHARS)
        assertNull(ScanInputValidator.validate(input))
    }

    @Test
    fun `input above minimum length is valid`() {
        val input = "a".repeat(ScanInputValidator.MIN_CHARS + 100)
        assertNull(ScanInputValidator.validate(input))
    }

    @Test
    fun `input one char below minimum returns TooShort`() {
        val input = "a".repeat(ScanInputValidator.MIN_CHARS - 1)
        assertNotNull(ScanInputValidator.validate(input))
        assertTrue(ScanInputValidator.validate(input) is ScanInputError.TooShort)
    }

    @Test
    fun `whitespace padding does not count toward minimum`() {
        // 10 real chars padded with spaces — still too short
        val padded = "  " + "a".repeat(10) + "  "
        val result = ScanInputValidator.validate(padded)
        assertTrue(result is ScanInputError.TooShort)
        result as ScanInputError.TooShort
        assertEquals(10, result.current)
    }

    @Test
    fun `sample report passes validation`() {
        assertNull(ScanInputValidator.validate(SAMPLE_REPORT))
    }
}
