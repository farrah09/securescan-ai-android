# SecureScan AI — Testing Strategy

All tests are fast JVM unit tests (JUnit 4 + kotlinx-coroutines-test). No emulator,
no Robolectric, no mocking framework — the domain layer is pure Kotlin and the
ViewModels take their dependencies by constructor, so real objects are used throughout.

## What is covered

### `core:domain` — `AnalyzeScanTextUseCaseTest`

The scoring engine's public contract:

- **Input handling** — empty, blank, and signal-free text return score 0 / INFO.
- **Severity tiers** — inputs that land in each tier (LOW, MEDIUM, HIGH, CRITICAL)
  plus the exact `fromScore` boundaries (19/20, 79/80).
- **Score arithmetic** — multiple findings accumulate, duplicates count once,
  and the score is capped at 100 even when every signal matches.
- **Output ordering** — detected issues *and* recommended fixes are emitted
  most-severe-first regardless of where signals appear in the input text. This is
  a contract, not an implementation detail: the Summary UI numbers fixes by list
  position ("fix this first").
- **Detected issues / fixes** — expected titles and severities per signal;
  overlapping fixes (frida/objection/xposed) deduplicate to one entry;
  informational findings produce no fix.
- **Checklist** — always 8 items; a single signal fails exactly its one item;
  both keywords that drive the pinning item are exercised.
- **Realistic input** — a mixed-severity report asserts exact score arithmetic
  (30 + 20 + 10 + 5 = 65 → HIGH).

### `feature:scan` — `ScanInputValidatorTest`, `NewScanViewModelTest`

The MVI input state machine:

- Validator boundaries (empty, blank, exactly-minimum, one-below, whitespace padding).
- Valid input triggers analysis, writes the result to `ScanResultStore`, and emits
  the navigate-to-summary effect.
- Invalid input never triggers analysis or touches the store, and surfaces the
  right error (`EmptyInput` / `TooShort`).
- The stored result is byte-for-byte the engine's output for the same input —
  the store is the seam the Summary feature reads from.
- A second analysis overwrites the previous result.

### `feature:summary` — `SummaryViewModelTest`

The summary state mapping:

- Stored result → `Success`; no stored result (or cleared store) → `NoResult`
  (rendered as the empty state screen).
- Detected issues are re-sorted critical-first defensively; recommended fix order
  is preserved because priority numbers derive from position.
- A clean report produces `Success` with empty issue/fix sections and an
  all-passing checklist.
- A realistic mixed report flows through the real use case and store into a
  complete summary state (score, severity, section contents, checklist counts).

## Integration seams

`feature:scan` and `feature:summary` do not depend on each other; they communicate
through `ScanResultStore` in `core:domain`. The scan-side tests assert what goes
*into* the store and the summary-side tests assert what comes *out*, using the real
use case on both sides — together they cover the scan → summary flow without a
cross-feature test module.

## What is deliberately not covered

- **Compose UI rendering** — cards, badges, and the score gauge have no unit tests.
  Screenshot/UI tests may come later; for now the composables contain no logic
  beyond direct rendering of state.
- **Animations** — entrance stagger, score count-up, and expand/collapse are
  verified manually on device. Animation timing tests are fragile and would test
  the framework, not the app.
- **Analyzer failure paths** — the scoring engine is a pure local function and
  cannot fail. Error-path tests become relevant when a real AI/network backend
  replaces it.

## Running the tests

```
./gradlew :core:domain:test :feature:scan:testDebugUnitTest :feature:summary:testDebugUnitTest
```
