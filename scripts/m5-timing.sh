#!/bin/zsh
# M5 run time (SPEC.md, "M5 protocol"): per test class, from the JUnit XML
# report, 1 warm-up then 5 measured runs of testDebugUnitTest --rerun.
cd "$(dirname "$0")/.."
out=${1:-build/m5-timing.tsv}
printf 'app\trun\tclass\ttests\tseconds\n' > $out
for m in views:a-base-class views:b-extensions views:c-composition views:d-mixins \
         compose:a-templates compose:b-extensions compose:c-composition compose:d-mixins; do
  dir=${m/://}/build/test-results/testDebugUnitTest
  for run in 0 1 2 3 4 5; do
    ./gradlew --max-workers=2 -q ":${m}:testDebugUnitTest" --rerun > /dev/null 2>&1 || echo "FAILED $m $run"
    [[ $run == 0 ]] && continue
    for f in $dir/TEST-*.xml; do
      python3 -c 'import re,sys; s=open(sys.argv[1]).read(); m=re.search(r"<testsuite name=\"([^\"]+)\" tests=\"(\d+)\".*?time=\"([0-9.]+)\"", s); print(sys.argv[2], sys.argv[3], m.group(1).split(".")[-1], m.group(2), m.group(3), sep="\t")' $f $m $run >> $out
    done
  done
done
echo done
