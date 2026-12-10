# 005: In Compose, mixins reach the UI only if screens become objects

- **Metric:** M1 / M4, approach D (interface mixins), Compose track
- **Date:** 2026-12-10

## What happened

A mixin is an interface a class implements. Compose screens are usually
`@Composable` functions, not classes, so they cannot implement one.

The first Compose D version put mixins on the ViewModels only, and each screen
repeated its loading, error and event code inline. Its fan review called that
a straw man: once a screen is a type, mixins reach the UI again.

So `:compose:d-mixins` now makes each screen an object with a
`@Composable fun Content(...)`, and UI mixins (`ShowsStatus`,
`CollectsEvents`) give it `LoadingIndicator`, `ErrorSnackbarEffect` and
`EventsEffect` as `@Composable` default members. Settings implements none.

## How common this is

Screens as types implementing an interface do exist in libraries: Voyager's
`cafe.adriel.voyager.core.screen.Screen` (abstract `@Composable fun
Content()`) and Slack Circuit's `com.slack.circuit.runtime.ui.Ui<S>`.
Stacking default-method mixins on such screen objects is uncommon; this repo
does not claim real codebases do it.

## Status

Compiles and assembles: `@Composable` default members in an interface build
under Kotlin 2.4.21 with `jvmDefault = NO_COMPATIBILITY` (2026-12-10).
Runtime behaviour is checked with the rest of the track in M3.

## Reproduce

`./gradlew :compose:d-mixins:assembleDebug`; see
`compose/d-mixins/.../reuse/ShowsStatus.kt` and `.../screens/*Screen.kt`.
