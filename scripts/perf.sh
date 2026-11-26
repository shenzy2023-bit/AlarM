#!/usr/bin/env bash
#
# AlarM performance harness (emulator or physical device).
#
# Measures the numbers that actually regressed in review:
#   1. cold start (3 runs, median)
#   2. idle frame production per tab (should be ~0 once entry pulses settle)
#   3. idle frame production after opening/closing the alarm editor (regression guard for the
#      "leaked tab keeps ticking" bug)
#   4. total PSS
#
# Usage:
#   SERIAL=emulator-5554 ./scripts/perf.sh
#   ./scripts/perf.sh --check     # exit 1 when a budget is exceeded
#
# Budgets come from docs/perf/README.md.
set -uo pipefail

SERIAL="${SERIAL:-$(adb devices | awk 'NR>1 && $2=="device"{print $1; exit}')}"
if [[ -z "${SERIAL:-}" ]]; then
  echo "No adb device found." >&2
  exit 1
fi

ADB=(adb -s "$SERIAL")
PKG="com.efe.alarm"
ACTIVITY="$PKG/.AliasIcon1"
SETTLE="${SETTLE:-9}"      # let entry pulses finish before counting idle frames
IDLE_WINDOW="${IDLE_WINDOW:-5}"
CHECK=0
[[ "${1:-}" == "--check" ]] && CHECK=1

# Apps that steal focus on shared devices (add your own with EXTRA_KILL_APPS="a b").
KILL_APPS="com.efeomer.pikselbag ${EXTRA_KILL_APPS:-}"

read -r W H <<<"$("${ADB[@]}" shell wm size | sed -E 's/.*: ([0-9]+)x([0-9]+).*/\1 \2/' | tr -d '\r')"
W="${W:-1080}"; H="${H:-2424}"

HERE="$(cd "$(dirname "$0")" && pwd)"
# Navigate by text: a missed coordinate tap would silently measure the previous tab.
tab_tap() { SERIAL="$SERIAL" python3 "$HERE/ui_tap.py" "$1" >/dev/null 2>&1; }
tab_name=(Alarmlar Görevler Seri Profil)

pass=0; fail=0
note() { printf '%s\n' "$*"; }
check_leq() { # name value budget
  local name="$1" value="$2" budget="$3"
  if (( $(awk -v v="$value" -v b="$budget" 'BEGIN{print (v<=b)?1:0}') )); then
    pass=$((pass + 1))
  else
    fail=$((fail + 1))
    note "  ✗ $name = $value (budget ≤ $budget)"
  fi
}

for app in $KILL_APPS; do
  "${ADB[@]}" shell am force-stop "$app" >/dev/null 2>&1
done

launch_fresh() {
  "${ADB[@]}" shell am force-stop "$PKG" >/dev/null 2>&1
  sleep 1
  "${ADB[@]}" shell am start -n "$ACTIVITY" >/dev/null 2>&1
  sleep 4
}

frames_for() { # seconds
  local secs="$1"
  "${ADB[@]}" shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
  sleep "$secs"
  "${ADB[@]}" shell dumpsys gfxinfo "$PKG" 2>/dev/null \
    | awk '/Total frames rendered/{print $4; exit}'
}

pss_mb() {
  "${ADB[@]}" shell dumpsys meminfo "$PKG" 2>/dev/null \
    | awk '/TOTAL PSS:/{gsub(",","",$3); print int($3/1024); exit}'
}

note "AlarM perf report — device $SERIAL ($W x $H)"

# ---------------------------------------------------------------------------
note ""
note "== Cold start =="
starts=()
for _ in 1 2 3; do
  "${ADB[@]}" shell am force-stop "$PKG" >/dev/null 2>&1
  sleep 1
  t=$("${ADB[@]}" shell am start -W -n "$ACTIVITY" 2>/dev/null | awk -F': ' '/TotalTime/{print $2; exit}' | tr -d '\r')
  [[ -n "$t" ]] && starts+=("$t")
  sleep 2
done
if ((${#starts[@]})); then
  median=$(printf '%s\n' "${starts[@]}" | sort -n | awk '{a[NR]=$1} END{print a[int((NR+1)/2)]}')
  note "  runs: ${starts[*]} ms · median: ${median} ms"
  # Debug builds cannot meet the release budget; only warn here.
  (( median <= 1500 )) || note "  ! debug median above 1500 ms — measure assembleRelease before optimising"
fi

# ---------------------------------------------------------------------------
note ""
note "== Idle frames (${IDLE_WINDOW}s window, ${SETTLE}s settle) =="
launch_fresh
declare -A idle
tabs=(ALARMS MISSIONS STREAK PROFILE)
for idx in 0 1 2 3; do
  name=${tabs[$idx]}
  if (( idx > 0 )); then
    tab_tap "${tab_name[$idx]}"
  fi
  sleep "$SETTLE"
  idle[$name]=$(frames_for "$IDLE_WINDOW")
  note "  $name: ${idle[$name]:-?} frames"
done

# ---------------------------------------------------------------------------
note ""
note "== Editor open/close regression =="
launch_fresh
for _ in 1 2 3 4 5; do
  tab_tap "Yeni Alarm"
  sleep 1.2
  tab_tap "İptal"
  sleep 1.2
done
tab_tap "Görevler"
sleep "$SETTLE"
after_editor=$(frames_for "$IDLE_WINDOW")
note "  MISSIONS after 5x editor: ${after_editor:-?} frames"

# ---------------------------------------------------------------------------
note ""
note "== Memory =="
pss=$(pss_mb)
note "  PSS: ${pss:-?} MB"

# ---------------------------------------------------------------------------
note ""
note "== Budget check =="
# ALARMS is measured for information only: the live clock animates the seconds digit.
check_leq "idle MISSIONS" "${idle[MISSIONS]:-999}" 2
check_leq "idle PROFILE" "${idle[PROFILE]:-999}" 2
check_leq "idle after editor" "${after_editor:-999}" 2
check_leq "PSS (MB)" "${pss:-999}" 160
note "  passed: $pass, failed: $fail"
[[ $CHECK -eq 1 && $fail -gt 0 ]] && exit 1
exit 0
