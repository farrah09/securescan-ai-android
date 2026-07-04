package dev.fabbas.securescan.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ── Brand ─────────────────────────────────────────────────────────────────────
val SecureTeal = Color(0xFF00D4AA)
val SecureTealDark = Color(0xFF007A65)
val SecureTealContainer = Color(0xFF003D31)
val OnSecureTeal = Color(0xFF00251E)

// ── Dark surface palette ───────────────────────────────────────────────────────
val BackgroundDark = Color(0xFF0A0E1A)
val SurfaceDark = Color(0xFF141824)
val SurfaceVariantDark = Color(0xFF1E2333)
val OnBackgroundDark = Color(0xFFE2E5ED)
val OnSurfaceDark = Color(0xFFE2E5ED)
val OnSurfaceVariantDark = Color(0xFFAAB0BD)
val OutlineDark = Color(0xFF3A4055)
val OutlineVariantDark = Color(0xFF2A2F42)

// ── Light surface palette ──────────────────────────────────────────────────────
val BackgroundLight = Color(0xFFF5F7FA)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFEDF1F7)
val OnBackgroundLight = Color(0xFF0D1117)
val OnSurfaceLight = Color(0xFF0D1117)
val OnSurfaceVariantLight = Color(0xFF4A5568)
val OutlineLight = Color(0xFFCDD5E0)
val OutlineVariantLight = Color(0xFFD8E0EC)

// ── Risk semantic colors (same hue in both themes; container adapts) ───────────
val RiskCritical = Color(0xFFFF3B30)
val RiskHigh = Color(0xFFFF6B35)
val RiskMedium = Color(0xFFFFCC02)
val RiskLow = Color(0xFF34C759)
val RiskInfo = Color(0xFF64D2FF)

// ── Semantic ──────────────────────────────────────────────────────────────────
val Success = Color(0xFF34C759)
val Warning = Color(0xFFFFCC02)

// ── Extended color set (risk + semantic tokens beyond Material 3 scheme) ───────

@Immutable
data class SecureScanExtendedColors(
    val riskCritical: Color,
    val riskCriticalContainer: Color,
    val onRiskCritical: Color,
    val riskHigh: Color,
    val riskHighContainer: Color,
    val onRiskHigh: Color,
    val riskMedium: Color,
    val riskMediumContainer: Color,
    val onRiskMedium: Color,
    val riskLow: Color,
    val riskLowContainer: Color,
    val onRiskLow: Color,
    val riskInfo: Color,
    val riskInfoContainer: Color,
    val onRiskInfo: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
)

val DarkExtendedColors = SecureScanExtendedColors(
    riskCritical = RiskCritical,
    riskCriticalContainer = Color(0xFF3D0A08),
    onRiskCritical = Color(0xFFFFFFFF),
    riskHigh = RiskHigh,
    riskHighContainer = Color(0xFF3D1A08),
    onRiskHigh = Color(0xFFFFFFFF),
    riskMedium = RiskMedium,
    riskMediumContainer = Color(0xFF3A2D00),
    onRiskMedium = Color(0xFF1A1400),
    riskLow = RiskLow,
    riskLowContainer = Color(0xFF082B14),
    onRiskLow = Color(0xFFE8FFF0),
    riskInfo = RiskInfo,
    riskInfoContainer = Color(0xFF003A4D),
    onRiskInfo = Color(0xFFE0F7FF),
    success = Success,
    successContainer = Color(0xFF082B14),
    warning = Warning,
    warningContainer = Color(0xFF3A2D00),
)

val LightExtendedColors = SecureScanExtendedColors(
    riskCritical = Color(0xFFCC1F16),
    riskCriticalContainer = Color(0xFFFFE5E3),
    onRiskCritical = Color(0xFFFFFFFF),
    riskHigh = Color(0xFFCC4A1A),
    riskHighContainer = Color(0xFFFFECE5),
    onRiskHigh = Color(0xFFFFFFFF),
    riskMedium = Color(0xFFB38600),
    riskMediumContainer = Color(0xFFFFF3C0),
    onRiskMedium = Color(0xFF3A2D00),
    riskLow = Color(0xFF1A8A3C),
    riskLowContainer = Color(0xFFD0F5DC),
    onRiskLow = Color(0xFF002210),
    riskInfo = Color(0xFF0088B3),
    riskInfoContainer = Color(0xFFD0F4FF),
    onRiskInfo = Color(0xFF001F2A),
    success = Color(0xFF1A8A3C),
    successContainer = Color(0xFFD0F5DC),
    warning = Color(0xFFB38600),
    warningContainer = Color(0xFFFFF3C0),
)

val LocalExtendedColors = staticCompositionLocalOf { DarkExtendedColors }

// ── Material 3 color schemes ──────────────────────────────────────────────────

val SecureScanDarkColorScheme = darkColorScheme(
    primary = SecureTeal,
    onPrimary = OnSecureTeal,
    primaryContainer = SecureTealContainer,
    onPrimaryContainer = SecureTeal,
    secondary = Color(0xFF4ECDC4),
    onSecondary = Color(0xFF003733),
    secondaryContainer = Color(0xFF00504A),
    onSecondaryContainer = Color(0xFFB2EFEB),
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = RiskCritical,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF3D0A08),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
    surfaceTint = SecureTeal,
)

val SecureScanLightColorScheme = lightColorScheme(
    primary = SecureTealDark,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB2F5E4),
    onPrimaryContainer = Color(0xFF00251E),
    secondary = Color(0xFF006A5E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFB2EFEB),
    onSecondaryContainer = Color(0xFF00201C),
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color(0xFF000000),
    surfaceTint = SecureTealDark,
)
