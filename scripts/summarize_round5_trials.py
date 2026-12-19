#!/usr/bin/env python3
"""Summarize matched Round 5 synthetic performance trials."""
import json
import pathlib
import statistics
import sys

PHASES = ("clean-30s", "20-toggles", "20-seeks", "10-long-drags", "20-menu-cycles",
          "playback-10min", "20-enter-exit")
METRICS = ("p50Ns", "p95Ns", "p99Ns", "worstNs", "missed", "total", "missingReports",
           "videoDrops", "pssKb", "nativeHeapBytes")

def summarize(root):
    data = {}
    for side in ("baseline", "candidate"):
        data[side] = []
        for trial in range(3):
            report = json.loads((root / f"{side}-{trial}.json").read_text())
            if report["side"] != side or report["trial"] != trial:
                raise ValueError("Mismatched trial identity")
            phases = {p["phase"]: p for p in report["phases"]}
            if set(phases) != set(PHASES):
                raise ValueError("Incomplete phases")
            if phases["clean-30s"]["elapsedMs"] < 30_000 or phases["playback-10min"]["elapsedMs"] < 600_000:
                raise ValueError("Incomplete playback window")
            data[side].append(phases)
    result = {}
    for phase in PHASES:
        result[phase] = {}
        for metric in METRICS:
            def values(side):
                return [(t[phase]["frames"] if metric in t[phase]["frames"] else t[phase])[metric]
                        for t in data[side]]
            before, after = values("baseline"), values("candidate")
            a, b = statistics.median(before), statistics.median(after)
            change = (b / a - 1) * 100 if a > 0 else None
            result[phase][metric] = {"baselineMedian": a, "candidateMedian": b,
                "baselineRange": [min(before), max(before)], "candidateRange": [min(after), max(after)],
                "changePercent": change, "reviewOverFivePercent": change is not None and change > 5}
    return result

if __name__ == "__main__":
    print(json.dumps(summarize(pathlib.Path(sys.argv[1])), indent=2))
