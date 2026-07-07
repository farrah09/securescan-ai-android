package dev.fabbas.securescan.core.domain

import dev.fabbas.securescan.core.model.DetectedIssue
import dev.fabbas.securescan.core.model.RecommendedFix
import dev.fabbas.securescan.core.model.RiskSeverity
import dev.fabbas.securescan.core.model.ScanAnalysisResult
import dev.fabbas.securescan.core.model.SecurityChecklistItem

class AnalyzeScanTextUseCase {

    operator fun invoke(text: String): ScanAnalysisResult {
        if (text.isBlank()) return buildResult(emptyList())
        val normalized = text.lowercase()
        val matched = SIGNALS.filter { normalized.contains(it.keyword) }
        return buildResult(matched)
    }

    private fun buildResult(matched: List<SignalRule>): ScanAnalysisResult {
        val score = minOf(100, matched.sumOf { it.weight })
        val matchedKeywords = matched.map { it.keyword }.toSet()
        return ScanAnalysisResult(
            score = score,
            severity = RiskSeverity.fromScore(score),
            detectedIssues = matched.map { it.toDetectedIssue() },
            recommendedFixes = matched.mapNotNull { it.fix }.distinctBy { it.title },
            checklist = buildChecklist(matchedKeywords),
        )
    }

    private fun buildChecklist(matched: Set<String>): List<SecurityChecklistItem> = listOf(
        SecurityChecklistItem(
            label = "SSL/TLS certificate pinning",
            passed = "ssl pinning bypass" !in matched && "missing certificate pinning" !in matched,
        ),
        SecurityChecklistItem(
            label = "No hardcoded secrets",
            passed = "hardcoded api key" !in matched && "hardcoded token" !in matched,
        ),
        SecurityChecklistItem(
            label = "Encrypted data storage",
            passed = "insecure storage" !in matched,
        ),
        SecurityChecklistItem(
            label = "HTTPS-only traffic",
            passed = "cleartext traffic enabled" !in matched,
        ),
        SecurityChecklistItem(
            label = "Code obfuscation enabled",
            passed = "missing obfuscation" !in matched,
        ),
        SecurityChecklistItem(
            label = "Debug flag disabled in release",
            passed = "debuggable true" !in matched,
        ),
        SecurityChecklistItem(
            label = "Logging disabled in release",
            passed = "logging enabled" !in matched,
        ),
        SecurityChecklistItem(
            label = "Anti-tampering measures present",
            passed = listOf("frida", "objection", "xposed", "rooted device").none { it in matched },
        ),
    )

    private data class SignalRule(
        val keyword: String,
        val title: String,
        val description: String,
        val severity: RiskSeverity,
        val weight: Int,
        val fix: RecommendedFix?,
    ) {
        fun toDetectedIssue() = DetectedIssue(title, description, severity)
    }

    private companion object {
        val SIGNALS = listOf(
            // CRITICAL (+30) ----------------------------------------------------------------
            SignalRule(
                keyword = "frida",
                title = "Frida Framework Detected",
                description = "Frida dynamic instrumentation toolkit reference found. Indicates active reverse engineering or runtime hooking.",
                severity = RiskSeverity.CRITICAL,
                weight = 30,
                fix = RecommendedFix(
                    title = "Add anti-tampering and runtime integrity checks",
                    description = "Detect Frida, Xposed, and similar hooking frameworks at runtime and halt execution on compromised devices.",
                ),
            ),
            SignalRule(
                keyword = "objection",
                title = "Objection Framework Detected",
                description = "Objection runtime mobile exploration toolkit reference found. Used to bypass security controls interactively.",
                severity = RiskSeverity.CRITICAL,
                weight = 30,
                fix = RecommendedFix(
                    title = "Add anti-tampering and runtime integrity checks",
                    description = "Detect Frida, Xposed, and similar hooking frameworks at runtime and halt execution on compromised devices.",
                ),
            ),
            SignalRule(
                keyword = "xposed",
                title = "Xposed Framework Detected",
                description = "Xposed module framework detected. Enables hook-based manipulation of app behavior at runtime.",
                severity = RiskSeverity.CRITICAL,
                weight = 30,
                fix = RecommendedFix(
                    title = "Add anti-tampering and runtime integrity checks",
                    description = "Detect Frida, Xposed, and similar hooking frameworks at runtime and halt execution on compromised devices.",
                ),
            ),
            SignalRule(
                keyword = "ssl pinning bypass",
                title = "SSL Pinning Bypass Detected",
                description = "Certificate pinning controls have been overridden at runtime. TLS traffic is now observable via a proxy.",
                severity = RiskSeverity.CRITICAL,
                weight = 30,
                fix = RecommendedFix(
                    title = "Implement or restore SSL/TLS certificate pinning",
                    description = "Pin the server's certificate or its public key and verify on every connection. Consider OkHttp's CertificatePinner.",
                ),
            ),
            SignalRule(
                keyword = "hardcoded api key",
                title = "Hardcoded API Key Found",
                description = "API key embedded directly in source code or resources. A credential extracted from the APK is immediately usable by an attacker.",
                severity = RiskSeverity.CRITICAL,
                weight = 30,
                fix = RecommendedFix(
                    title = "Remove hardcoded secrets from source",
                    description = "Store credentials server-side or in Android Keystore. Rotate any exposed keys immediately.",
                ),
            ),
            SignalRule(
                keyword = "hardcoded token",
                title = "Hardcoded Token Found",
                description = "Authentication or API token embedded in source or resources. Exposed in the APK and trivially extractable.",
                severity = RiskSeverity.CRITICAL,
                weight = 30,
                fix = RecommendedFix(
                    title = "Remove hardcoded secrets from source",
                    description = "Store credentials server-side or in Android Keystore. Rotate any exposed keys immediately.",
                ),
            ),
            // HIGH (+20) --------------------------------------------------------------------
            SignalRule(
                keyword = "rooted device",
                title = "Root Detection Bypass",
                description = "Device root state bypassed or root detection absent. Rooted devices allow direct memory access and security control bypass.",
                severity = RiskSeverity.HIGH,
                weight = 20,
                fix = RecommendedFix(
                    title = "Add root and tamper detection",
                    description = "Check for root indicators (su binary, Magisk, SuperUser APK) and restrict sensitive functionality on compromised devices.",
                ),
            ),
            SignalRule(
                keyword = "insecure storage",
                title = "Insecure Data Storage",
                description = "Sensitive data stored without encryption — plaintext SharedPreferences, external storage, or unprotected SQLite.",
                severity = RiskSeverity.HIGH,
                weight = 20,
                fix = RecommendedFix(
                    title = "Use Android EncryptedSharedPreferences or EncryptedFile",
                    description = "Store sensitive data using the Jetpack Security library backed by Android Keystore. Never write credentials to plain SharedPreferences.",
                ),
            ),
            SignalRule(
                keyword = "cleartext traffic enabled",
                title = "Cleartext Traffic Permitted",
                description = "android:usesCleartextTraffic=true or Network Security Config allows HTTP. Data transmitted in plaintext is trivially intercepted.",
                severity = RiskSeverity.HIGH,
                weight = 20,
                fix = RecommendedFix(
                    title = "Enforce HTTPS-only traffic",
                    description = "Set android:usesCleartextTraffic=false in the manifest and enforce it in Network Security Config.",
                ),
            ),
            // MEDIUM (+10) ------------------------------------------------------------------
            SignalRule(
                keyword = "debuggable true",
                title = "Debug Flag Enabled in Release",
                description = "android:debuggable=true ships to production. Allows ADB debugging, memory inspection, and JS console access.",
                severity = RiskSeverity.MEDIUM,
                weight = 10,
                fix = RecommendedFix(
                    title = "Disable debug flag in release builds",
                    description = "Remove android:debuggable=true from the manifest. Gradle's release build type disables it automatically — verify your release variant.",
                ),
            ),
            SignalRule(
                keyword = "missing obfuscation",
                title = "Code Obfuscation Missing",
                description = "ProGuard/R8 not applied. Source code is readable after decompilation, exposing business logic and internal APIs.",
                severity = RiskSeverity.MEDIUM,
                weight = 10,
                fix = RecommendedFix(
                    title = "Enable R8/ProGuard shrinking and obfuscation",
                    description = "Set minifyEnabled=true in the release build type and maintain proguard-rules.pro to handle third-party library exceptions.",
                ),
            ),
            SignalRule(
                keyword = "weak encryption",
                title = "Weak Encryption Algorithm",
                description = "Deprecated or broken algorithm detected (DES, ECB mode, MD5 or SHA1 for password hashing).",
                severity = RiskSeverity.MEDIUM,
                weight = 10,
                fix = RecommendedFix(
                    title = "Replace weak algorithms with AES-GCM or ChaCha20",
                    description = "Use AES-256-GCM for symmetric encryption and Argon2id or bcrypt for password hashing. Avoid ECB mode entirely.",
                ),
            ),
            SignalRule(
                keyword = "exported activity",
                title = "Exported Activity Without Permission",
                description = "Activity accessible to external apps with no android:permission declaration. Any app on the device can invoke it.",
                severity = RiskSeverity.MEDIUM,
                weight = 10,
                fix = RecommendedFix(
                    title = "Restrict exported components with explicit permissions",
                    description = "Add android:permission or set android:exported=false for components that should not be reachable by other apps.",
                ),
            ),
            SignalRule(
                keyword = "missing certificate pinning",
                title = "Certificate Pinning Absent",
                description = "No certificate or public key pinning configured. App trusts any certificate chaining to a system root CA.",
                severity = RiskSeverity.MEDIUM,
                weight = 10,
                fix = RecommendedFix(
                    title = "Implement SSL/TLS certificate pinning",
                    description = "Use OkHttp's CertificatePinner or a Network Security Config pin-set. Pin the leaf certificate or the CA public key.",
                ),
            ),
            SignalRule(
                keyword = "outdated dependency",
                title = "Outdated Dependency",
                description = "A library version with known CVEs is referenced in the build configuration.",
                severity = RiskSeverity.MEDIUM,
                weight = 10,
                fix = RecommendedFix(
                    title = "Update dependencies to their latest stable versions",
                    description = "Run a dependency audit and resolve known CVEs. Consider Dependabot or Renovate for automated version tracking.",
                ),
            ),
            // LOW (+5) ----------------------------------------------------------------------
            SignalRule(
                keyword = "informational warning",
                title = "Informational Finding",
                description = "A non-critical observation that does not represent an immediate risk but is worth tracking.",
                severity = RiskSeverity.LOW,
                weight = 5,
                fix = null,
            ),
            SignalRule(
                keyword = "logging enabled",
                title = "Verbose Logging in Release",
                description = "Logging calls active in the release build. Logcat output may expose sensitive user data or internal state.",
                severity = RiskSeverity.LOW,
                weight = 5,
                fix = RecommendedFix(
                    title = "Disable verbose logging in release builds",
                    description = "Use a logging facade (e.g. Timber) and plant a no-op or crash-only tree in release. Strip Log.d/v calls with ProGuard rules.",
                ),
            ),
            SignalRule(
                keyword = "backup allowed",
                title = "Android Backup Enabled",
                description = "android:allowBackup=true allows data extraction via adb backup or cloud backup without user awareness.",
                severity = RiskSeverity.LOW,
                weight = 5,
                fix = RecommendedFix(
                    title = "Disable or restrict Android backup",
                    description = "Set android:allowBackup=false or define backup rules (fullBackupContent / dataExtractionRules) that exclude sensitive files.",
                ),
            ),
        )
    }
}
