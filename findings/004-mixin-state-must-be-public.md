# 004: Mixin state must be public

- **Metric:** M3 (safety), approach D (interface mixins), Compose track
- **Date:** 2026-12-10
- **Versions:** Kotlin 2.4.21

## What happened

An interface cannot hold state, so `HasScreenStatus` asks the ViewModel to
provide it: `val statusFlow: MutableStateFlow<Status>`. To keep the UI from
writing to it, the member would need to be `protected` or `private`. Both are
compile errors:

```kotlin
interface ProtectedState { protected val statusFlow: MutableStateFlow<Int> }
interface PrivateState { private val statusFlow: MutableStateFlow<Int> }
```

```
e: Experiment.kt:6:5 Modifier 'protected' is not applicable inside 'interface'.
e: Experiment.kt:10:5 Abstract property in interface cannot be private.
```

`internal` is rejected too (Kotlin 2.4.21, reproduced 2026-12-10 with a probe
interface in `:compose:d-mixins`):

```
e: Probe004.kt:4:5 Modifier 'internal' is not applicable inside 'interface'.
```

So no mixin-only design can keep the state out of the public API.

Note also that `val status get() = statusFlow` hands the UI the mutable
instance itself: its declared type is `StateFlow`, but a cast gets the
`MutableStateFlow` back.

## What it costs approach D

Every ViewModel using `HasScreenStatus` exposes a public
`MutableStateFlow`, so any screen can set loading or error state directly.
Approaches A (base class, `private` field), B (plain ViewModel) and C
(`StatusHolder` keeps its `MutableStateFlow` private) do not expose it.
The same limit applies to `EmitsEvents.eventChannel`: any caller can send
events.

## Reproduce

Add the snippet above to `:compose:d-mixins` and run
`./gradlew :compose:d-mixins:compileDebugKotlin`.
