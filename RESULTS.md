# Results

Raw numbers only. How each one is measured is in [SPEC.md](SPEC.md).

> **Status: preliminary.** Spec rule 2 says each version gets a review
> ("would a fan of this approach write it this way?") before its numbers
> count. That review has not happened yet, so these numbers may change.

## Setup

- Date: 2026-12-09
- Kotlin 2.4.21, AGP 9.3.3, KSP 2.3.15, Hilt 2.61, Gradle 9.6.0
- AndroidX: activity 1.12.4, appcompat 1.8.0, fragment 1.9.1,
  lifecycle 2.10.0, core 1.17.0, core-splashscreen 1.2.0; Material 1.14.0
- Smoke test: each version launched on an Android emulator (emulator-5554),
  Home -> Transfer (with the Fragment), no crashes.

## M1. Boilerplate (View track)

Kotlin code lines from `cloc` (blank and comment lines excluded; import lines
**are** counted). "Reuse code" is each version's `reuse/` folder. Rerun with
`scripts/m1-boilerplate.sh`.

| Module | Reuse code | App class | Splash | Home | CardDetails | Transfer | CardPickerFragment | Settings | Screens total | Median screen | All |
|---|---|---|---|---|---|---|---|---|---|---|---|
| a-base-class | 104 | 5 | 17 | 41 | 29 | 48 | 22 | 11 | 168 | 25.5 | 277 |
| b-extensions | 61 | 5 | 15 | 35 | 35 | 54 | 34 | 14 | 187 | 34.5 | 253 |
| c-composition | 90 | 11 | 15 | 49 | 42 | 64 | 31 | 15 | 216 | 36.5 | 317 |
| d-mixins | 72 | 5 | 15 | 47 | 41 | 60 | 34 | 15 | 212 | 37.5 | 289 |

## M4. Compatibility (so far)

| Finding | Approach | Result |
|---|---|---|
| [001](findings/001-hilt-rejects-final-oncreate.md) | A | Hilt refuses a `final onCreate` in a base Activity. A keeps `onCreate` open. |
| [002](findings/002-by-delegation-cannot-use-the-activity.md) | C | `by` interface delegation cannot pass the Activity to its delegate. C uses properties and lifecycle observers instead. |

## Not measured yet

M1 for Compose, M2 cost of change, M3 safety, the rest of M4, M5
testability, M6 build cost, M7 runtime.
