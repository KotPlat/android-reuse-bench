# Android Reuse Bench: Spec

How to share screen behaviour in Android: base classes, extension functions,
composition or interface mixins? This project answers it by building the same
app once per approach and measuring them the same way. In two worlds: View-based
(Activities and Fragments) and Jetpack Compose.

This spec is written and frozen **before any implementation code**. If it
changes later, the change and the reason go in the changelog at the bottom.

---

## 1. Questions

1. How much code does each approach need per screen, and in total?
2. How much does each approach cost to change when requirements change?
3. Which mistakes does each approach catch at compile time, at runtime, or never?
4. Does each approach work with the tools real apps use (Hilt, Fragments,
   edge-to-edge, splash screen), and what workarounds does it need?
5. How easy is the shared logic to test?
6. Does the approach change build time, app size or startup time?
7. In Compose, which of these ideas still make sense, and what do teams
   actually use instead of a base Activity?

## 2. Approaches

Each one is written the way its own fans would write it. No straw men.

### View-based track

| Id | Approach | What it means here |
|----|----------|--------------------|
| A | Template Method base class | `abstract class CoreActivity<VB>` / `CoreFragment<VB>` with fixed steps, abstract steps and hooks |
| B | Extension functions | Top-level and `reified` extension helpers, no base class beyond `AppCompatActivity` |
| C | Composition | `DefaultLifecycleObserver`s, property delegates (`by viewBinding(...)`), interface delegation with `by` |
| D | Interface mixins | Interfaces with default methods that screens implement (e.g. `HasLoading`, `ShowsErrors`) |

### Compose track

The same four ideas, translated to how they show up in Compose:

| Id | Approach | What it means here |
|----|----------|--------------------|
| A | Templates | A base `ViewModel<State, Event>` plus a template screen composable (`AppScreen(state, onEvent) { ... }`) that fixes the scaffold, loading and error layout |
| B | Extensions | `Modifier` extensions, `Flow` / `StateFlow` extensions, small top-level composables; no base ViewModel |
| C | Composition | Slot APIs, plain state-holder classes, `CompositionLocal` for cross-cutting things (analytics), delegated ViewModel helpers |
| D | Interface mixins | ViewModels that implement interfaces with default methods (e.g. `EmitsEvents`, `HasLoadingState`) |

The Compose track also documents, with sources, the patterns real open-source
Compose apps use (for example Now in Android, and other well-known sample and
production apps). That is research, not opinion: each claim links to code.

## 3. The app

A small wallet-style app, chosen because it has the same needs on every screen
and a few awkward ones. Data is fake and in memory; there is no network.

| # | Screen | Needs |
|---|--------|-------|
| 1 | Splash / launcher | Splash screen API (`installSplashScreen()` before `super.onCreate`), routes to Home |
| 2 | Home (list of cards) | State collection, loading, error, list, Hilt-injected ViewModel |
| 3 | Card details | Arguments from the previous screen, state, loading, error, analytics event on open |
| 4 | Transfer | Form input, validation, one-off events (a "sent" message shown **once**, not again after rotation), analytics |
| 5 | Settings | No ViewModel, no loading: a screen that does **not** fit the common pattern |
| 6 | Card picker (Fragment in the View track, a dialog/sheet route in Compose) | Fragment view lifecycle: binding must be cleared in `onDestroyView` |

Every screen uses edge-to-edge (`enableEdgeToEdge()`).

Shared behaviour to reuse across screens:

- View binding setup (View track only)
- Collecting a `Flow` with the lifecycle (`repeatOnLifecycle` / `collectAsStateWithLifecycle`)
- Showing loading
- Showing errors in one consistent way, with one screen that overrides it
- One-off events that survive rotation without repeating
- Analytics "screen opened" on **some** screens only

## 4. Fixed setup

- One Gradle project, one module per approach per track:
  `:views:a-base-class`, `:views:b-extensions`, `:views:c-composition`,
  `:views:d-mixins`, `:compose:a-templates`, ... plus `:shared` for the fake
  data, domain types and the ViewModel logic that does not depend on the
  approach.
- Same versions everywhere: Kotlin, AGP, Hilt, AndroidX and Compose BOM are
  pinned in one version catalog. The exact versions used are recorded in
  `RESULTS.md` on the day of measuring.
- Same lint, formatting and `minSdk`/`targetSdk` everywhere.
- The shared `:shared` module holds everything that is not under test, so the
  modules only differ in how screens reuse behaviour.

## 5. Metrics

Each metric says how it is measured, so anyone can rerun it.

### M1. Boilerplate

- Lines of code per screen, and in the shared reuse code, per module.
- Tool: `cloc`, counting Kotlin only, comments and blank lines excluded.
- Reported as: per-screen median and total.

### M2. Cost of change

Four scripted change requests, applied to every module, each as its own commit:

1. **New screen:** add a "Receipts" screen with state, loading and error.
2. **Partial feature:** add analytics "screen opened" to 3 more screens.
3. **One-off override:** Card details shows errors as a full-screen state
   instead of the default.
4. **New step everywhere:** every screen must log "screen ready" after its
   first state arrives.

- Measured: files touched, lines added and removed (`git diff --stat`).
- Also recorded: did any screen need to change that the request didn't
  mention? (ripple effect)

### M3. Safety ("forgetful developer")

For each module, remove one required step at a time and record what catches it:

| Mutation | Possible results |
|----------|------------------|
| Forget to set up the binding / content | compile error / crash / wrong UI / nothing |
| Forget to collect state | ... |
| Forget the lifecycle-safe collection (collect in plain `lifecycleScope`) | ... |
| Forget to clear the Fragment binding | ... (leak detected by LeakCanary in a test) |
| Show a one-off event from state (shows again after rotation) | ... |
| Call steps in the wrong order (e.g. splash after `super.onCreate`) | ... |

- Result per cell: **compile error**, **lint warning**, **test failure**,
  **crash at runtime**, or **silent bug**.
- A UI test checks for each silent bug, so "silent" is proven, not assumed.

#### M3 protocol, View track (fixed 2026-12-10, before any mutation was run)

Each mutation is one small edit to one version, made the way a hurried
developer would make it. When the version has no such step, because shared
code does it or there is nothing to do, the result is **no step to forget**.
Otherwise the edit is applied alone and checked in this order; the first
check that catches it is the result:

1. **Compile error:** `compileDebugKotlin` fails.
2. **Lint warning:** `lintDebug` reports an issue that the unmutated
   version does not have, on the mutated code.
3. **Crash at runtime:** the app crashes in the test below.
4. **Silent bug:** nothing above catches it, and the test below shows the
   wrong behaviour.

The tests are instrumented tests (`SafetyTest`), the same code in every
module apart from package names, run on an emulator. They reach the shared
fake repository and recording analytics through a Hilt entry point in
`:views:common`. A test that passes on the mutated code means the mutation
did no visible harm, which is also recorded.

| # | Mutation | A | B | C | D | Test that shows it |
|---|---|---|---|---|---|---|
| V1 | Forget to set the content | no step (template) | drop `setContentBinding(...)` | drop `setContentView(binding.root)` | drop `setContentEdgeToEdge(binding.root)` | Card details shows the balance |
| V2 | Forget to collect state | drop the `observeState()` override | drop the collect block | drop the collect chain | drop the collect block | Card details shows the balance |
| V3 | Collect without lifecycle safety | `lifecycleScope.launch { uiState.collect { } }` instead of the helper | same as A | drop `.flowWithLifecycle(lifecycle)` from the chain | same as A | the screen does not update while stopped |
| V4 | Fragment collects with the Fragment's lifecycle, not the view's | no step (`CoreFragment` uses the view's) | `collectOnStarted(this)` instead of `collectOnViewStarted(this)` | `flowWithLifecycle(lifecycle)` and `launchIn(lifecycleScope)` | `CollectsState` instead of `CollectsViewState` | one collector per picker view after detach and attach (`subscriptionCount`) |
| V5 | Fragment keeps its binding after its view is destroyed | no step (`CoreFragment` clears it) | no step (binding is a local) | no step (delegate clears it) | drop `_binding = null` | no `ViewBinding` reachable from the detached Fragment |
| V6 | Forget to mark the error as shown | drop the `viewModel::errorShown` argument | drop `viewModel.errorShown()` | drop `viewModel.errorShown()` | drop `viewModel.errorShown()` | the error does not show again after rotation |
| V7 | Steps in the wrong order: `installSplashScreen()` after `super.onCreate` | same edit in all four (Splash is identical in every version) | | | | the app reaches Home |
| V8 | A screen's `onCreate` skips `super.onCreate` | Card details gains an `onCreate` override without `super` (it had none) | drop `super.onCreate(...)` | drop `super.onCreate(...)` | drop `super.onCreate(...)` | Card details opens |
| V9 | Forget "screen opened" analytics | drop the `analyticsName` override | drop the `screenOpened(...)` call | drop the `addObserver(LogScreenOpened(...))` line | drop the `trackOpened(...)` call | "opened:card_details" logged once |

#### M3 protocol, Compose track (fixed 2026-12-10, before any mutation was run)

Same checks and order as the View track. Compose has no binding or
Fragment, so its list covers the steps a Compose screen can get wrong. All
edits are on Card details unless noted. Tests use the Compose UI test rule on
`MainActivity` and reach the same shared singletons through a Hilt entry
point in `:compose:common`.

| # | Mutation | A | B | C | D | Test that shows it |
|---|---|---|---|---|---|---|
| K1 | Collect state without lifecycle awareness | no step (`AppScreen` collects) | `collectAsState()` instead of `collectAsStateWithLifecycle()` | same as B | same as B | no collector on the ViewModel's state while the app is stopped (`subscriptionCount`) |
| K2 | Forget to show errors | no step (`AppScreen` default) | drop `snackbar.ErrorEffect(...)` | drop `ErrorSnackbarEffect(...)` | drop `ErrorSnackbarEffect(...)` | the error appears |
| K3 | Forget to mark the error as shown | no step (`AppScreen` calls it) | leave out `onShown` | leave out `onShown` | leave out `onShown` | the error does not show again after rotation |
| K4 | Forget the loading indicator | no step (`AppScreen` draws it) | drop `LoadingIndicator(...)` | `Box` instead of `LoadingBox` | drop `LoadingIndicator(...)` | a progress indicator shows while loading |
| K5 | Forget "screen opened" analytics | leave out the `analytics, "card_details"` arguments | drop `analytics.screenOpened(...)` | drop `TrackScreenOpened(...)` | drop `trackOpened()` | "opened:card_details" logged once |
| K6 | A screen writes loading state directly | `uiState` is read-only | `uiState` is read-only | `status` is read-only | `viewModel.statusFlow.value = Status(isLoading = true)` | the screen stops showing loading after the data arrives |
| K7 | Forget to provide a value the screens read | no step | no step | drop `CompositionLocalProvider(LocalAnalytics provides analytics)` in `MainActivity` | no step | the app opens |
| K8 | `installSplashScreen()` after `super.onCreate` | same edit in all four `MainActivity` classes | | | | the app reaches Home |

For K3, B, C and D take `onShown` as a required parameter, so leaving it
out is expected to fail to compile; the run records what actually happens.
For K6, A, B and C expose read-only state, so the edit is expected to fail
to compile; the run records the compiler's message.

### M4. Compatibility

For Hilt (`@AndroidEntryPoint`), Fragments, edge-to-edge, splash screen and
(View track) a screen that hosts Compose content:

- Does it build and run without changes?
- If not: what workaround was needed, and how many lines?
- Claims about tools (for example "Hilt's generated class overrides
  `onCreate`") are checked against the generated code and quoted, not assumed.

#### M4 protocol (fixed 2026-12-11, before measuring)

1. For Hilt, Fragments, edge-to-edge and the splash screen, the result for
   each version comes from the versions as built for M1 to M3: does it build
   and run without a workaround, and if not, what the workaround is (from
   findings 001 to 007). Hilt's generated code is quoted from
   `build/generated`, not described from memory.
2. View track, a screen that hosts Compose content: on branch
   `m4/compose-in-views`, each View version gets a second Card details
   screen whose content is a `ComposeView` showing the bank, last four digits
   and balance, with the same loading, error and "screen opened" behaviour.
   Each version uses as much of its own shared code as works. Recorded:
   whether it builds, whether `SafetyTest`-style checks pass (balance shown,
   "opened" logged once), lines changed in the shared reuse code to make it
   work, and the screen's code lines (imports not counted).

### M5. Testability

- Can the shared reuse logic be tested as a plain JVM unit test?
- Or does it need Robolectric, or an instrumented test on a device?
- Measured: test type needed, and test run time.

#### M5 protocol (fixed 2026-12-11, before measuring)

The same behaviours are tested in every version of a track, each at the
lowest level where the version's own shared code can run:

1. JVM unit test: JUnit 4, kotlinx-coroutines-test and
   `androidx.lifecycle:lifecycle-runtime-testing` (`TestLifecycleOwner`).
   Android framework classes are the SDK stubs, with no default values.
2. Robolectric, if the code needs a real `Activity`, `View` or `Bundle`.
3. Instrumented test on the emulator, if Robolectric cannot run it.

Behaviours, View track:

- T1 "screen opened" is logged when a screen is created fresh and not when
  it is recreated from saved state.
- T2 state is collected only while the screen is at least STARTED.
- T3 an error message is shown and the ViewModel is told it was shown.

Behaviours, Compose track (shared code here lives mostly in ViewModels):

- T1 "screen opened" is logged once per ViewModel.
- T2 a failing load ends with `isLoading = false` and the error message set.
- T3 marking the error as shown clears it.
- T4 the shared error display shows the message, then reports it shown.

Each test calls the version's shared code, not the screens. If a version
has no shared code for a behaviour (each screen or ViewModel does it
itself), the result is "no shared code" and nothing is tested. Recorded per
behaviour: the level needed and the test's code lines. Run time: JVM tests
and Robolectric tests sit in separate classes (`JvmReuseTest`,
`RobolectricReuseTest`); the time of each class is read from the JUnit XML
report, median of 5 runs of `testDebugUnitTest --rerun` after one warm-up.
The tests live in each module's `src/test` (or `src/androidTest` for
level 3).

### M6. Build cost

- Clean build time and incremental build time after:
  (a) changing one screen, (b) changing the shared reuse code.
- Number of recompiled Kotlin classes for (b).
- Tool: Gradle Profiler, 10 measured runs after 3 warm-ups, reporting median
  and spread. Build cache off for the clean build.

#### M6 protocol (fixed 2026-12-11, before measuring)

`scripts/m6-build.scenarios`, run with
`gradle-profiler --benchmark --scenario-file scripts/m6-build.scenarios`,
with Android Studio and the emulator closed and nothing else running. For
each of the eight apps:

- clean `assembleDebug`, build cache off, 3 warm-ups and 10 measured runs;
- incremental `assembleDebug` after an ABI-compatible change to one screen
  (Card details) and, separately, to the shared reuse code (a new private
  function added in each run), same counts.

Recompiled classes for the shared-code change come from the Kotlin build
report (`kotlin.build.report.output=file`) of one extra run.

### M7. Runtime

- Cold startup time to the Home screen: Macrobenchmark, `StartupMode.COLD`,
  at least 10 iterations, one physical device named in `RESULTS.md`.
- Release APK size and dex method count: APK Analyzer, R8 on.
- Compose only: Compose compiler stability reports, to see whether an approach
  makes state classes unstable.
- A tie is a valid result and is reported as one.

#### M7 protocol (fixed 2026-12-11, before measuring)

- Every app gets the same `release` setup: R8 on (`isMinifyEnabled`,
  `isShrinkResources`), the default optimize ProGuard file and no app rules
  beyond those Hilt and AndroidX ship, signed with the debug key so it can
  be installed.
- APK size and dex references: `apkanalyzer apk file-size` and
  `apkanalyzer dex references` on each release APK.
- Startup: changed from a physical device to the Pixel 3a API 34 emulator
  (2026-12-11, no physical device available). One `:benchmark` module runs
  `StartupTimingMetric`, `StartupMode.COLD`, 15 iterations, for each app's
  `benchmark` build (a copy of `release`, profileable). Emulator timings are
  reported with that caveat and compared only with each other.
- Compose stability: Compose compiler reports
  (`reportsDestination`) for the four Compose apps; recorded: classes
  marked unstable, and composables that are restartable but not skippable.

## 6. Bias rules

1. **Facts only.** Every claim in the article is backed by either a
   measurement from this repo (with the script and commit that produced it)
   or a link to a primary source: official docs, library source code, or
   generated code quoted from the build. Anything that is neither stays out.
2. **Best version of each approach.** Each module follows the idioms of its
   approach. Before measuring, each module gets a review asking only: "Would a
   fan of this approach write it this way?"
3. **No tuning after measuring.** If a module changes after its numbers are
   recorded, all modules are measured again.
4. **Same author, said openly.** One person writes all versions; the article
   says so, and the repo invites pull requests that improve any version.
5. **Report everything.** Every metric goes in `RESULTS.md`, including the ones
   where nothing differs or the numbers favour no one.
6. **No overall winner score.** The conclusion is "which approach fits which
   situation", taken from the table, not a single ranking.

## 7. Deliverables

- `SPEC.md` (this file, frozen before code)
- Modules per approach, both tracks
- `scripts/`: commands to rerun every metric
- `RESULTS.md`: raw numbers, versions, device
- The article: setup and rules, one section per metric, then "what to use when"

## 8. Out of scope

- Network, persistence, real payments.
- Multiplatform (KMP / Compose Multiplatform).
- Navigation library comparisons (one navigation setup is used for all modules
  in each track).

## Changelog

- 2026-12-09: first draft.
- 2026-12-09: replaced "predictions first" with "facts only": every claim
  needs a measurement from this repo or a primary source.
- 2026-12-11: M4 to M7 protocols fixed. M7 startup runs on the emulator
  instead of a physical device (none available); results say so.
- 2026-12-11: M5 amended before any M5 test ran: added Compose T4, the
  "no shared code" rule, and per-class timing from the JUnit reports.
- 2026-12-12: M7 startup. The first full run started right after the
  emulator booted and is kept as round 0. Two more rounds run after
  `cmd package bg-dexopt-job` finishes; all three are reported.
