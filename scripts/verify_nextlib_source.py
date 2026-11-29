#!/usr/bin/env python3
"""Fail if the generated NextLib source build can enable network protocols."""

from pathlib import Path
import sys


def validate_setup_script(path: Path) -> None:
    if not path.is_file():
        raise ValueError(f"NextLib setup script does not exist: {path}")

    text = path.read_text(encoding="utf-8")
    required = (
        "FFMPEG_VERSION=9.0.3",
        "      --disable-network \\",
        "--enable-protocol=file,pipe",
    )
    missing = [needle for needle in required if needle not in text]
    if missing:
        raise ValueError("Hardened NextLib FFmpeg setup is missing: " + ", ".join(missing))

    forbidden = ("--enable-mbedtls", "MBEDTLS_VERSION=", "buildCmake mbedtls")
    found = [needle for needle in forbidden if needle in text]
    if "mbedtls" in text.casefold():
        found.append("mbedtls")
    if found:
        raise ValueError("NextLib FFmpeg setup re-enables a removed network/TLS path: " + ", ".join(found))

    enabled_protocols = [
        line.strip().removesuffix("\\").strip()
        for line in text.splitlines()
        if line.strip().startswith("--enable-protocol=")
    ]
    if enabled_protocols != ["--enable-protocol=file,pipe"]:
        raise ValueError("NextLib FFmpeg must enable only file and pipe protocols; found: " + repr(enabled_protocols))


def main() -> int:
    if len(sys.argv) != 2:
        print(f"Usage: {Path(sys.argv[0]).name} GENERATED_NEXTLIB_FFMPEG_SETUP", file=sys.stderr)
        return 2
    try:
        validate_setup_script(Path(sys.argv[1]))
    except (OSError, ValueError) as error:
        print(error, file=sys.stderr)
        return 1
    print("Verified generated NextLib source uses FFmpeg 9.0.3 with network protocols disabled")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
