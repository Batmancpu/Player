#!/usr/bin/env bash
set -euo pipefail

# CI-only launch check for the release-optimized variant. Never uploads or publishes this APK.
apk_path="${1:?Usage: smoke_minified_app.sh path/to/app-benchmark.apk}"
package_name="com.mangoloads.player.benchmark"
ui_dump_path="/sdcard/brrplayer-minified-startup.xml"

if [[ ! -s "$apk_path" ]]; then
  echo "R8 smoke APK is missing or empty: $apk_path" >&2
  exit 1
fi

adb logcat -c
adb install -r "$apk_path"
adb shell am force-stop "$package_name"
adb shell monkey -p "$package_name" -c android.intent.category.LAUNCHER 1

for attempt in $(seq 1 40); do
  if adb shell uiautomator dump "$ui_dump_path" >/dev/null 2>&1 &&
      adb shell cat "$ui_dump_path" | tr -d '\r' | grep -Fq 'Choose library folder'; then
    echo "R8 optimized brrPlayer launched and displayed the first-run folder screen."
    exit 0
  fi
  sleep 1
done

echo "R8 optimized brrPlayer did not reach its first-run folder screen." >&2
adb shell dumpsys activity activities >&2 || true
adb logcat -d -s AndroidRuntime:E >&2 || true
exit 1
