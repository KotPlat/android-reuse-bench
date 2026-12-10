# 007: Lint catches a skipped `super.onCreate` in every version, even through a base class

- **Metric:** M3 (safety), View track, all approaches
- **Date:** 2026-12-10
- **Versions:** AGP 9.3.3 lint, Hilt 2.61

## What happened

M3 mutation V8 makes Card details skip `super.onCreate`. In A the screen adds
its own `onCreate` override (it had none); in B, C and D the
`super.onCreate(savedInstanceState)` line is deleted. `lintDebug` reports the
same new issue in all four:

```
MissingSuperCall: Overriding method should call `super.onCreate`
```

In A the overridden method is `CoreActivity.onCreate`, which has no
annotation of its own; Lint still follows `@CallSuper` from
`Activity.onCreate` (finding 001 asked whether it would).

## At runtime

- A: `android.util.SuperNotCalledException: Activity {...CardDetailsActivity} did not call through to super.onCreate()`
- B, C, D: `kotlin.UninitializedPropertyAccessException: lateinit property analytics has not been initialized`.
  Hilt injects fields in the generated `Hilt_CardDetailsActivity.onCreate`,
  which only runs through `super.onCreate`, so the first use of an injected
  field fails before Android's own check.

## Reproduce

`scripts/m3-views-mutations.py run V8`.
