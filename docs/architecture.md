# Architecture

SecureScan AI follows Clean Architecture organized into a multi-module Gradle project. Each layer has a single responsibility and dependencies only point inward.

---

## Layer Diagram

```
┌──────────────────────────────────────────────────────────┐
│                          app                             │
│          (Hilt wiring, NavHost, Application)             │
└───────────────────────┬──────────────────────────────────┘
                        │
       ┌────────────────┼──────────────────────┐
       ▼                ▼                      ▼
 feature:scan    feature:summary         feature:history
 feature:settings
 (MVI ViewModels + Compose screens)
       │
       └────────────────────────────────────────┐
                                                ▼
                                         core:domain
                                  (use cases, interfaces)
                                                │
                         ┌──────────────────────┤
                         ▼                      ▼
                     core:data              core:model
                (repo implementations)   (domain data classes)
                         │
              ┌──────────┴──────────┐
              ▼                     ▼
        core:database          core:network
          (Room)                (placeholder)

                    core:designsystem
              (theme, shared Composables — depended on by feature:*)
```

---

## Module Responsibilities

| Module | Plugin | Owns |
|---|---|---|
| `app` | `android.application` | `MainActivity`, `SecureScanApplication`, `NavHost`, Hilt app-level modules |
| `core:designsystem` | `android.library` + Compose | `SecureScanTheme`, color tokens, `RiskScoreBadge`, `SeverityChip`, shared Composables |
| `core:model` | `kotlin.jvm` | All domain-facing data classes: `ScanResult`, `Report`, `RiskLevel`, `DetectedIssue`, `RecommendedFix` |
| `core:domain` | `kotlin.jvm` | Use case interfaces and implementations: `AnalyzeScanUseCase`, `SaveReportUseCase`, `GetReportHistoryUseCase` |
| `core:data` | `android.library` | Repository implementations, DataStore (user preferences), Hilt `@Module` DI bindings |
| `core:database` | `android.library` | Room entities, DAOs, `ReportDatabase`, type converters |
| `core:network` | `android.library` | Placeholder — Retrofit/OkHttp client for future AI backend |
| `feature:scan` | `android.library` + Compose | Paste + analyze screen with MVI |
| `feature:summary` | `android.library` + Compose | Report detail screen with MVI |
| `feature:history` | `android.library` + Compose | Saved reports list screen with MVI |
| `feature:settings` | `android.library` + Compose | Theme toggle, preferences screen with MVI |

---

## MVI Pattern

Each feature defines three sealed contracts:

```kotlin
// What the UI renders — immutable snapshot
data class ScanState(
    val inputText: String = "",
    val isAnalyzing: Boolean = false,
    val result: ScanResult? = null,
    val error: String? = null
)

// User actions flowing into the ViewModel
sealed interface ScanIntent {
    data class UpdateInput(val text: String) : ScanIntent
    data object Analyze : ScanIntent
    data object ClearResult : ScanIntent
}

// One-shot side effects (navigation, snackbar)
sealed interface ScanEffect {
    data class NavigateToSummary(val reportId: Long) : ScanEffect
    data class ShowError(val message: String) : ScanEffect
}
```

ViewModel exposes `StateFlow<State>` and `SharedFlow<Effect>`, consuming `Intent` via a `Channel`.

---

## Risk Scoring (Local — on-device)

Analysis runs entirely on-device using weighted keyword matching against the pasted scan text.

| Score | Level | Color Token | Example Keywords |
|---|---|---|---|
| 80–100 | Critical | `riskCritical` | `hardcoded key`, `remote code execution`, `root access` |
| 60–79 | High | `riskHigh` | `sql injection`, `insecure storage`, `cleartext` |
| 40–59 | Medium | `riskMedium` | `weak cipher`, `deprecated api`, `exported activity` |
| 20–39 | Low | `riskLow` | `verbose logging`, `debug flag`, `unprotected broadcast` |
| 0–19 | Info | `riskInfo` | `certificate pinning missing`, `unused permission` |

---

## Data Flow — Scan Screen

```
User pastes text
      ↓
ScanIntent.Analyze
      ↓
ScanViewModel
      ↓
AnalyzeScanUseCase   ←── RiskEngine (pure Kotlin, on-device)
      ↓
ScanResult (score, level, summary, issues, fixes)
      ↓
SaveReportUseCase
      ↓
ReportRepositoryImpl → ReportDao → Room
      ↓
ScanState.Success → Compose UI renders result card
      ↓
ScanEffect.NavigateToSummary(reportId) → NavController
```

---

## Navigation

Navigation is owned entirely by the `app` module. Feature modules expose plain composable functions and receive navigation callbacks as parameters — they have no dependency on `navigation-compose`.

### Route map

| Route | Screen | Bottom tab? |
|---|---|---|
| `home` | `HomeScreen` (in `app`) | Yes |
| `scan` | `NewScanScreen` (`feature:scan`) | Yes |
| `history` | `HistoryScreen` (`feature:history`) | Yes |
| `settings` | `SettingsScreen` (`feature:settings`) | Yes |
| `summary/{reportId}` | `SummaryScreen` (`feature:summary`) | No — reached from Scan or History |

### Key decisions

- `HomeScreen` lives in `app/ui/home` (no `feature:home` module). Rationale: the home screen has no business logic today; extracting to a feature module is a one-step refactor when it does.
- The bottom `NavigationBar` is hidden when on the `summary/*` route so Summary feels like a focused detail screen.
- Screen transitions are a subtle `fadeIn + slideInVertically(5%)` defined at the `NavHost` level — no per-screen animation boilerplate.

---

## String Resources

All user-facing text lives in `res/values/strings.xml`. Hardcoded string literals in composables are a localization bug.

### Ownership rules

| String type | Lives in |
|---|---|
| Navigation tab labels | `app/res/values/strings.xml` |
| Home screen copy | `app/res/values/strings.xml` |
| Feature screen text, errors, labels | that feature module's `res/values/strings.xml` |
| Truly reusable design system strings | `core:designsystem/res/values/strings.xml` (rare — prefer passing strings as parameters) |

### What belongs in resources

- Screen titles, subtitles, body copy
- Button labels and action text
- Error and validation messages
- Content descriptions for interactive icons
- Empty state titles and subtitles
- Placeholder text

### What does NOT belong in resources

- Route IDs and navigation graph names
- Enum or constant values
- Log tags and debug strings
- Sample/demo data (e.g., `SAMPLE_REPORT`)
- Test input values

### Accessibility

- Interactive icons (icon-only buttons) **must** have a non-null `contentDescription` from string resources.
- Decorative icons alongside visible text labels use `contentDescription = null`.
- Error messages must describe what the user can do next, not just what went wrong.

---

## Future: AI Backend Integration

`core:network` is scaffolded as a placeholder. When AI backend integration is added:

1. Add Retrofit + OkHttp to `core:network`
2. Implement `AiScanApiService` in `core:network`
3. `core:data` calls the API service inside `AnalyzeScanUseCase` implementation
4. Fall back to local keyword scoring when the device is offline

Feature modules and domain layer require **zero changes**.
