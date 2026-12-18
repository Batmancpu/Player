import json
import pathlib
import tempfile
import unittest
from summarize_round4_trials import summarize

class TrialTests(unittest.TestCase):
    def test_paired_medians_and_variability(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = pathlib.Path(tmp)
            for side, values in (("baseline", [10, 20, 30]), ("candidate", [12, 22, 32])):
                for i, value in enumerate(values):
                    row = dict(navigationCycles=30, dockScrubs=20, widthPx=1080, heightPx=2280)
                    row.update({key: value for key in ("p50Ms", "p95Ms", "p99Ms", "worstMs",
                        "pssBeforeKiB", "pssAfterKiB", "nativeBeforeBytes", "nativeAfterBytes")})
                    (root / f"{side}-{i}-metrics.json").write_text(json.dumps(row))
            report = summarize(root)["p95Ms"]
            self.assertEqual(report["baselineMedian"], 20)
            self.assertAlmostEqual(report["changePercent"], 10)
            self.assertTrue(report["reviewOverFivePercent"])
