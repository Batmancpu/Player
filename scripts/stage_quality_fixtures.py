"""Generate deterministic, fictional Player quality data without network access."""
import argparse
import gzip
import hashlib
import json
from pathlib import Path
import struct
import zlib

SEED = 20261221
SIZES = {"tiny": (15, 100), "medium": (500, 10_000), "large": (10_000, 2_000_000)}


def digest(path):
    h = hashlib.sha256()
    with path.open("rb") as source:
        for chunk in iter(lambda: source.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def png(path, logo=False):
    width, height = (96, 24) if logo else (64, 96)
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xffffffff)
    colors = [(255, 0, 0, 255), (0, 255, 0, 255), (0, 0, 255, 255), (255, 255, 0, 255)]
    pixels = bytearray()
    for y in range(height):
        pixels.append(0)
        for x in range(width):
            color = colors[(y >= height // 2) * 2 + (x >= width // 2)]
            if logo and (x % 12 < 2 or y < 3 or y >= height - 3):
                color = (0, 0, 0, 0)
            pixels.extend(color)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)) +
                     chunk(b"IDAT", zlib.compress(bytes(pixels))) + chunk(b"IEND", b""))


def stage(output, size):
    count, scores = SIZES[size]
    output.mkdir(parents=True, exist_ok=True)
    if any(output.iterdir()):
        raise ValueError("Quality fixture directory must be empty")
    titles = []
    for i in range(count):
        titles.append({"key": f"synthetic-{i:05d}", "title": f"Fictional Title {i:05d}",
                       "kind": "series" if i in (12, 13, 14) else "movie",
                       "imdb": f"tt{SEED + i:09d}",
                       "editions": 2 if i in (0, 12) else 1,
                       "special": i == 14})
    (output / "titles.json").write_text(json.dumps(titles, sort_keys=True, separators=(",", ":")), encoding="utf-8")
    with (output / "ratings.tsv.gz").open("wb") as raw:
        with gzip.GzipFile(filename="", mode="wb", fileobj=raw, mtime=0) as out:
            out.write(b"tconst\taverageRating\tnumVotes\n")
            for start in range(0, scores, 4096):
                rows = (f"tt{SEED + i:09d}\t{1 + (i % 90) // 10}.{i % 10}\t{100 + i}\n"
                        for i in range(start, min(start + 4096, scores)))
                out.write("".join(rows).encode("ascii"))
    png(output / "poster.png")
    png(output / "logo.png", logo=True)
    manifest = {"seed": SEED, "size": size, "titles": count, "scoreRows": scores,
                "files": {p.name: digest(p) for p in sorted(output.iterdir())}}
    (output / "manifest.json").write_text(json.dumps(manifest, sort_keys=True, indent=2) + "\n", encoding="utf-8")
    return manifest


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path)
    parser.add_argument("--size", choices=SIZES, default="tiny")
    args = parser.parse_args()
    print(json.dumps(stage(args.output, args.size), sort_keys=True))
