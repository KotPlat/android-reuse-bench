# Android Reuse Bench

The same small Android app, built once for each way of sharing screen
behaviour, and measured the same way:

| | Approach |
|---|---|
| A | Template Method base class (`CoreActivity`) |
| B | Extension functions |
| C | Composition (property delegates, lifecycle callbacks and observers) |
| D | Interface mixins (interfaces with default methods) |

View track first, Compose track next. No approach is the favourite: every
claim needs a measurement from this repo or a primary source.

- [SPEC.md](SPEC.md): the app, the metrics, the rules
- [RESULTS.md](RESULTS.md): the numbers
- [findings/](findings): facts found while building, each with steps to reproduce

## Run

```
./gradlew assembleDebug
scripts/m1-boilerplate.sh
```
