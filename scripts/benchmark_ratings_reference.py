"""Measure the existing gzip scan against a streaming indexed host reference."""
import argparse
import gzip
import json
import math
import resource
import sqlite3
import statistics
import tempfile
import time
from pathlib import Path

from stage_quality_fixtures import stage


def percentile(samples, q):
    return sorted(samples)[max(0, math.ceil(len(samples) * q) - 1)]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=Path("quality-results/ratings-host.json"))
    parser.add_argument("--rounds", type=int, default=3)
    parser.add_argument("--samples", type=int, default=10)
    args = parser.parse_args()
    if args.rounds != 3 or args.samples < 10:
        raise ValueError("The paired reference requires three rounds and at least ten samples")
    with tempfile.TemporaryDirectory(prefix="player-ratings-reference-") as temp:
        root = Path(temp)
        fixture = root / "fixture"
        manifest = stage(fixture, "large")
        source = fixture / "ratings.tsv.gz"
        db_path = root / "scores.db"
        started = time.perf_counter_ns()
        with sqlite3.connect(db_path) as db:
            db.execute("PRAGMA synchronous=FULL")
            db.execute("CREATE TABLE score(tconst TEXT PRIMARY KEY, tenths INTEGER NOT NULL CHECK(tenths BETWEEN 10 AND 100), votes INTEGER NOT NULL CHECK(votes>=0)) WITHOUT ROWID")
            db.execute("BEGIN")
            try:
                with gzip.open(source, "rt", encoding="ascii", newline="") as records:
                    header = next(records)
                    if header != "tconst\taverageRating\tnumVotes\n":
                        raise ValueError("Synthetic source header mismatch")
                    for index, row in enumerate(records):
                        identifier, rating, votes = row.rstrip("\n").split("\t")
                        whole, decimal = rating.split(".")
                        db.execute("INSERT INTO score VALUES(?,?,?)",
                                   (identifier, int(whole) * 10 + int(decimal), int(votes)))
                db.commit()
            except BaseException:
                db.rollback()
                raise
        build_ns = time.perf_counter_ns() - started
        size = db_path.stat().st_size
        selected = {f"tt{20261221 + index:09d}" for index in range(24)}
        # Use exact values generated for the known first 24 synthetic records.
        expected = {f"tt{20261221 + i:09d}": (10 + (i % 90 // 10) * 10 + i % 10, 100 + i)
                    for i in range(24)}

        def scan():
            found = {}
            with gzip.open(source, "rt", encoding="ascii", newline="") as records:
                next(records)
                for row in records:
                    identifier, rating, votes = row.rstrip("\n").split("\t")
                    if identifier in selected:
                        whole, decimal = rating.split(".")
                        found[identifier] = (int(whole) * 10 + int(decimal), int(votes))
            return found

        def query():
            result = {}
            with sqlite3.connect(f"file:{db_path}?mode=ro", uri=True) as db:
                ordered = sorted(selected)
                for offset in range(0, len(ordered), 400):
                    chunk = ordered[offset:offset + 400]
                    marks = ",".join("?" for _ in chunk)
                    result.update({r[0]: (r[1], r[2]) for r in db.execute(
                        f"SELECT tconst,tenths,votes FROM score WHERE tconst IN ({marks})", chunk)})
            return result

        if scan() != expected or query() != expected:
            raise AssertionError("Indexed reference differs from synthetic truth")
        baseline, candidate = [], []
        paired_rounds = []
        for round_index in range(3):
            paired = {"order": ["gzip-scan", "indexed-query"] if round_index % 2 == 0 else
                      ["indexed-query", "gzip-scan"], "baselineNs": [], "candidateNs": []}
            order = ((scan, query) if round_index % 2 == 0 else (query, scan))
            for function in order:
                for sample in range(args.samples):
                    begin = time.perf_counter_ns()
                    result = function()
                    elapsed = time.perf_counter_ns() - begin
                    (baseline if function is scan else candidate).append(elapsed)
                    paired["baselineNs" if function is scan else "candidateNs"].append(elapsed)
                    if result != expected:
                        raise AssertionError("Benchmark result changed")
            paired_rounds.append({
                "order": paired["order"],
                "baselineMedianNs": statistics.median(paired["baselineNs"]),
                "baselineP95Ns": percentile(paired["baselineNs"], .95),
                "candidateMedianNs": statistics.median(paired["candidateNs"]),
                "candidateP95Ns": percentile(paired["candidateNs"], .95),
                "medianSpeedup": statistics.median(paired["baselineNs"]) /
                    max(statistics.median(paired["candidateNs"]), 1),
            })
        summary = {
            "environment": "host-reference-only",
            "fixture": manifest,
            "samplesPerCondition": args.rounds * args.samples,
            "selectedIds": len(selected), "pairedRounds": paired_rounds,
            "medianSpeedup": statistics.median(baseline) / max(statistics.median(candidate), 1),
            "p95Speedup": percentile(baseline, .95) / max(percentile(candidate, .95), 1),
            "baselineGzipScan": {"medianNs": statistics.median(baseline),
                "p95Ns": percentile(baseline, .95), "p99Ns": percentile(baseline, .99),
                "worstNs": max(baseline), "rawNs": baseline},
            "indexedQuery": {"medianNs": statistics.median(candidate),
                "p95Ns": percentile(candidate, .95), "p99Ns": percentile(candidate, .99),
                "worstNs": max(candidate), "rawNs": candidate},
            "indexBuildNs": build_ns, "indexBytes": size,
            "processPeakRssKiB": resource.getrusage(resource.RUSAGE_SELF).ru_maxrss,
            "outcome": "host reference only; not Android or OPPO performance evidence",
        }
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(json.dumps(summary, indent=2) + "\n")
        print(json.dumps({k: v for k, v in summary.items() if k != "fixture"}, sort_keys=True))


if __name__ == "__main__":
    main()
