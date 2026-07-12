# SecureScan AI — Design System

## Components

### `SecureScanCard`
`Card(containerColor = surfaceVariant, shape = MaterialTheme.shapes.medium)` — base surface for all content cards. Accepts a trailing `content` lambda; all internal padding is the caller's responsibility using `LocalSpacing.current.cardPadding`.

### `EmptyStateContent`
Centered column with an icon, title, and subtitle. Used for NoResult / error states.

### `SeverityBadge`
Pill-shaped `Surface` colored by `RiskLevel`. Two sizes: `large = true` (score hero) and `large = false` (issue cards). The badge text already carries the severity label so color is never the sole signal.

---

## Risk colors

Extended color tokens are accessed via `MaterialTheme.extendedColors`:

| Token | Light | Dark |
|---|---|---|
| `riskCritical` | `FF3B30` | `FF6B6B` |
| `riskHigh` | `FF6B35` | `FF9560` |
| `riskMedium` | `FFCC02` | `FFD740` |
| `riskLow` | `34C759` | `4CD964` |
| `riskInfo` | `64D2FF` | `5AC8FA` |

Container variants (`riskCriticalContainer`, etc.) are provided for badge backgrounds. Use `RiskLevel.indicatorColor()`, `containerColor()`, and `contentColor()` composable helpers — never access tokens directly in feature code.

---

## Spacing tokens

`LocalSpacing.current` provides:

| Name | Value |
|---|---|
| `xs` | 4 dp |
| `sm` | 8 dp |
| `md` | 16 dp |
| `lg` | 24 dp |
| `xl` | 32 dp |
| `screenPadding` | 20 dp |
| `cardPadding` | 16 dp |

---

## Animations

### Conventions

- Use `tween(durationMillis, easing = FastOutSlowInEasing)` for one-shot property animations.
- Use `animateIntAsState` / `animateFloatAsState` for value-driven animations (count-up, progress).
- Use `InfiniteTransition` only for persistent ambient animations (e.g., Critical severity pulse). Keep pulse subtle: scale 1f → 1.06f, 900 ms, `RepeatMode.Reverse`.
- Use `AnimatedVisibility(enter = fadeIn + slideInVertically { it / 6 })` for staggered card entrances — `slideInVertically` translates without affecting layout, so `LazyColumn` spacing stays stable.
- Stagger multi-section screens in phases (`var phase: Int`) driven by a single `LaunchedEffect(Unit)` with `delay()` between phases. This keeps state minimal and timing declarative.

### Expandable detail cards

- Toggle state: `rememberSaveable { mutableStateOf(false) }` inside the card — combined with a stable `LazyColumn` item key, expansion survives rotation and scrolling.
- Height change: `Modifier.animateContentSize(tween(220, FastOutSlowInEasing))` on the card's content container — no `AnimatedVisibility` needed for the extra text.
- Chevron: `Icons.Outlined.ExpandMore` rotated 0° → 180° via `animateFloatAsState` + `graphicsLayer { rotationZ }`. The chevron is decorative (`contentDescription = null`); the toggle action is announced through `clickable(onClickLabel = …)`.

### Score gauge (arc meter)

Drawn with `Canvas` + `drawArc` on a 200 dp bounding box:
- Start angle: **135°** (lower-left), sweep: **270°** clockwise → ends at 45° (lower-right)
- Stroke: 14 dp, `StrokeCap.Round`
- Background track: `outlineVariant`
- Progress arc: `riskLevel.indicatorColor()`, sweep = `270° × (score / 100f)`
- Animated via `animateFloatAsState(tween(1200))`
- Wrap gauge + overlaid text in `Box` and apply `clearAndSetSemantics { contentDescription = "Risk score X out of 100. Severity: Y." }` to give TalkBack one coherent description instead of fragmented numbers.

### Score count-up

```kotlin
var targetScore by remember(score) { mutableIntStateOf(0) }
LaunchedEffect(score) { targetScore = score }
val animatedScore by animateIntAsState(
    targetValue = targetScore,
    animationSpec = tween(1200, easing = FastOutSlowInEasing),
    label = "score_count_up",
)
```

`remember(score)` resets to 0 each time `score` changes, ensuring the count-up replays for each new result.

### Reduced motion

Compose Material 3 does not yet expose a system-level `reduceMotion` flag. For now, animations are always enabled. When the API stabilises, gate all `tween` durations and `InfiniteTransition` targets on the system accessibility preference.

---

## Accessibility

- All meaningful icons carry a `contentDescription`.
- Decorative icons pass `contentDescription = null`.
- Severity is communicated by badge text label, not color alone.
- Arc gauge uses `clearAndSetSemantics` to produce a single coherent TalkBack announcement.
