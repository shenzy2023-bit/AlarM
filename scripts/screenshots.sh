#!/usr/bin/env bash
#
# AlarM screenshot helper: grabs a single device screenshot into docs/assets/screenshots/.
#
# Usage:
#   SERIAL=emulator-5554 ./scripts/screenshots.sh home
#   ./scripts/screenshots.sh theme-court-night          # auto-picks the first online device
#
# The file names consumed by README.md are listed in docs/assets/screenshots/README.md.
set -euo pipefail
cd "$(dirname "$0")/.."

NAME="${1:-}"
if [[ -z "$NAME" ]]; then
    echo "usage: $0 <name>   (e.g. home, theme-amoled, mission-math)" >&2
    echo "known names:" >&2
    grep -oE '`[a-z0-9-]+\.png`' docs/assets/screenshots/README.md | tr -d '`' | sed 's/^/  /' >&2
    exit 1
fi

SERIAL="${SERIAL:-$(adb devices | awk 'NR>1 && $2=="device"{print $1; exit}')}"
if [[ -z "${SERIAL:-}" ]]; then
    echo "error: no online device/emulator (set SERIAL=...)" >&2
    exit 1
fi

OUT="docs/assets/screenshots/${NAME%.png}.png"
mkdir -p docs/assets/screenshots
adb -s "$SERIAL" exec-out screencap -p > "$OUT"
echo "saved $OUT ($(stat -c%s "$OUT" 2>/dev/null || echo '?') bytes)"
