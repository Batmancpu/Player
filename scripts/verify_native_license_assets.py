#!/usr/bin/env python3
"""Ensure the pinned native playback libraries' license texts reach the APK."""

from pathlib import Path
import sys
import zipfile


APP_LICENSES = {
    "assets/licenses/APACHE_2_0.txt",
    "assets/licenses/DAV1D-COPYING.txt",
    "assets/licenses/FFMPEG-LGPL-2.1.txt",
    "assets/licenses/GPL-3.0.txt",
    "assets/licenses/DEPENDENCIES.md",
}

NEXTLIB_NATIVE_LICENSES = {
    "assets/native-dependencies/libass-0.17.5/COPYING",
    "assets/native-dependencies/freetype-2.14.1/docs/FTL.TXT",
    "assets/native-dependencies/fribidi-1.0.16/COPYING",
    "assets/native-dependencies/harfbuzz-14.4.0/COPYING",
    "assets/native-dependencies/fontconfig-2.16.0/COPYING",
    "assets/native-dependencies/expat-2.8.4/COPYING",
    "assets/native-dependencies/libunibreak-7.0/LICENCE",
}


def verify(apk: Path) -> None:
    if not apk.is_file():
        raise ValueError(f"APK does not exist: {apk}")
    try:
        with zipfile.ZipFile(apk) as archive:
            names = set(archive.namelist())
            missing = sorted((APP_LICENSES | NEXTLIB_NATIVE_LICENSES) - names)
            if missing:
                raise ValueError("APK is missing required playback license assets: " + ", ".join(missing))
            for name in APP_LICENSES | NEXTLIB_NATIVE_LICENSES:
                if len(archive.read(name)) < 200:
                    raise ValueError(f"License asset is unexpectedly short: {name}")
    except zipfile.BadZipFile as error:
        raise ValueError(f"Not a valid APK archive: {apk}") from error


def main() -> int:
    if len(sys.argv) != 2:
        print(f"Usage: {Path(sys.argv[0]).name} PATH_TO_APK", file=sys.stderr)
        return 2
    apk = Path(sys.argv[1])
    try:
        verify(apk)
    except (OSError, ValueError) as error:
        print(error, file=sys.stderr)
        return 1
    print(f"Verified {len(APP_LICENSES)} app notices and {len(NEXTLIB_NATIVE_LICENSES)} NextLib native notices in {apk}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
