#!/bin/zsh
# M7 cold startup (SPEC.md, "M7 protocol"), on whatever device adb sees.
cd "$(dirname "$0")/.."
ADB=${ADB:-adb}
out=${1:-build/m7-startup}; mkdir -p $out
for spec in views:a-base-class:views.a views:b-extensions:views.b views:c-composition:views.c views:d-mixins:views.d \
            compose:a-templates:compose.a compose:b-extensions:compose.b compose:c-composition:compose.c compose:d-mixins:compose.d; do
  track=${spec%%:*}; rest=${spec#*:}; module=${rest%%:*}; suffix=${rest#*:}
  pkg=io.github.kotplat.reusebench.$suffix
  ./gradlew --max-workers=2 -q ":${track}:${module}:assembleBenchmark"
  $ADB install -r ${track}/${module}/build/outputs/apk/benchmark/*.apk > /dev/null
  rm -rf benchmark/build/outputs/connected_android_test_additional_output
  ./gradlew --max-workers=2 -q :benchmark:connectedBenchmarkAndroidTest \
    -Pandroid.testInstrumentationRunnerArguments.targetPackage=$pkg > $out/${suffix}.log 2>&1 || echo "FAILED $pkg"
  find benchmark/build/outputs/connected_android_test_additional_output -name '*benchmarkData.json' -exec cp {} $out/${suffix}.json \;
  echo "done $pkg"
done
