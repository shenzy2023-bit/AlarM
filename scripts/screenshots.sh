#!/usr/bin/env bash
#
# AlarM screenshot helper: grabs a device screenshot and stores an optimized WebP for the README.
#
# Usage:
#   SERIAL=emulator-5554 ./scripts/screenshots.sh home
#   ./scripts/screenshots.sh theme-court-night            # auto-picks the first online device
#
# The file names consumed by README.md are listed in docs/assets/screenshots/README.md.
# Conversion needs Pillow (`python3 -m pip install pillow`); the RAW png is never committed.
set -euo pipefail
cd "$(dirname "$0")/.."

NAME="${1:-}"
if [[ -z "$NAME" ]]; then
    echo "usage: $0 <name>   (e.g. home, theme-amoled, mission-math)" >&2
    echo "known names:" >&2
    grep -oE '`[a-z0-9-]+\.webp`' docs/assets/screenshots/README.md | tr -d '`' | sed 's/^/  /' >&2
    exit 1
fi

SERIAL="${SERIAL:-$(adb devices | awk 'NR>1 && $2=="device"{print $1; exit}')}"
if [[ -z "${SERIAL:-}" ]]; then
    echo "error: no online device/emulator (set SERIAL=...)" >&2
    exit 1
fi

OUT="docs/assets/screenshots/${NAME%.*}.webp"
TMP="$(mktemp --suffix=.png)"
trap 'rm -f "$TMP"' EXIT
mkdir -p docs/assets/screenshots

adb -s "$SERIAL" exec-out screencap -p > "$TMP"

python3 - "$TMP" "$OUT" <<'PY'
import sys
try:
    from PIL import Image
except ImportError:
    sys.exit("Pillow is required for WebP conversion: python3 -m pip install pillow")

src, dst = sys.argv[1], sys.argv[2]
img = Image.open(src).convert("RGB")
if img.width > 720:
    img = img.resize((720, round(img.height * 720 / img.width)), Image.LANCZOS)
img.save(dst, "WEBP", quality=88, method=6)
PY

echo "saved $OUT ($(( $(stat -c%s "$OUT") / 1024 )) KB)"
