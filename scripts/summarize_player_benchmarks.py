"""Summarize paired AndroidX benchmark JSON without retaining device identifiers or paths."""
import argparse
import json
import math
import re
import statistics
from pathlib import Path

SCENARIOS = {
    "coldStartFromSavedLibrary", "warmStartFromSavedLibrary",
    "libraryScrollWithGlassEnabled", "libraryScrollWithGlassDisabled",
    "titleDetailsTransitionWithGlassEnabled", "titleDetailsTransitionWithGlassDisabled",
    "playerSeekingWithGlassEnabled", "playerSeekingWithGlassDisabled",
}
METRICS = {
    "timeToInitialDisplayMs": "ms", "timeToFullDisplayMs": "ms",
    "frameDurationCpuMs": "ms", "frameOverrunMs": "ms",
    "memoryHeapSizeKb": "kB", "memoryRssAnonKb": "kB",
    "memoryRssAnonFileKb": "kB", "memoryGpuKb": "kB",
    "memoryHeapSizeMaxKb": "kB", "memoryRssAnonMaxKb": "kB",
    "memoryRssAnonFileMaxKb": "kB", "memoryGpuMaxKb": "kB",
}


def quantile(values, q):
    return sorted(values)[max(0, math.ceil(len(values) * q) - 1)]


def numbers(value):
    if isinstance(value, list):
        for item in value:
            yield from numbers(item)
    elif type(value) in (int, float) and math.isfinite(value):
        yield value


def read_metrics(path):
    data = json.loads(path.read_text())
    output = {}
    for bench in data.get("benchmarks", []):
        name = bench.get("name", "")
        if name not in SCENARIOS:
            continue
        for group in ("metrics", "sampledMetrics"):
            for metric, values in bench.get(group, {}).items():
                if metric not in METRICS:
                    continue
                samples = list(numbers(values.get("runs", [])))
                if len(samples) > 100_000:
                    raise ValueError("Metric sample limit exceeded")
                if samples:
                    output[(name, metric)] = samples
    return output


def summarize(rounds, sha, baseline_sha, fixture, environment):
    if not all(re.fullmatch(r"[0-9a-f]{40}", x) for x in (sha, baseline_sha)):
        raise ValueError("Full commit SHAs required")
    if not re.fullmatch(r"[0-9a-f]{64}", fixture):
        raise ValueError("Fixture SHA-256 required")
    if environment not in ("oppo-cph2531", "other-physical", "emulator"):
        raise ValueError("Unsupported environment class")
    if len(rounds) != 3:
        raise ValueError("Exactly three paired rounds required")
    result = {"candidateSha": sha, "baselineSha": baseline_sha, "fixtureSha256": fixture,
              "environment": environment, "metrics": [], "outcome": "pass"}
    keys = set().union(*(set(a) | set(b) for a, b in rounds))
    if not keys:
        raise ValueError("No recognized metrics")
    for key in sorted(keys):
        entries = []
        regressions = 0
        missing = False
        for baseline, candidate in rounds:
            a, b = baseline.get(key, []), candidate.get(key, [])
            if len(a) < 10 or len(b) < 10:
                missing = True
                entries.append({"outcome": "insufficient", "baselineCount": len(a), "candidateCount": len(b)})
                continue
            def stats(samples):
                return {"count": len(samples), "median": statistics.median(samples),
                        "p95": quantile(samples, .95), "p99": quantile(samples, .99),
                        "worst": max(samples), "tail": "observed" if len(samples) >= 100 else "exploratory"}
            first, second = stats(a), stats(b)
            metric = key[1]
            delta = second["median"] - first["median"]
            regression = (delta > 0.1 * first["median"] and
                          (delta > 20 if METRICS[metric] == "ms" else True))
            # Compare frame tails independently of startup and memory medians.
            if metric.startswith("frame"):
                tail_delta = second["p95"] - first["p95"]
                regression = tail_delta > 20 and tail_delta > 0.1 * max(abs(first["p95"]), 1)
            regressions += int(regression)
            entries.append({"baseline": first, "candidate": second, "regression": regression})
        outcome = "investigate" if regressions >= 2 else "insufficient" if missing else "pass"
        if outcome != "pass":
            result["outcome"] = "investigate" if outcome == "investigate" or result["outcome"] == "investigate" else "insufficient"
        result["metrics"].append({"scenario": key[0], "metric": key[1], "unit": METRICS[key[1]],
                                  "rounds": entries, "outcome": outcome})
    # Missing scenarios cannot be interpreted as successful coverage.
    missing_metrics = []
    for scenario in sorted(SCENARIOS):
        required = {"timeToInitialDisplayMs"} if "StartFromSavedLibrary" in scenario else {
            "frameDurationCpuMs", "frameOverrunMs",
        }
        for metric in sorted(required):
            if (scenario, metric) not in keys:
                missing_metrics.append({"scenario": scenario, "metric": metric})
    result["missingMetrics"] = missing_metrics
    if missing_metrics and result["outcome"] == "pass":
        result["outcome"] = "insufficient"
    if environment == "emulator" and result["outcome"] == "pass":
        result["outcome"] = "exploratory"
    result["environmentNote"] = "Device conditions, correct-frame seek latency and traces require separate review"
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--baseline", nargs=3, type=Path, required=True)
    parser.add_argument("--candidate", nargs=3, type=Path, required=True)
    parser.add_argument("--baseline-sha", required=True)
    parser.add_argument("--candidate-sha", required=True)
    parser.add_argument("--fixture-sha", required=True)
    parser.add_argument("--environment", required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    result = summarize([(read_metrics(a), read_metrics(b)) for a, b in zip(args.baseline, args.candidate)],
                       args.candidate_sha, args.baseline_sha, args.fixture_sha, args.environment)
    args.output.write_text(json.dumps(result, indent=2) + "\n")
    return 0 if result["outcome"] == "pass" else 1


if __name__ == "__main__":
    raise SystemExit(main())
