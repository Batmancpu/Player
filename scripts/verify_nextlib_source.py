#!/usr/bin/env python3
"""Verify generated NextLib source is offline and shares the root AGP version."""

from pathlib import Path
import re
import sys

REQUIRED_LOCAL_DECODERS = frozenset(
    "vorbis opus flac alac pcm_mulaw pcm_alaw mp3 amrnb amrwb aac ac3 eac3 dca mlp truehd "
    "h264 hevc mpeg1video mpeg2video mpegvideo mpeg4 msmpeg4v1 msmpeg4v2 msmpeg4v3 "
    "vc1 wmv1 wmv2 wmv3 mjpeg h263 flv cinepak dvvideo vp8 vp9 libdav1d pgssub dvdsub dvbsub".split()
)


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

    decoder_lines = re.findall(r'(?m)^ENABLED_DECODERS="([^"]+)"$', text)
    if len(decoder_lines) != 1:
        raise ValueError("NextLib FFmpeg must define exactly one explicit local decoder allowlist")
    enabled_decoders = set(decoder_lines[0].split())
    missing_decoders = REQUIRED_LOCAL_DECODERS - enabled_decoders
    if missing_decoders:
        raise ValueError("NextLib local decoder allowlist is missing: " + ", ".join(sorted(missing_decoders)))

    enabled_protocols = [
        line.strip().removesuffix("\\").strip()
        for line in text.splitlines()
        if line.strip().startswith("--enable-protocol=")
    ]
    if enabled_protocols != ["--enable-protocol=file,pipe"]:
        raise ValueError("NextLib FFmpeg must enable only file and pipe protocols; found: " + repr(enabled_protocols))


def validate_android_plugin_alignment(catalog_path: Path, root_build_path: Path) -> None:
    if not catalog_path.is_file():
        raise ValueError(f"Generated NextLib version catalog does not exist: {catalog_path}")
    if not root_build_path.is_file():
        raise ValueError(f"Root Gradle build script does not exist: {root_build_path}")

    catalog_versions = re.findall(r'(?m)^agp = "([^"]+)"$', catalog_path.read_text(encoding="utf-8"))
    root_declarations = re.findall(
        r'id\("(com\.android\.(?:application|test))"\)\s+version\s+"([^"]+)"\s+apply false',
        root_build_path.read_text(encoding="utf-8"),
    )
    root_versions = dict(root_declarations)
    if (len(root_declarations) != 2 or
            set(root_versions) != {"com.android.application", "com.android.test"} or
            len(set(root_versions.values())) != 1):
        raise ValueError("Root app and benchmark must declare one matching Android Gradle Plugin version")
    if len(catalog_versions) != 1 or catalog_versions[0] != root_versions["com.android.application"]:
        raise ValueError(
            "Generated NextLib Android Gradle Plugin must match the root build: "
            f"catalog={catalog_versions!r}, root={root_versions!r}"
        )


def validate_legacy_video_codec_mapping(path: Path) -> None:
    if not path.is_file():
        raise ValueError(f"Generated NextLib FFmpeg codec map does not exist: {path}")

    text = path.read_text(encoding="utf-8")
    mapping = 'case "video/mp4v-es" -> "mpeg4";'
    if text.count(mapping) != 1:
        raise ValueError("Generated NextLib FFmpeg renderer must map MPEG-4 Part 2 to its bundled mpeg4 decoder")


def main() -> int:
    if len(sys.argv) != 5:
        print(
            f"Usage: {Path(sys.argv[0]).name} GENERATED_NEXTLIB_FFMPEG_SETUP "
            "GENERATED_NEXTLIB_VERSION_CATALOG ROOT_BUILD_GRADLE_KTS GENERATED_NEXTLIB_FFMPEG_CODEC_MAP",
            file=sys.stderr,
        )
        return 2
    try:
        validate_setup_script(Path(sys.argv[1]))
        validate_android_plugin_alignment(Path(sys.argv[2]), Path(sys.argv[3]))
        validate_legacy_video_codec_mapping(Path(sys.argv[4]))
    except (OSError, ValueError) as error:
        print(error, file=sys.stderr)
        return 1
    print("Verified generated NextLib source is offline, AGP-aligned, and maps MPEG-4 Part 2 to FFmpeg")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
