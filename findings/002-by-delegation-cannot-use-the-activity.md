# 002: `by` interface delegation cannot hand the Activity to its delegate

- **Metric:** M4 (compatibility), approach C (composition), View track
- **Date:** 2026-12-09
- **Versions:** Kotlin 2.4.21, AGP 9.3.3

## What happened

Composition with Kotlin's interface delegation would look like this:

```kotlin
interface Feedback { fun showError(message: String) }

class ActivityFeedback(private val activity: Activity) : Feedback { ... }

class DelegationExperiment : AppCompatActivity(), Feedback by ActivityFeedback(this)
```

It does not compile:

```
e: Experiment.kt:15:80 Argument type mismatch: actual type is
'ComponentActivity.Companion', but 'Activity' was expected.
```

## Why

The expression after `by` runs while the object is being built, where `this`
is not the instance. In this example the compiler resolves `this` to the
companion object of `ComponentActivity`, which happens to be in scope, so the
error mentions `ComponentActivity.Companion`, not `Activity`.

## What it costs approach C

A delegate that needs the screen itself (its views, lifecycle or context)
cannot be wired with `by`. Version C uses plain objects held in properties
(`ScreenFeedback`, created `by lazy`) and lifecycle observers instead.
`by` delegation still works for delegates that need nothing from the screen.

## Reproduce

Add the snippet above to `:views:c-composition` and run
`./gradlew :views:c-composition:compileDebugKotlin`.
