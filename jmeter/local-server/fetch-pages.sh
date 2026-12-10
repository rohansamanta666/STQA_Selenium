#!/bin/zsh
# Downloads a local, static snapshot of the public pages JM-01/02/03 load, so the
# JMeter plans never send load to the real selenium.dev site.
#
# Usage: ./fetch-pages.sh   (run once before serve.sh; re-run any time to refresh)
set -e
cd "$(dirname "$0")"

CHROME="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
SITE_DIR="site"

mkdir -p "$SITE_DIR/documentation/webdriver/getting_started"
mkdir -p "$SITE_DIR/documentation/webdriver/bidi"
mkdir -p "$SITE_DIR/selenium/web"

echo "Fetching documentation homepage..."
"$CHROME" --headless=new --disable-gpu --dump-dom \
  "https://www.selenium.dev/documentation/" --virtual-time-budget=8000 2>/dev/null \
  > "$SITE_DIR/documentation/index.html"

echo "Fetching WebDriver page..."
"$CHROME" --headless=new --disable-gpu --dump-dom \
  "https://www.selenium.dev/documentation/webdriver/" --virtual-time-budget=8000 2>/dev/null \
  > "$SITE_DIR/documentation/webdriver/index.html"

echo "Fetching Getting Started page..."
"$CHROME" --headless=new --disable-gpu --dump-dom \
  "https://www.selenium.dev/documentation/webdriver/getting_started/" --virtual-time-budget=8000 2>/dev/null \
  > "$SITE_DIR/documentation/webdriver/getting_started/index.html"

echo "Fetching WebDriver BiDi page..."
"$CHROME" --headless=new --disable-gpu --dump-dom \
  "https://www.selenium.dev/documentation/webdriver/bidi/" --virtual-time-budget=8000 2>/dev/null \
  > "$SITE_DIR/documentation/webdriver/bidi/index.html"

echo "Fetching web-form.html (static practice page)..."
curl -s -L "https://www.selenium.dev/selenium/web/web-form.html" -o "$SITE_DIR/selenium/web/web-form.html"

echo "Done. Static snapshot saved under $SITE_DIR/"
