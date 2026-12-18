#!/usr/bin/env python3
"""Summarize paired, same-device synthetic frame measurements."""
import json
import pathlib
import statistics
import sys

def summarize(root):
    data = {}
    for side in ("baseline", "candidate"):
        trials = [json.loads((root / f"{side}-{i}-metrics.json").read_text()) for i in range(3)]
        if any(t["navigationCycles"] != 30 or t["dockScrubs"] != 20 for t in trials):
            raise ValueError("Incomplete trial")
        data[side] = trials
    dimensions = {(t["widthPx"], t["heightPx"]) for trials in data.values() for t in trials}
    if len(dimensions) != 1:
        raise ValueError("Unmatched device dimensions")
    report = {}
    for metric in ("p50Ms", "p95Ms", "p99Ms", "worstMs", "pssBeforeKiB", "pssAfterKiB",
                   "nativeBeforeBytes", "nativeAfterBytes"):
        a, b = ([t[metric] for t in data[side]] for side in ("baseline", "candidate"))
        before, after = statistics.median(a), statistics.median(b)
        delta = (after / before - 1) * 100 if before else None
        report[metric] = {"baselineMedian": before, "candidateMedian": after,
                          "baselineRange": [min(a), max(a)], "candidateRange": [min(b), max(b)],
                          "changePercent": delta, "reviewOverFivePercent": delta is not None and delta > 5}
    return report

if __name__ == "__main__":
    print(json.dumps(summarize(pathlib.Path(sys.argv[1])), indent=2))
