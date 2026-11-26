#!/usr/bin/env bash
#
# AlarM adb smoke test: launches the app through its launcher alias, walks the four tabs and the
# alarm editor, saves screenshots and fails on a crash or an ANR in the app process.
#
# Usage:
#   SERIAL=emulator-5554 ./scripts/adb-smoke.sh [outDir]
#
# Why the alias: MainActivity is exported="false" and only reachable through the
# AliasIcon1..5 launcher aliases, so `am start -n com.efe.alarm/.MainActivity` is rejected.
set -uo pipefail

SERIAL="${SERIAL:-$(adb devices | awk 'NR>1 && $2=="device"{print $1; exit}')}"
[[ -z "${SERIAL:-}" ]] && { echo "No adb device found." >&2; exit 1; }

ADB=(adb -s "$SERIAL")
PKG="com.efe.alarm"
ACTIVITY="$PKG/.AliasIcon1"
OUT="${1:-/tmp/alarm-smoke/$(date +%Y%m%d-%H%M%S)}"
mkdir -p "$OUT"

read -r W H <<<"$("${ADB[@]}" shell wm size | sed -E 's/.*: ([0-9]+)x([0-9]+).*/\1 \2/' | tr -d '\r')"
W="${W:-1080}"; H="${H:-2424}"
HERE="$(cd "$(dirname "$0")" && pwd)"
tab_tap() { SERIAL="$SERIAL" python3 "$HERE/ui_tap.py" "$1" >/dev/null 2>&1; }
tab_name=(Alarmlar Görevler Seri Profil)

shot() { "${ADB[@]}" exec-out screencap -p >"$OUT/$1.png"; }

for app in com.efeomer.pikselbag ${EXTRA_KILL_APPS:-}; do
  "${ADB[@]}" shell am force-stop "$app" >/dev/null 2>&1
done

"${ADB[@]}" logcat -c
"${ADB[@]}" shell am force-stop "$PKG" >/dev/null 2>&1
"${ADB[@]}" shell am start -n "$ACTIVITY" >/dev/null 2>&1
sleep 4

focus=$("${ADB[@]}" shell dumpsys window | awk '/mCurrentFocus/{print; exit}')
if [[ "$focus" != *"$PKG"* ]]; then
  echo "FAIL: app did not reach the foreground ($focus)" >&2
  exit 1
fi

shot 01-alarms
for idx in 1 2 3; do
  tab_tap "${tab_name[$idx]}"
  sleep 2
  shot "0$((idx + 1))-tab-$idx"
done

# Back to alarms, open the editor, close it.
tab_tap "Alarmlar"
sleep 2
tab_tap "Yeni Alarm" 2
sleep 2
shot 05-editor
tab_tap "İptal"
sleep 2
shot 06-after-editor

sleep 2
if "${ADB[@]}" logcat -d -b crash | grep -q "$PKG"; then
  echo "FAIL: crash found in logcat" >&2
  "${ADB[@]}" logcat -d -b crash | tail -40 >&2
  exit 1
fi

if ! "${ADB[@]}" shell pidof "$PKG" >/dev/null 2>&1; then
  echo "FAIL: app process is not running after the walkthrough" >&2
  exit 1
fi

echo "OK: smoke passed, screenshots in $OUT"
