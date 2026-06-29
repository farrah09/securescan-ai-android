# SecureScan AI

An AI-powered Android security assistant that analyzes mobile security scan findings and delivers instant, structured risk assessments — entirely on-device.

> Portfolio project demonstrating Clean Architecture, multi-module Gradle, MVI, and Material 3 on Android.

---

## Features

- Paste raw security scan output and receive a structured analysis
- Risk score (0–100) with severity classification: Critical / High / Medium / Low / Info
- AI-style summary, detected issues list, and recommended fixes
- Persistent report history with Room database
- Dark-first Material 3 design with full light theme support

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | Clean Architecture + MVI |
| DI | Hilt |
| Database | Room |
| Preferences | DataStore |
| Async | Coroutines + Flow |
| Build | Gradle Version Catalog |

---

## Module Graph

```
         ┌──────────────────┐
         │       app        │
         └────────┬─────────┘
                  │
     ┌────────────┼─────────────────┐
     ▼            ▼                 ▼
feature:scan  feature:summary  feature:history  feature:settings
     │
     └──────────────────────────────┐
                                    ▼
                             core:domain
                                    │
                  ┌─────────────────┼──────────────────┐
                  ▼                 ▼                   ▼
             core:data         core:model        core:designsystem
                  │
          ┌───────┴────────┐
          ▼                ▼
    core:database    core:network (placeholder)
```

**Dependency rule:** dependencies only point inward. Feature modules never import each other. `core:model` and `core:domain` have zero Android dependencies.

---

## Getting Started

1. Clone the repo
2. Open in **Android Studio Ladybug** or later
3. Let Gradle sync complete (first sync downloads ~500 MB)
4. Run on an emulator or device running **API 26+**

```bash
git clone https://github.com/fabbas/securescan-ai-android.git
cd securescan-ai-android
./gradlew assembleDebug
```

---

## Project Status

| Commit | Status | Description |
|---|---|---|
| 1 — Scaffold | ✅ Done | Gradle setup, module structure, version catalog |
| 2 — Domain | ⬜ Planned | Domain models, use case interfaces |
| 3 — Data | ⬜ Planned | Room DB, repository, DataStore |
| 4 — Design System | ⬜ Planned | Material 3 theme, shared Composables |
| 5 — First Screen | ⬜ Planned | Scan screen, navigation, runnable milestone |

---

## Architecture

See [`docs/architecture.md`](docs/architecture.md) for a full layer diagram and data flow.  
See [`docs/decisions/`](docs/decisions/) for Architecture Decision Records.

---

## License

MIT
