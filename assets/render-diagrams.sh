#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
CONFIG="$ROOT/config/mermaid.json"
PUPPETEER_CONFIG="$(mktemp -t puppeteer.XXXXXX).json"
trap 'rm -f "$PUPPETEER_CONFIG"' EXIT

CHROME="${CHROME_PATH:-}"
if [[ -z "$CHROME" && -x "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" ]]; then
  CHROME="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
fi

if [[ -n "$CHROME" ]]; then
  export PUPPETEER_SKIP_DOWNLOAD=1
  printf '{ "executablePath": "%s", "args": ["--no-sandbox", "--headless=new"] }\n' "$CHROME" > "$PUPPETEER_CONFIG"
else
  printf '{ "args": ["--no-sandbox"] }\n' > "$PUPPETEER_CONFIG"
fi

if [[ $# -gt 0 ]]; then
  files=("$@")
else
  files=()
  while IFS= read -r f; do files+=("$f"); done < <(find "$ROOT" -name '*.mmd' | sort)
fi

for src in "${files[@]}"; do
  out="${src%.mmd}.png"
  echo "render: ${src#$ROOT/} -> ${out#$ROOT/}"
  npx -y @mermaid-js/mermaid-cli@11 -q -i "$src" -o "$out" -c "$CONFIG" -p "$PUPPETEER_CONFIG" -b white -s 2
done
