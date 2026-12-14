"""Verify the built APK boundary; no private media or signing material is read."""
import os
import re
import subprocess
import sys

if len(sys.argv) not in (3, 4) or (len(sys.argv) == 4 and sys.argv[3] not in ("--benchmark", "--development")):
    raise SystemExit("Usage: verify_release_manifest.py APK AAPT2 [--benchmark|--development]")

apk, aapt = sys.argv[1:3]
kind = {"--benchmark": ("Benchmark", ".benchmark"), "--development": ("Development", ".dev")}
artifact_kind, suffix = kind[sys.argv[3]] if len(sys.argv) == 4 else ("Release", "")
expected_application_id = "com.mangoloads.player" + suffix

def dump(*args):
    return subprocess.run([aapt, "dump", *args, apk], check=True, capture_output=True, text=True).stdout

badging = dump("badging")
package = re.search(r"package: name='([^']+)' versionCode='(\d+)'", badging)
assert package and package[1] == expected_application_id, "Application identity changed"
assert int(package[2]) == int(os.environ["GITHUB_RUN_NUMBER"]), "Unexpected versionCode"
permissions = dump("permissions")
allowed = {
    "android.permission.INTERNET",
    "android.permission.ACCESS_NETWORK_STATE",  # Owner-approved subtitle-job network constraints only.
    "android.permission.MODIFY_AUDIO_SETTINGS",  # Explicit STREAM_MUSIC gesture only.
    expected_application_id + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
}
for line in permissions.splitlines():
    if line.startswith("uses-permission"):
        permission = re.search(r"name='([^']+)'", line)
        assert permission and permission[1] in allowed, "Unexpected production permission"
xml = dump("xmltree", "--file", "AndroidManifest.xml")
backup = re.search(r"(?:android:)?allowBackup(?:\(0x[0-9a-fA-F]+\))?\s*=\s*([^\n]+)", xml)
assert backup and re.fullmatch(
    r"(?:\(type 0x12\))?(?:0x0+|false)(?:\s+\(Raw: \"false\"\))?", backup[1].strip()
), "Backup must remain disabled; observed " + (backup[1].strip() if backup else "missing attribute")
print("Verified allowBackup representation:", backup[1].strip())
assert "fullBackupContent" in xml and "dataExtractionRules" in xml, "Explicit legacy/cloud/device-transfer backup rules must be attached"
print("Verified explicit legacy and modern backup-rule resources are attached.")
assert "SyntheticSafProvider" not in xml and "com.mangoloads.player.synthetic" not in xml, "Debug provider entered release"
print(f"{artifact_kind} manifest verified: stable identity/version, no broad storage, backup disabled, no debug provider.")
