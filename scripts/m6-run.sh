#!/bin/zsh
# M6 build cost. Close Android Studio and the emulator first; leave the Mac idle.
# Takes about 2 to 3 hours. Results: build/m6/ (profiler) and build/m6/kotlin-reports/.
set -e
cd "$(dirname "$0")/.."
${ADB:-$HOME/Library/Android/sdk/platform-tools/adb} emu kill 2>/dev/null || true
./gradlew --stop
mkdir -p build/m6
gradle-profiler --benchmark --project-dir . --gradle-user-home "$HOME/.gradle" --scenario-file scripts/m6-build.scenarios --output-dir build/m6/profiler

# Recompiled Kotlin classes after a change to the shared file (one run each).
typeset -A shared
shared[views:a-base-class]="views/a-base-class/src/main/kotlin/io/github/kotplat/reusebench/views/a/reuse/CoreActivity.kt"
shared[views:b-extensions]="views/b-extensions/src/main/kotlin/io/github/kotplat/reusebench/views/b/reuse/ScreenSetup.kt"
shared[views:c-composition]="views/c-composition/src/main/kotlin/io/github/kotplat/reusebench/views/c/reuse/ViewBindingDelegates.kt"
shared[views:d-mixins]="views/d-mixins/src/main/kotlin/io/github/kotplat/reusebench/views/d/reuse/EdgeToEdgeScreen.kt"
shared[compose:a-templates]="compose/a-templates/src/main/kotlin/io/github/kotplat/reusebench/compose/a/reuse/BaseViewModel.kt"
shared[compose:b-extensions]="compose/b-extensions/src/main/kotlin/io/github/kotplat/reusebench/compose/b/reuse/ViewModelExtensions.kt"
shared[compose:c-composition]="compose/c-composition/src/main/kotlin/io/github/kotplat/reusebench/compose/c/reuse/ScreenStatus.kt"
shared[compose:d-mixins]="compose/d-mixins/src/main/kotlin/io/github/kotplat/reusebench/compose/d/reuse/HasScreenStatus.kt"
for module file in ${(kv)shared}; do
  ./gradlew --max-workers=2 -q ":${module}:assembleDebug"
  cp "$file" "$file.bak"
  printf '\nprivate fun m6Probe() = Unit\n' >> "$file"
  ./gradlew --max-workers=2 -q ":${module}:assembleDebug" -Pkotlin.build.report.output=file \
    -Pkotlin.build.report.file.output_dir="$PWD/build/m6/kotlin-reports/${module/:/-}"
  mv "$file.bak" "$file"
done
echo "M6 done. Results in build/m6/"
