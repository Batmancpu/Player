import gzip
import json
from pathlib import Path
import tempfile
import unittest
from stage_quality_fixtures import stage


class QualityFixturesTest(unittest.TestCase):
    def test_tiny_is_deterministic_and_synthetic(self):
        with tempfile.TemporaryDirectory() as tmp:
            a, b = Path(tmp) / "a", Path(tmp) / "b"
            self.assertEqual(stage(a, "tiny"), stage(b, "tiny"))
            with gzip.open(a / "ratings.tsv.gz", "rt") as source:
                lines = source.readlines()
            self.assertEqual(101, len(lines))
            self.assertEqual("tconst\taverageRating\tnumVotes\n", lines[0])
            titles = json.loads((a / "titles.json").read_text())
            self.assertEqual(15, len(titles))
            self.assertEqual(3, sum(t["kind"] == "series" for t in titles))
            self.assertTrue(all(t["title"].startswith("Fictional") for t in titles))
            with self.assertRaises(ValueError):
                stage(a, "tiny")
