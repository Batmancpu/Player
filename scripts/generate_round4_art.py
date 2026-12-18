#!/usr/bin/env python3
"""Generate deterministic, original artwork for Android visual tests."""
import pathlib
import struct
import sys
import zlib

W, H = 360, 600
GLYPHS = {
    "O": ["01110", "10001", "10001", "10001", "10001", "10001", "01110"],
    "R": ["11110", "10001", "10001", "11110", "10100", "10010", "10001"],
    "B": ["11110", "10001", "10001", "11110", "10001", "10001", "11110"],
    "I": ["11111", "00100", "00100", "00100", "00100", "00100", "11111"],
    "T": ["11111", "00100", "00100", "00100", "00100", "00100", "00100"],
}

def chunk(kind, data):
    return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xffffffff)

def artwork(kind):
    data = bytearray()
    for y in range(H):
        data.append(0)
        for x in range(W):
            if kind == "stripes":
                rgb = (240, 240, 240) if (x // 3) % 2 else (20, 20, 20)
            elif kind == "grid":
                rgb = (250, 250, 250) if x % 30 < 2 or y % 30 < 2 else (45, 80, 110)
            elif kind == "points":
                rgb = (255, 255, 255) if any(abs(x-a) < 3 and abs(y-b) < 3 for a,b in [(90,120),(260,300),(170,470)]) else (20, 35, 45)
            elif kind == "sky":
                rgb = (125 + y//8, 190 + y//16, 235 + y//32)
            else:
                rgb = (35 + y//7, 75 + y//8, 115 + y//9)
                if kind == "printed" and 360 <= y < 402 and 102 <= x < 258:
                    col, row = (x-102)//6, (y-360)//6
                    letter, cell = divmod(col, 6)
                    if letter < 5 and cell < 5 and GLYPHS["ORBIT"[letter]][row][cell] == "1":
                        rgb = (248, 226, 150)
            data.extend(rgb)
    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", W,H,8,2,0,0,0)) + chunk(b"IDAT", zlib.compress(data, 9)) + chunk(b"IEND", b"")

if __name__ == "__main__":
    dest = pathlib.Path(sys.argv[1])
    dest.mkdir(parents=True, exist_ok=True)
    for kind in ("printed", "clean", "stripes", "grid", "points", "sky", "gradient"):
        (dest / ("round4-" + kind + ".png")).write_bytes(artwork(kind))
