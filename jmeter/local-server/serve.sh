#!/bin/zsh
# Serves the static snapshot fetched by fetch-pages.sh on http://localhost:8099
# so JMeter plans JM-01/02/03 only ever hit this local server.
set -e
cd "$(dirname "$0")/site"
PORT="${1:-8099}"
echo "Serving $(pwd) on http://localhost:$PORT (Ctrl+C to stop)"
exec python3 -m http.server "$PORT" --bind 127.0.0.1
