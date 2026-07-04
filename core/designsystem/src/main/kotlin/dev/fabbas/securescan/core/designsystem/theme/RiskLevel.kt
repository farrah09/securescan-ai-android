package dev.fabbas.securescan.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * UI-layer representation of risk severity. Lives in the design system so that
 * components can be built and previewed independently of core:model.
 *
 * Feature modules map domain RiskLevel → this type before passing to components.
 */
enum class RiskLevel {
    CRITICAL, HIGH, MEDIUM, LOW, INFO;

    val label: String
        get() = when (this) {
            CRITICAL -> "Critical"
            HIGH -> "High"
            MEDIUM -> "Medium"
            LOW -> "Low"
            INFO -> "Info"
        }

    val scoreRange: IntRange
        get() = when (this) {
            CRITICAL -> 80..100
            HIGH -> 60..79
            MEDIUM -> 40..59
            LOW -> 20..39
            INFO -> 0..19
        }
}

@Composable
fun RiskLevel.indicatorColor(): Color {
    val ext = MaterialTheme.extendedColors
    return when (this) {
        RiskLevel.CRITICAL -> ext.riskCritical
        RiskLevel.HIGH -> ext.riskHigh
        RiskLevel.MEDIUM -> ext.riskMedium
        RiskLevel.LOW -> ext.riskLow
        RiskLevel.INFO -> ext.riskInfo
    }
}

@Composable
fun RiskLevel.containerColor(): Color {
    val ext = MaterialTheme.extendedColors
    return when (this) {
        RiskLevel.CRITICAL -> ext.riskCriticalContainer
        RiskLevel.HIGH -> ext.riskHighContainer
        RiskLevel.MEDIUM -> ext.riskMediumContainer
        RiskLevel.LOW -> ext.riskLowContainer
        RiskLevel.INFO -> ext.riskInfoContainer
    }
}

@Composable
fun RiskLevel.contentColor(): Color {
    val ext = MaterialTheme.extendedColors
    return when (this) {
        RiskLevel.CRITICAL -> ext.onRiskCritical
        RiskLevel.HIGH -> ext.onRiskHigh
        RiskLevel.MEDIUM -> ext.onRiskMedium
        RiskLevel.LOW -> ext.onRiskLow
        RiskLevel.INFO -> ext.onRiskInfo
    }
}
