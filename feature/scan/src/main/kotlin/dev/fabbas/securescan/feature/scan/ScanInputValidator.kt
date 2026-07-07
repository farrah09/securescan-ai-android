package dev.fabbas.securescan.feature.scan

internal object ScanInputValidator {
    const val MIN_CHARS = 50

    fun validate(input: String): ScanInputError? = when {
        input.isBlank() -> ScanInputError.EmptyInput
        input.trim().length < MIN_CHARS -> ScanInputError.TooShort(
            current = input.trim().length,
            minimum = MIN_CHARS,
        )
        else -> null
    }
}

internal const val SAMPLE_REPORT = """[MobSF Static Analysis]
Package: com.example.vulnerableapp v2.1.0
Risk Score: 78/100  |  Grade: C

[CRITICAL] Hardcoded AWS Secret Key
  File: res/values/strings.xml:12
  CWE-798: Hard-coded credentials exposed in string resources.

[HIGH] Insecure Data Storage
  File: UserPrefs.kt:47
  CWE-312: Sensitive tokens stored in SharedPreferences without encryption.

[HIGH] Exported Activity Without Permission
  File: AndroidManifest.xml:34
  CWE-926: DeepLinkActivity exported with no permission check.

[MEDIUM] Weak Cryptographic Algorithm
  File: CryptoUtils.kt:18
  CWE-327: DES/ECB mode used — replace with AES-GCM.

[LOW] Debug Flag Enabled in Release
  File: AndroidManifest.xml:6
  CWE-215: android:debuggable=true should not ship to production."""
