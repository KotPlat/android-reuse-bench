# 003: `by` interface delegation works in ViewModels

- **Metric:** M4 (compatibility), approach C (composition), Compose track
- **Date:** 2026-12-10
- **Versions:** Kotlin 2.4.21, Hilt 2.61, lifecycle 2.10.0

## What happened

Finding 002 showed that a `by` delegate cannot receive the Activity, because
`this` is not the instance inside the `by` clause. In the Compose track, the
shared job moves into the ViewModel, and the delegate needs nothing from it:

```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: WalletRepository,
) : ViewModel(), ScreenStatus by StatusHolder() { ... }
```

This compiles with Hilt (`:compose:c-composition:assembleDebug`), and each
ViewModel gets loading and error handling without a base class.

## What it means

`by` delegation fits when the delegate is self-contained (state plus logic,
no reference back to its owner). Moving loading/error state out of the
Activity and into the ViewModel is what makes that possible here.

## Reproduce

`./gradlew :compose:c-composition:assembleDebug`, then see
`compose/c-composition/src/main/kotlin/.../screens/*ViewModel.kt`.
