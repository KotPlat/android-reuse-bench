# 001: Hilt rejects a `final onCreate` in a base Activity

- **Metric:** M4 (compatibility)
- **Approach:** A (Template Method base class), View track
- **Date:** 2026-12-09
- **Versions:** Hilt 2.61 (KSP), AGP 9.3.3, Kotlin 2.4.21, KSP 2.3.15

## What happened

`CoreActivity` declared `final override fun onCreate(...)` so screens could not
skip or reorder the template's steps. Every screen extending it is
`@AndroidEntryPoint`. The build failed in `:views:a-base-class:kspDebugKotlin`
with this error from Hilt's annotation processor, once per entry point:

```
e: [ksp] .../core/CoreActivity.kt:32: Do not mark onCreate as final in base
Activity class, as Hilt needs to override it to inject SavedStateHandle.
```

## Why

Hilt generates a class between the base and each screen
(`HomeActivity` -> `Hilt_HomeActivity` -> `CoreActivity`). The generated class
overrides `onCreate`. From
`build/generated/ksp/debug/java/.../Hilt_HomeActivity.java`:

```java
protected void onCreate(Bundle savedInstanceState) {
  super.onCreate(savedInstanceState);
  initSavedStateHandleHolders();
}
```

So the base's `onCreate` must stay overridable.

## What it costs approach A

The compile-time guarantee "no screen can override `onCreate`" is not
available with Hilt. The workaround is to leave `onCreate` open and document
"use the hooks instead". This feeds M3 (safety): a screen that overrides
`onCreate` is no longer a compile error for approach A when Hilt is used.

One safety net remains. `Activity.onCreate` is annotated `@CallSuper`
(`android-35/android/app/Activity.java`, line 1804), so a screen that skips
`super.onCreate` fails at runtime with `SuperNotCalledException`. Whether
Lint also flags it through the `CoreActivity` override is measured in M3,
not assumed here.

## Reproduce

Check out the commit that adds this file, put `final` back on
`CoreActivity.onCreate`, and run `./gradlew :views:a-base-class:assembleDebug`.
