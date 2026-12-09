#!/usr/bin/env bash
# M1: lines of Kotlin code per module, split into reuse code, app shell,
# ViewModels and screens. Code lines only (no comments, no blank lines),
# counted with cloc. Imports count as code.
# Usage: scripts/m1-boilerplate.sh views|compose
set -euo pipefail
cd "$(dirname "$0")/.."
track="${1:-views}"

count() { # Kotlin code lines in the given files (0 if none)
  [ "$#" -eq 0 ] && { echo 0; return; }
  cloc --quiet --csv --include-lang=Kotlin "$@" 2>/dev/null | awk -F, '$2=="Kotlin"{print $5}' | grep . || echo 0
}

median() { sort -n | awk '{a[NR]=$1} END{print (NR%2 ? a[(NR+1)/2] : (a[NR/2]+a[NR/2+1])/2)}'; }

echo "| Module | Reuse code | App shell | ViewModels | Screens | Median screen | Total |"
echo "|---|---|---|---|---|---|---|"
for dir in "$track"/*/; do
  m=$(basename "$dir"); [ "$m" = common ] && continue
  src=$(find "$dir/src/main/kotlin" -type d -name screens -prune -exec dirname {} \;)
  reuse=$(count "$src/reuse")
  shell=$(count $(find "$src" -maxdepth 1 -name '*.kt'))
  vms=$(count $(find "$src/screens" -name '*ViewModel.kt'))
  screen_files=$(find "$src/screens" -name '*.kt' ! -name '*ViewModel.kt' | sort)
  screens=$(count $screen_files)
  med=$(for f in $screen_files; do count "$f"; done | median)
  echo "| $m | $reuse | $shell | $vms | $screens | $med | $((reuse + shell + vms + screens)) |"
done
