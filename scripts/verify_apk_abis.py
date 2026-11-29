"""Check that each installable APK contains only its intended native ABIs."""

from __future__ import annotations

import sys
import zipfile
from collections import defaultdict
from pathlib import Path


def inspect_apk_abis(apk: Path) -> tuple[set[str], dict[str, tuple[int, int]]]:
    sizes: dict[str, list[int]] = defaultdict(lambda: [0, 0])
    with zipfile.ZipFile(apk) as archive:
        for entry in archive.infolist():
            parts = entry.filename.split("/")
            if len(parts) == 3 and parts[0] == "lib" and parts[2].endswith(".so"):
                sizes[parts[1]][0] += entry.file_size
                sizes[parts[1]][1] += entry.compress_size
    return set(sizes), {abi: (values[0], values[1]) for abi, values in sizes.items()}


def verify_apk_abis(apk: Path, expected: set[str]) -> dict[str, tuple[int, int]]:
    if not apk.is_file():
        raise ValueError(f"APK not found: {apk}")
    observed, sizes = inspect_apk_abis(apk)
    if not observed:
        raise ValueError(f"APK contains no native libraries: {apk}")
    if observed != expected:
        raise ValueError(
            f"Unexpected native ABIs in {apk}: expected {sorted(expected)}, observed {sorted(observed)}"
        )
    return sizes


def main() -> None:
    if len(sys.argv) != 3:
        raise SystemExit("Usage: verify_apk_abis.py APK comma-separated-expected-ABIs")
    apk = Path(sys.argv[1])
    expected = {abi.strip() for abi in sys.argv[2].split(",") if abi.strip()}
    if not expected:
        raise SystemExit("Expected ABI list cannot be empty")
    try:
        sizes = verify_apk_abis(apk, expected)
    except (OSError, zipfile.BadZipFile, ValueError) as error:
        raise SystemExit(str(error)) from error
    print(f"Verified {apk.stat().st_size} byte APK with native ABIs: {', '.join(sorted(sizes))}")
    for abi, (uncompressed, compressed) in sorted(sizes.items()):
        print(f"  {abi}: {compressed:,} compressed bytes; {uncompressed:,} uncompressed bytes")


if __name__ == "__main__":
    main()
