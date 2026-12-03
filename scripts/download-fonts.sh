#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
FONT_DIR="$ROOT/app/src/main/res/font"
LICENSE_DIR="$ROOT/LICENSES"
BASE_URL="https://raw.githubusercontent.com/rastikerdar/vazirmatn/v33.003"

mkdir -p "$FONT_DIR" "$LICENSE_DIR"
curl --fail --location --retry 3 --silent --show-error \
  "$BASE_URL/fonts/ttf/Vazirmatn-Regular.ttf" \
  --output "$FONT_DIR/vazirmatn_regular.ttf"
curl --fail --location --retry 3 --silent --show-error \
  "$BASE_URL/fonts/ttf/Vazirmatn-Medium.ttf" \
  --output "$FONT_DIR/vazirmatn_medium.ttf"
curl --fail --location --retry 3 --silent --show-error \
  "$BASE_URL/fonts/ttf/Vazirmatn-Bold.ttf" \
  --output "$FONT_DIR/vazirmatn_bold.ttf"
curl --fail --location --retry 3 --silent --show-error \
  "$BASE_URL/OFL.txt" \
  --output "$LICENSE_DIR/Vazirmatn-OFL.txt"

for font in "$FONT_DIR"/*.ttf; do
  test -s "$font"
done

echo "Vazirmatn regular, medium and bold fonts are ready."
