# 007: Lint catches a skipped `super.onCreate` in every version, even through a base class

- **Metric:** M3 (safety), View track, all approaches
- **Date:** 2026-12-10 (mechanism corrected 2026-12-11 from the generated code)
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
  Hilt injects fields from a context-available listener that the generated
  class registers in its constructor (quoted below). `ComponentActivity`
  fires that listener from its own `onCreate`, so it only runs through
  `super.onCreate`, and the first use of an injected field fails before
  Android's own check.

```java
// build/generated/ksp/release/java/.../screens/Hilt_CardDetailsActivity.java (Hilt 2.61)
public abstract class Hilt_CardDetailsActivity<VB extends ViewBinding> extends CoreActivity<VB> implements GeneratedComponentManagerHolder {
  Hilt_CardDetailsActivity(Function1<? super LayoutInflater, ? extends VB> inflate) {
    super(inflate);
    _initHiltInternal();
  }

  private void _initHiltInternal() {
    addOnContextAvailableListener(new OnContextAvailableListener() {
      @Override
      public void onContextAvailable(Context context) {
        inject();
      }
    });
  }
```

## Reproduce

`scripts/m3-views-mutations.py run V8`.
