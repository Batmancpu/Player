#!/usr/bin/env python3
"""Summarize paired opt-in Android frame-stage measurements."""
import json
import pathlib
import statistics
import sys

root = pathlib.Path(sys.argv[1])
reports = {}
for side in ("baseline", "candidate"):
    reports[side] = []
    for trial in range(3):
        report = json.loads((root / f"{side}-{trial}.json").read_text())
        assert report["side"] == side and report["trial"] == trial
        assert len(report["phases"]) == 1 and report["phases"][0]["phase"] == "10-long-drags"
        reports[side].append(report["phases"][0])
result = {}
for stage in reports["baseline"][0]["stages"]:
    result[stage] = {}
    for metric in ("p50Ns", "p95Ns", "p99Ns", "total"):
        result[stage][metric] = {}
        for side, trials in reports.items():
            values = [trial["stages"][stage][metric] for trial in trials]
            result[stage][metric][side] = {
                "median": statistics.median(values), "range": [min(values), max(values)]
            }
print(json.dumps(result, indent=2))
