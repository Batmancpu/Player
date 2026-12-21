import unittest
from summarize_player_benchmarks import summarize, quantile


class BenchmarkSummaryTest(unittest.TestCase):
    def test_paired_regression_and_missing_are_not_passes(self):
        key = ("coldStartFromSavedLibrary", "timeToInitialDisplayMs")
        rounds = [({key: [100] * 10}, {key: [150] * 10}) for _ in range(3)]
        result = summarize(rounds, "a" * 40, "b" * 40, "c" * 64, "emulator")
        self.assertEqual("investigate", result["outcome"])
        rounds[0] = ({key: [100]}, {key: [100]})
        rounds[1:] = [({key: [100] * 10}, {key: [100] * 10})] * 2
        self.assertEqual("insufficient", summarize(rounds, "a" * 40, "b" * 40, "c" * 64, "emulator")["outcome"])

    def test_quantile_and_reject_private_metadata(self):
        self.assertEqual(95, quantile(list(range(1, 101)), .95))
        with self.assertRaises(ValueError):
            summarize([], "private path", "b" * 40, "c" * 64, "emulator")
