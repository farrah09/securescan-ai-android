package dev.fabbas.securescan.feature.scan

data class ScanInputState(
    val input: String = "",
    val phase: Phase = Phase.Empty,
    val error: ScanInputError? = null,
) {
    enum class Phase { Empty, Editing, Valid, Invalid }
}

sealed interface ScanInputError {
    data object EmptyInput : ScanInputError
    data class TooShort(val current: Int, val minimum: Int) : ScanInputError
}
