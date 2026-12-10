#!/bin/zsh
# Runs JM-01, JM-02, JM-03 against the LOCAL mirror server, producing a .jtl
# results file and an HTML dashboard report for each plan. Fails (non-zero
# exit) if any JMeter assertion failed in any plan - used by Jenkins too.
#
# Usage: ./run-jmeter-tests.sh
set -e
cd "$(dirname "$0")"

PORT=8099
SERVER_DIR="local-server"

if [ ! -d "$SERVER_DIR/site/documentation" ]; then
  echo "Local site snapshot not found - fetching it first..."
  (cd "$SERVER_DIR" && ./fetch-pages.sh)
fi

echo "Starting local server on port $PORT..."
python3 -m http.server "$PORT" --bind 127.0.0.1 --directory "$SERVER_DIR/site" > /tmp/jmeter-local-server.log 2>&1 &
SERVER_PID=$!
trap "echo 'Stopping local server (pid '$SERVER_PID')'; kill $SERVER_PID 2>/dev/null" EXIT

sleep 1

OVERALL_FAILED=0

for plan in JM-01-homepage-5users JM-02-sequence-10users JM-03-mixed-20users; do
  echo ""
  echo "=== Running $plan ==="
  rm -rf "results/$plan"
  mkdir -p "results/$plan"

  jmeter -n -t "$plan.jmx" \
    -l "results/$plan/$plan.jtl" \
    -j "results/$plan/jmeter.log" \
    -e -o "results/$plan/html-report" \
    || OVERALL_FAILED=1

  echo "--- $plan: assertion failures in .jtl ---"
  FAIL_COUNT=$(awk -F',' 'NR>1 && $8=="false"' "results/$plan/$plan.jtl" | wc -l | tr -d ' ')
  echo "Failed samples: $FAIL_COUNT"
  if [ "$FAIL_COUNT" != "0" ]; then
    OVERALL_FAILED=1
  fi
done

echo ""
echo "=== All plans executed. Reports are under jmeter/results/<plan>/html-report/index.html ==="

if [ "$OVERALL_FAILED" != "0" ]; then
  echo "One or more JMeter assertions FAILED." >&2
  exit 1
fi

echo "All JMeter assertions passed."
