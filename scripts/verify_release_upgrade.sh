#!/usr/bin/env bash
set -euo pipefail

previous_apk="${1:?Usage: verify_release_upgrade.sh previous-release.apk current-release.apk}"
current_apk="${2:?Usage: verify_release_upgrade.sh previous-release.apk current-release.apk}"
aapt="${AAPT:?Set AAPT to Android build-tools aapt}"
apksigner="${APKSIGNER:?Set APKSIGNER to Android build-tools apksigner}"
package="com.mangoloads.player"

apk_identity() {
  local output
  output="$("$aapt" dump badging "$1" | head -n 1)"
  local found_package found_version
  found_package="$(sed -n "s/^package: name='\([^']*\)'.*/\1/p" <<<"$output")"
  found_version="$(sed -n "s/.*versionCode='\([^']*\)'.*/\1/p" <<<"$output")"
  [[ "$found_package" == "$package" && "$found_version" =~ ^[0-9]+$ ]] || {
    echo "Unexpected APK identity: $output" >&2
    return 1
  }
  printf '%s\n' "$found_version"
}

old_version="$(apk_identity "$previous_apk")"
new_version="$(apk_identity "$current_apk")"
if (( old_version >= new_version )); then
  echo "Upgrade version must increase: old=$old_version new=$new_version" >&2
  exit 1
fi
old_cert="$("$apksigner" verify --print-certs "$previous_apk" | awk '/certificate SHA-256 digest:/ {print tolower($NF); exit}')"
new_cert="$("$apksigner" verify --print-certs "$current_apk" | awk '/certificate SHA-256 digest:/ {print tolower($NF); exit}')"
if [[ -z "$old_cert" || "$old_cert" != "$new_cert" ]]; then
  echo "Previous and current APK must use the same signing certificate." >&2
  exit 1
fi

ui_dump=/sdcard/brrplayer-release-upgrade.xml
await_first_run_folder_screen() {
  for attempt in $(seq 1 60); do
    adb shell rm -f "$ui_dump"
    if adb shell uiautomator dump "$ui_dump" >/dev/null 2>&1 &&
      adb shell cat "$ui_dump" 2>/dev/null | tr -d '\r' | grep -Fq 'Choose library folder'; then
      return 0
    fi
    sleep 1
  done
  echo "Package $package did not reach the folder-selection screen." >&2
  adb shell dumpsys activity activities >&2 || true
  adb logcat -d -s AndroidRuntime:E >&2 || true
  return 1
}

assert_arm64_install() {
  local info
  info="$(adb shell dumpsys package "$package" | tr -d '\r')"
  if ! grep -Eq '^[[:space:]]*primaryCpuAbi=arm64-v8a([[:space:]]|$)' <<< "$info"; then
    echo "Package $package did not select ARM64 native code." >&2
    return 1
  fi
}

launch_player() {
  # A launcher ANR can remain focused even when MainActivity is resumed.
  adb shell am force-stop com.google.android.apps.nexuslauncher
  timeout 30 adb shell am start -W -n "$package/.MainActivity"
}

adb uninstall "$package" >/dev/null 2>&1 || true
adb install "$previous_apk"
assert_arm64_install
launch_player
await_first_run_folder_screen
echo "Previous signed release $old_version clean-installed and opened folder selection."

adb install -r "$current_apk"
assert_arm64_install
installed_version="$(adb shell dumpsys package "$package" | sed -n 's/.*versionCode=\([0-9]*\).*/\1/p' | head -n 1 | tr -d '\r')"
if [[ "$installed_version" != "$new_version" ]]; then
  echo "Updated package reports versionCode=$installed_version; expected $new_version." >&2
  exit 1
fi
adb shell am force-stop "$package"
launch_player
await_first_run_folder_screen
echo "Signed update $old_version -> $new_version installed in place and launched successfully."
