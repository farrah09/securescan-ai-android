package dev.fabbas.securescan.core.model

enum class RiskSeverity {
    CRITICAL, HIGH, MEDIUM, LOW, INFO;

    val label: String get() = name.lowercase().replaceFirstChar { it.uppercase() }

    val scoreRange: IntRange
        get() = when (this) {
            CRITICAL -> 80..100
            HIGH     -> 60..79
            MEDIUM   -> 40..59
            LOW      -> 20..39
            INFO     ->  0..19
        }

    companion object {
        fun fromScore(score: Int): RiskSeverity = when {
            score >= 80 -> CRITICAL
            score >= 60 -> HIGH
            score >= 40 -> MEDIUM
            score >= 20 -> LOW
            else        -> INFO
        }
    }
}
