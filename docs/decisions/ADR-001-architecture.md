# ADR-001: Clean Architecture + Multi-Module + MVI

**Status:** Accepted
**Date:** 2026-06-29
**Context:** SecureScan AI — initial architecture selection

---

## Context

SecureScan AI is a portfolio Android project. The architecture must:

1. Clearly separate concerns across multiple screens
2. Keep business logic testable without Android runtime (no Robolectric)
3. Let features be developed and reviewed independently
4. Demonstrate patterns that recruiters and reviewers will recognize as production-grade

---

## Decision

Adopt **Clean Architecture** with a **multi-module Gradle structure** and **MVI** (Model-View-Intent) for presentation state management.

### Layer boundaries

```
Presentation  →  feature:*           (Compose + ViewModel)
Domain        →  core:domain         (use cases, interfaces — pure JVM)
Model         →  core:model          (data classes — pure JVM)
Data          →  core:data           (repository impls, DataStore)
Storage       →  core:database       (Room entities, DAOs)
Network       →  core:network        (placeholder — Retrofit future)
UI System     →  core:designsystem   (theme, shared Composables)
```

### Dependency rule

Dependencies only point inward: `feature:*` → `core:domain` → `core:model`. No layer may import a layer outside its boundary. `app` is the only module that may reach across all layers, strictly for DI wiring.

### Why MVI over MVVM + LiveData

| Concern | MVVM + LiveData | MVI + StateFlow |
|---|---|---|
| State representation | Multiple `LiveData` fields, can desync | Single `State` object, always consistent |
| Testability | Requires `InstantTaskExecutorRule` | Pure coroutine testing |
| Idiomatic Kotlin | Java-origin API | Kotlin-native |
| One-shot events | Fragile with `SingleLiveEvent` | `SharedFlow<Effect>` — correct semantics |

### Why KSP over KAPT

KSP runs ~2× faster than KAPT for annotation processing (Hilt, Room). It is the current recommended path for both libraries.

---

## Consequences

**Positive:**
- `core:domain` and `core:model` have zero Android dependencies — unit tests run on the JVM with no emulator
- Replacing the AI backend (local → remote) only touches `core:network` + `core:data`
- Each feature module compiles and tests independently

**Trade-offs:**
- More modules = longer initial Gradle sync (~30 s cold)
- MVI adds boilerplate per feature (State / Intent / Effect + sealed classes)
- KSP requires Kotlin 1.9+ — not a real constraint but worth noting for future contributors

---

## Alternatives Rejected

| Alternative | Reason Rejected |
|---|---|
| Single-module MVVM | Does not demonstrate modular architecture skill |
| Feature flags + dynamic delivery | Over-engineered for a portfolio app |
| Jetpack ViewModel + SavedStateHandle only | Doesn't showcase clean layer separation |
| Real API from commit 1 | Couples transport to domain before models are stable |
