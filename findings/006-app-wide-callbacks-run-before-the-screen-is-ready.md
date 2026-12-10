# 006: App-wide Activity callbacks run inside `super.onCreate`

- **Metric:** M3 (safety), approach C (composition), View track
- **Date:** 2026-12-10
- **Versions:** appcompat 1.8.0, core-splashscreen 1.2.0, Android 14 emulator

## What happened

M3 mutation V7 moves `installSplashScreen()` after `super.onCreate` in
`SplashActivity`. The Splash code is identical in all four View versions.
A, B and D still reach Home. C crashes:

```
java.lang.IllegalStateException: You need to use a Theme.AppCompat theme (or descendant) with this activity.
  at androidx.appcompat.app.AppCompatDelegateImpl.createSubDecor(AppCompatDelegateImpl.java:852)
  at androidx.appcompat.app.AppCompatActivity.findViewById(AppCompatActivity.java:248)
  at io.github.kotplat.reusebench.views.c.reuse.EdgeToEdgeCallbacks.onActivityCreated(EdgeToEdgeCallbacks.kt:21)
  at android.app.Application.dispatchActivityCreated(Application.java:368)
  at android.app.Activity.onCreate(Activity.java:1720)
  ...
  at io.github.kotplat.reusebench.views.c.screens.SplashActivity.onCreate(SplashActivity.kt:14)
```

## Why

`ActivityLifecycleCallbacks.onActivityCreated` runs inside
`Activity.onCreate`, so inside the screen's `super.onCreate`. C's callback
calls `findViewById(android.R.id.content)`, which makes AppCompat build its
views at that moment. With the splash step moved after `super.onCreate`, the
Activity still has the splash theme, which is not an AppCompat theme.

## What it means

Code that runs for every Activity from the `Application` runs at a fixed
point in each Activity's `onCreate`, whatever the screen does around it. A
screen that changes its own order of steps can break it, and the crash
points at the shared callback, not at the screen. The C fan review had
noted that these callbacks also run for third-party Activities.

## Reproduce

Swap the first two lines of `views/c-composition/.../screens/SplashActivity.kt`
and run `SafetyTest#splashReachesHome` (see `scripts/m3-views-mutations.py`).
