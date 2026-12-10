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

## M2. Cost of change (View track)

Branch `m2/views`, one commit per change request on top of `bf11539` (the
shared pieces: Receipt model, `ReceiptsViewModel`, layouts, `screenReady` in
`Analytics`). Counted with `git diff --numstat` per module. "Code lines"
leaves out `import` lines. Every commit builds all four apps.

| Change | Module | Files | Lines (+/−) | Code lines (+/−) | Screens touched |
|---|---|---|---|---|---|
| 1. New Receipts screen (`f3bf2d7`) | a-base-class | 3 | +32 −0 | +24 −0 | 2 (new + Home button) |
| | b-extensions | 3 | +37 −0 | +26 −0 | 2 |
| | c-composition | 3 | +44 −0 | +31 −0 | 2 |
| | d-mixins | 3 | +42 −0 | +30 −0 | 2 |
| 2. "Screen opened" on 3 more screens (`3af3a6a`) | a-base-class | 3 | +5 −1 | +5 −1 | 3 |
| | b-extensions | 3 | +19 −1 | +10 −1 | 3 |
| | c-composition | 3 | +19 −1 | +10 −1 | 3 |
| | d-mixins | 3 | +25 −4 | +16 −4 | 3 |
| 3. Card details errors full screen (`be260b0`) | a-base-class | 1 | +9 −0 | +8 −0 | 1 |
| | b-extensions | 1 | +5 −5 | +5 −4 | 1 |
| | c-composition | 1 | +9 −5 | +8 −5 | 1 |
| | d-mixins | 1 | +10 −4 | +9 −4 | 1 |
| 4. "Screen ready" on every screen (`19fe2e0`) | a-base-class | 1 | +14 −0 | +14 −0 | 0 |
| | b-extensions | 6 | +29 −0 | +21 −0 | 5 |
| | c-composition | 6 | +43 −0 | +35 −0 | 5 |
| | d-mixins | 6 | +23 −2 | +22 −2 | 5 |

Rule used for change 4: log once per visit, after the first state that is
not loading (a loaded state or an error); not again after rotation. Settings
has no loading, so it logs once it is set up. Splash is excluded. All four
versions use the same logic: a saved-state entry marks "already logged".

Ripple effects and order dependencies:

- **A, change 4:** the template logs from `showLoading(false)` and, for
  screens without a loading view, at the end of `onCreate`. No screen
  changed. It logs only for screens that set `analyticsName`; before
  change 2, Home, Receipts and Settings had none, so they would have been
  skipped silently. A screen that overrides `showLoading` without calling
  `super` would also be skipped silently.
- **D, change 4:** `TracksScreen` now extends `SavedStateRegistryOwner`.
  Activities satisfy that for free. It reached every screen only because
  change 2 had already added `TracksScreen` to the last three; in the
  other order, D would also add the mixin, two members and an inject to
  three more screens.
- **B, C, change 4:** each screen adds the call itself; nothing outside the
  helper changed.
- **Change 3:** each version follows the same pattern Home already used.
  None of them needed a change outside Card details.

## M2. Cost of change (Compose track)

Branch `m2/compose`, one commit per change request on top of `31fea46` (the
shared pieces: Receipt model, `ReceiptsRoute`, a `ReceiptList` composable, an
optional Receipts button in `HomeActions`, `screenReady` in `Analytics`).
Unlike the View track, each Compose version has its own ViewModels, so the
Receipts ViewModel counts in change 1. Same counting as above; every commit
builds all four apps.

| Change | Module | Files | Lines (+/−) | Code lines (+/−) |
|---|---|---|---|---|
| 1. New Receipts screen (`aa62069`) | a-templates | 4 | +51 −1 | +37 −1 |
| | b-extensions | 4 | +85 −1 | +52 −1 |
| | c-composition | 4 | +75 −1 | +42 −1 |
| | d-mixins | 4 | +82 −1 | +48 −1 |
| 2. "Screen opened" on 3 more screens (`37730a2`) | a-templates | 4 | +34 −9 | +25 −6 |
| | b-extensions | 4 | +24 −2 | +17 −2 |
| | c-composition | 3 | +7 −1 | +4 −1 |
| | d-mixins | 4 | +36 −4 | +26 −4 |
| 3. Card details errors full screen (`6135986`) | a-templates | 2 | +11 −2 | +10 −2 |
| | b-extensions | 2 | +10 −8 | +9 −4 |
| | c-composition | 2 | +8 −9 | +7 −5 |
| | d-mixins | 2 | +9 −8 | +8 −5 |
| 4. "Screen ready" on every screen (`81bf740`) | a-templates | 2 | +15 −2 | +15 −2 |
| | b-extensions | 6 | +36 −1 | +22 −1 |
| | c-composition | 6 | +23 −0 | +18 −0 |
| | d-mixins | 6 | +22 −1 | +17 −1 |

Change 4 uses the same rule as the View track: once per visit, after the
first state that is not loading; not again after rotation. A, B and D get
"once" from the ViewModel, which outlives rotation; C gets it from
`rememberSaveable`, as its "screen opened" already did.

Ripple effects and order dependencies:

- **Change 2, A, B and D:** Settings had no ViewModel, and these three log
  analytics from the ViewModel, so Settings gained a ViewModel that loads
  nothing (`SettingsViewModel`). In A it also moved from `AppScaffold` to
  `AppScreen`, because only `AppScreen` takes a ViewModel. C logs from the
  screen, so each screen added one line.
- **Change 3, all four:** Card details loaded only from `init`, so its
  ViewModel needed a `load()` for the retry button.
- **Change 4, A:** `AppScreen` reports the first state that is not loading
  to `BaseViewModel`, which logs once. No screen changed. It covers
  Settings only because change 2 had moved Settings onto `AppScreen`, and it
  logs only for ViewModels given an analytics name; a screen on
  `AppScaffold` or without a name would be skipped with no warning.
- **Change 4, D:** one more default member on `TracksScreen`, which every
  ViewModel already had after change 2.
- **Change 4, all four:** each relies on loading having started (in
  ViewModel `init`) before the first state is read. A ViewModel that
  starts loading later would log "ready" too early. This is the same in
  every version.

## M3. Safety, View track

Protocol in SPEC.md ("M3 protocol, View track"). Each mistake was applied
alone; the first check that caught it is the result. Every test passes on
the unmutated code in all four versions. Driver:
`scripts/m3-views-mutations.py`; raw output: `findings/m3-views-raw.tsv`.
Emulator: Pixel 3a AVD, Android 14 (API 34).

| # | Mistake | A: base class | B: extensions | C: composition | D: mixins |
|---|---|---|---|---|---|
| V1 | Forget to set the content | no step | compile error | silent bug | silent bug |
| V2 | Forget to collect state | silent bug | silent bug | silent bug | silent bug |
| V3 | Collect without lifecycle safety | silent bug | silent bug | silent bug | silent bug |
| V4 | Fragment collects with the Fragment's lifecycle | no step | silent bug | silent bug | silent bug |
| V5 | Fragment keeps its binding after its view dies | no step | no step | no step | silent bug |
| V6 | Forget to mark the error as shown | silent bug | silent bug | silent bug | silent bug |
| V7 | `installSplashScreen()` after `super.onCreate` | no visible harm | no visible harm | crash at runtime | no visible harm |
| V8 | `onCreate` skips `super.onCreate` | lint warning | lint warning | lint warning | lint warning |
| V9 | Forget "screen opened" analytics | silent bug | silent bug | silent bug | silent bug |

What each silent bug looked like in its test:

- V1 (C, D), V2: Card details never shows the balance.
- V3: the stopped screen updated (`EGP 12,500.00` became `EGP 12,499.00`).
- V4: 3 collectors on `TransferViewModel.uiState` after the picker's view was
  recreated, instead of 2: the old one keeps running.
- V5: the detached Fragment still holds `_binding`.
- V6: the error Snackbar shows again after rotation.
- V9: "opened:card_details" logged 0 times instead of 1.

Notes:

- V1, B: `Unresolved reference 'binding'`, because B gets the binding from
  the call it forgot.
- V7: the Splash code is identical in all four. Only C crashes, inside its
  app-wide `EdgeToEdgeCallbacks` (finding 006).
- V8: Lint catches it in all four, through `CoreActivity` in A. At runtime A
  fails with `SuperNotCalledException`; B, C and D fail earlier, on the first
  Hilt-injected field (finding 007).
- "No step" means the version gives the screen nothing to forget: shared
  code does it (A: V1, V4, V5; C: V5) or there is nothing to do (B: V5).
- V3 and V6 are the same mistake in every version, and all four miss them.

Totals per version (9 mistakes):

| | No step | Compile error | Lint warning | Crash | Silent bug | No visible harm |
|---|---|---|---|---|---|---|
| A: base class | 3 | 0 | 1 | 0 | 4 | 1 |
| B: extensions | 1 | 1 | 1 | 0 | 5 | 1 |
| C: composition | 1 | 0 | 1 | 1 | 6 | 0 |
| D: mixins | 0 | 0 | 1 | 0 | 7 | 1 |

## M3. Safety, Compose track

Protocol in SPEC.md ("M3 protocol, Compose track"). Same rules as the View
track. Every test passes on the unmutated code in all four versions. Driver:
`scripts/m3-compose-mutations.py`; raw output: `findings/m3-compose-raw.tsv`.

| # | Mistake | A: templates | B: extensions | C: composition | D: mixins |
|---|---|---|---|---|---|
| K1 | Collect state without lifecycle awareness | no step | silent bug | silent bug | silent bug |
| K2 | Forget to show errors | no step | silent bug | silent bug | silent bug |
| K3 | Forget to mark the error as shown | no step | compile error | compile error | compile error |
| K4 | Forget the loading indicator | no step | silent bug | silent bug | silent bug |
| K5 | Forget "screen opened" analytics | silent bug | silent bug | silent bug | silent bug |
| K6 | The screen writes loading state itself | compile error | compile error | compile error | silent bug |
| K7 | Forget to provide a value the screens read | no step | no step | crash at runtime | no step |
| K8 | `installSplashScreen()` after `super.onCreate` | no visible harm | no visible harm | no visible harm | no visible harm |

What each result looked like:

- K1: collectors still on Card details' state while the app was stopped:
  B 1, C 2, D 2 (C and D collect two flows), instead of 0.
- K2: the error never appears. K4: no progress indicator while loading.
- K3: `No value passed for parameter 'onShown'.` in B, C and D: their error
  helpers take `onShown` with no default. (In the View track, A's
  `renderError` has a default `{}` and the same mistake compiled.)
- K5: "opened:card_details" logged 0 times instead of 1. In A the mistake is
  leaving out the `analytics, "card_details"` arguments to `BaseViewModel`,
  which are optional.
- K6: A, B and C expose read-only state, so the write fails with
  `'val' cannot be reassigned.` D's `statusFlow` is a `MutableStateFlow`
  that the `ShowsStatus` mixin needs public (finding 004: interface members
  cannot be `protected` or `internal`); the screen stays on loading after the
  card arrives.
- K7: `IllegalStateException: No Analytics provided`, thrown while composing
  Card details (`TrackScreenOpened` reads `LocalAnalytics`). Home opens
  first and does not read it. The Compose test rule reports an exception
  from composition as a test failure; the raw driver output labelled it a
  silent bug and this table records it as a crash.
- K8: no visible harm in any version; Compose has no Activity-wide callback
  like View C's (finding 006).

Totals per version (8 mistakes):

| | No step | Compile error | Lint warning | Crash | Silent bug | No visible harm |
|---|---|---|---|---|---|---|
| A: templates | 5 | 1 | 0 | 0 | 1 | 1 |
| B: extensions | 1 | 2 | 0 | 0 | 4 | 1 |
| C: composition | 0 | 2 | 0 | 1 | 4 | 1 |
| D: mixins | 1 | 1 | 0 | 0 | 5 | 1 |

Lint added no new issue for any Compose mistake.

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

the rest of M4, M5
testability, M6 build cost, M7 runtime.
