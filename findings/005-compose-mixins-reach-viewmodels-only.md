# 005: In Compose, mixins only reach the ViewModel

- **Metric:** M1 / M4, approach D (interface mixins), Compose track
- **Date:** 2026-12-10

## What happened

A mixin is an interface a class implements. Compose screens are
`@Composable` functions, not classes, so they cannot implement one.

In `:compose:d-mixins`, the interfaces (`HasScreenStatus`, `EmitsEvents`,
`TracksScreen`) are implemented by the ViewModels only. Each screen writes
its own loading indicator, error Snackbar effect and lifecycle-aware event
collection inline. In the View track, the same mixins also covered the UI
side (`HasLoading`, `ShowsErrors`, `CollectsState`), because Activities are
classes.

## What it means

In Compose, approach D shares ViewModel logic but no UI logic. The line counts
(M1) show the difference: D's screens repeat what A, B and C share.

## Reproduce

Compare `compose/d-mixins/.../screens/TransferScreen.kt` with
`compose/b-extensions/.../screens/TransferScreen.kt`.
