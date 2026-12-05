#!/usr/bin/env python3
"""Create and check the exact native payload consumed by Player CI builds."""
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import struct

LIBRARIES = {"avcodec", "avformat", "avutil", "swresample", "swscale", "ass"}
MACHINE = {"arm64-v8a": 183, "x86_64": 62, "armeabi-v7a": 40, "x86": 3}
MANIFEST = "brrplayer-native-manifest.json"


def inventory(root: Path, abis: list[str]) -> dict[str, str]:
    if not root.is_dir() or not abis or len(set(abis)) != len(abis) or not set(abis) <= MACHINE.keys():
        raise ValueError("Invalid native payload directory or ABI set")
    if {entry.name for entry in (root / "lib").iterdir()} != set(abis):
        raise ValueError("Unexpected native payload ABI set")
    if {entry.name for entry in (root / "include").iterdir()} != set(abis):
        raise ValueError("Unexpected native header ABI set")
    for abi in abis:
        for library in LIBRARIES:
            path = root / "lib" / abi / f"lib{library}.so"
            with path.open("rb") as stream:
                header = stream.read(20)
            if len(header) != 20 or header[:4] != b"\x7fELF" or header[5] != 1:
                raise ValueError(f"Invalid ELF payload {path.name}")
            if struct.unpack_from("<H", header, 18)[0] != MACHINE[abi]:
                raise ValueError(f"Wrong ABI for {path.name}")
        for header in ("ass/ass.h", "libavcodec/avcodec.h"):
            if not (root / "include" / abi / header).is_file():
                raise ValueError(f"Missing header {header}")
    files = {}
    license_count = 0
    for path in sorted(root.rglob("*")):
        relative = path.relative_to(root)
        if path.is_symlink():
            raise ValueError(f"Unexpected symbolic link {relative}")
        if path.is_dir():
            continue
        if relative.as_posix() == MANIFEST:
            continue
        if not path.is_file() or relative.parts[0] not in {"include", "lib", "licenses"}:
            raise ValueError(f"Unexpected native payload file {relative}")
        with path.open("rb") as stream:
            files[relative.as_posix()] = hashlib.file_digest(stream, "sha256").hexdigest()
        license_count += relative.parts[0] == "licenses"
    if license_count != 7:
        raise ValueError(f"Expected seven native notices, got {license_count}")
    return files


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("mode", choices=("record", "verify", "install"))
    parser.add_argument("path", type=Path)
    parser.add_argument("--key", required=True)
    parser.add_argument("--abis", required=True)
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    root = args.path
    abis = args.abis.replace(",", " ").split()
    try:
        expected = {"key": args.key, "abis": abis, "files": inventory(root, abis)}
        manifest = root / MANIFEST
        if args.mode == "record":
            manifest.write_text(json.dumps(expected, sort_keys=True) + "\n", encoding="utf-8")
        elif json.loads(manifest.read_text(encoding="utf-8")) != expected:
            raise ValueError("Native payload content or source fingerprint mismatch")
        if args.mode == "install":
            if args.output is None or args.output.resolve() == root.resolve():
                raise ValueError("Native install requires a distinct destination")
            if args.output.exists():
                shutil.rmtree(args.output)
            shutil.copytree(root, args.output, ignore=shutil.ignore_patterns(MANIFEST))
    except (OSError, ValueError) as error:
        raise SystemExit(f"Native payload rejected: {error}") from error
    print(f"Native payload {args.mode}: {' + '.join(abis)}, {len(expected['files'])} files")


if __name__ == "__main__":
    main()
