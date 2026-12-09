#!/usr/bin/env bash
# M1: lines of Kotlin code per screen and in the shared reuse code, per module.
# Counts code lines only (no comments, no blank lines) with cloc.
# Usage: scripts/m1-boilerplate.sh [track]   (default track: views)
set -euo pipefail
cd "$(dirname "$0")/.."
track="${1:-views}"

count() { # $1 = path; prints Kotlin code lines (0 if none)
  cloc --quiet --csv --include-lang=Kotlin "$1" 2>/dev/null | awk -F, '$2=="Kotlin"{print $5}' | grep . || echo 0
}

screens=(SplashActivity HomeActivity CardDetailsActivity TransferActivity CardPickerFragment SettingsActivity)

printf "| Module | Reuse code | App class |"
for s in "${screens[@]}"; do printf " %s |" "${s%Activity}"; done
printf " Screens total | Median screen | All |\n|---|---|---|"
for _ in "${screens[@]}"; do printf -- "---|"; done
printf -- "---|---|---|\n"

for dir in "$track"/*/; do
  m=$(basename "$dir"); [ "$m" = common ] && continue
  src=$(find "$dir/src/main/kotlin" -type d -name screens -prune -exec dirname {} \;)
  reuse=$(count "$src/reuse"); app=$(count "$src/BenchApp.kt")
  row="| $m | $reuse | $app |"; total=0; values=()
  for s in "${screens[@]}"; do
    n=$(count "$src/screens/$s.kt"); row+=" $n |"; total=$((total + n)); values+=("$n")
  done
  median=$(printf "%s\n" "${values[@]}" | sort -n | awk '{a[NR]=$1} END{print (NR%2 ? a[(NR+1)/2] : (a[NR/2]+a[NR/2+1])/2)}')
  echo "$row $total | $median | $((reuse + app + total)) |"
done
