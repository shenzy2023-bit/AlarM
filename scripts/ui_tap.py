#!/usr/bin/env python3
"""Tap a UI element by its (visible) text using uiautomator bounds.

Coordinate-only taps are fragile: a missed tap leaves the app on the previous screen and any
idle-frame measurement silently measures the wrong tab (this produced a false "render loop"
during the performance review). Always navigate by text in scripts.

Usage:
    SERIAL=emulator-5554 scripts/ui_tap.py "Görevler"
    SERIAL=emulator-5554 scripts/ui_tap.py "Yeni Alarm" 2   # 2nd match
Exit code 1 when the text is not on screen.
"""
import os
import re
import subprocess
import sys


def adb(*args: str) -> str:
    cmd = ["adb"]
    if os.environ.get("SERIAL"):
        cmd += ["-s", os.environ["SERIAL"]]
    return subprocess.run(cmd + list(args), capture_output=True, text=True).stdout


def main() -> int:
    if len(sys.argv) < 2:
        print(__doc__)
        return 2
    needle = sys.argv[1].lower()
    index = int(sys.argv[2]) - 1 if len(sys.argv) > 2 else 0

    package = os.environ.get("ALARM_PKG", "com.efe.alarm")
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    xml = adb("exec-out", "cat", "/sdcard/ui.xml")
    if package not in xml:
        print(f"ui_tap: foreground is not {package}", file=sys.stderr)
        return 1

    hits = []
    for m in re.finditer(
        r'text="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', xml
    ):
        text = m.group(1)
        if needle in text.lower():
            x = (int(m.group(2)) + int(m.group(4))) // 2
            y = (int(m.group(3)) + int(m.group(5))) // 2
            hits.append((text, x, y))

    if not hits:
        print(f"ui_tap: '{needle}' not found", file=sys.stderr)
        return 1

    text, x, y = hits[min(index, len(hits) - 1)]
    adb("shell", "input", "tap", str(x), str(y))
    print(f"tapped {text!r} at {x},{y}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
