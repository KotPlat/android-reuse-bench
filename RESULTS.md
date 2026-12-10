# Results

Raw numbers only. How each one is measured is in [SPEC.md](SPEC.md).

> **Status:** both tracks have had their fan review (below), and every
> number here is measured after it. Measurements still missing are listed
> at the end.

## Setup

- Date: 2026-12-09
- Kotlin 2.4.21, AGP 9.3.3, KSP 2.3.15, Hilt 2.61, Gradle 9.6.0
- AndroidX: activity 1.12.4, appcompat 1.8.0, fragment 1.9.1,
  lifecycle 2.10.0, core 1.17.0, core-splashscreen 1.2.0; Material 1.14.0
- Smoke test: each version launched on an Android emulator (emulator-5554),
  Home -> Transfer (with the Fragment), no crashes.

## M1. Boilerplate

Kotlin code lines from `cloc` (blank and comment lines excluded; import lines
**are** counted). "Reuse code" is each version's `reuse/` folder; "App shell"
is the Application, Activity and nav files at the module root. Rerun with
`scripts/m1-boilerplate.sh views` or `compose`.

Measured after the fan reviews (see "Reviews" below).

### View track

| Module | Reuse code | App shell | ViewModels | Screens | Median screen | Total |
|---|---|---|---|---|---|---|
| a-base-class | 104 | 5 | 0 | 166 | 25.5 | 275 |
| b-extensions | 61 | 5 | 0 | 183 | 29.5 | 249 |
| c-composition | 88 | 11 | 0 | 224 | 38 | 323 |
| d-mixins | 73 | 5 | 0 | 218 | 39 | 296 |

### Compose track

| Module | Reuse code | App shell | ViewModels | Screens | Median screen | Total |
|---|---|---|---|---|---|---|
| a-templates | 122 | 51 | 105 | 105 | 20 | 383 |
| b-extensions | 52 | 51 | 132 | 179 | 40.5 | 414 |
| c-composition | 86 | 60 | 109 | 177 | 39.5 | 432 |
| d-mixins | 82 | 51 | 122 | 188 | 43 | 443 |

## M4. Compatibility (so far)

| Finding | Approach | Result |
|---|---|---|
| [001](findings/001-hilt-rejects-final-oncreate.md) | A | Hilt refuses a `final onCreate` in a base Activity. A keeps `onCreate` open. |
| [002](findings/002-by-delegation-cannot-use-the-activity.md) | C | `by` interface delegation cannot pass the Activity to its delegate. C uses properties and lifecycle observers instead. |
| [003](findings/003-by-delegation-works-in-viewmodels.md) | C (Compose) | `by` delegation works in ViewModels, where the delegate needs nothing from its owner. |
| [004](findings/004-mixin-state-must-be-public.md) | D (Compose) | Interface members can't be `protected`, `internal` or abstract `private`, so mixin state is public. |
| [005](findings/005-compose-mixins-need-screen-objects.md) | D (Compose) | Composables are functions, so mixins reach the UI only if each screen becomes an object. It compiles; it is uncommon. |

## Reviews

Each View version was reviewed by a separate agent told to argue for that
approach ("would a fan write it this way?"). Changes applied:

- A: Splash left out of the template (it inflated an unused layout);
  `renderError(message?)` hook owns the whole error UI.
- B: Fragment binds in `onViewCreated` as a local; no field to clear.
- C: Fragment delegate fixed (bound again after the view lifecycle ended;
  missed cleanup if the Fragment never reached STARTED); Transfer collects
  two flows with one `repeatOnLifecycle`, per the `flowWithLifecycle` KDoc.
- D: `CollectsViewState` declares `getViewLifecycleOwner()`.
- All: `jvmDefault = NO_COMPATIBILITY` in every module; shared ViewModels
  gained `errorShown()` so a Snackbar error is not shown again after
  rotation.

### Compose track

Each Compose version had the same kind of review. Changes applied:

- All four: the error Snackbar is shown first, then `errorShown()` clears
  it. The old order cleared the error first, which removed the
  `LaunchedEffect` from the composition and cancelled `showSnackbar`, so the
  Snackbar was gone after about a frame (material3 `SnackbarHost.kt` clears
  `currentSnackbarData` in a `finally`; order as in
  developer.android.com/topic/architecture/ui-layer/events). Found by three
  reviewers independently from source; not yet seen on a device (M3).
- All four: the loading helpers rethrow `CancellationException` instead of
  catching it with `runCatching`
  (developer.android.com/kotlin/coroutines/coroutines-best-practices).
- A, B, C, D: shared effect helpers read their callbacks through
  `rememberUpdatedState`.
- B: helpers renamed `EventsEffect` and `ErrorEffect` (Compose API
  guidelines: composables are named as nouns); `LoadingIndicator` takes a
  `modifier`.
- C and D: data is written inside the loading call, so the screen never
  shows "not loading, no error, no data" between the two writes.
- D: the reviewer called the UI side a straw man (every screen copied its
  loading, error and event code). Screens are now objects implementing UI
  mixins `ShowsStatus` and `CollectsEvents` (finding 005).
  `analyticsName` is a getter, and `events` is created once.

## Not measured yet

M2 cost of change, M3 safety, the rest of M4, M5
testability, M6 build cost, M7 runtime.
