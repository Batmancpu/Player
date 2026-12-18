#!/usr/bin/env python3
"""Print only explicitly named synthetic Round 3 captures for visual review."""
import base64
import pathlib
import sys

root = pathlib.Path(sys.argv[1])
for name in sys.argv[2:]:
    matches = list(root.rglob(name))
    if len(matches) != 1:
        raise SystemExit(f"Expected one synthetic capture {name}, found {len(matches)}")
    data = base64.b64encode(matches[0].read_bytes()).decode("ascii")
    print(f"ROUND3_IMAGE_BEGIN {name}", flush=True)
    for offset in range(0, len(data), 120):
        print(data[offset:offset + 120])
    print(f"ROUND3_IMAGE_END {name}", flush=True)
