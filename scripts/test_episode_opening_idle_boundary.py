"""Source-boundary checks only; Android native tests prove actual decoding separately."""
import pathlib
import unittest

UI = pathlib.Path(__file__).resolve().parents[1] / "app/src/main/java/com/mangoloads/player/ui"


class EpisodeOpeningIdleBoundaryTest(unittest.TestCase):
    def test_active_playback_and_power_take_priority_over_analysis(self):
        code = (UI / "library/LibraryViewModel.kt").read_text("utf-8")
        body = code.split("suspend fun prepareVerifiedOpening", 1)[1].split("override fun onCleared", 1)[0]
        for gate in (
            "player.target != null", "player.loading", "library.isScanning", "library.isRefreshing",
            "power.isPowerSaveMode", "power.currentThermalStatus", "openingAnalysisLane.tryLock()",
            "withTimeoutOrNull(27_000L)", "confirmedAgain == plan", "permitted = ::allowed",
        ):
            self.assertIn(gate, body)
        self.assertNotIn("ProductionFetch", body)

    def test_idle_details_not_live_hero_and_cache_stores_timing_only(self):
        cinema = (UI / "cinema/Cinema.kt").read_text("utf-8")
        scheduler = cinema.split("val openingEligible =", 1)[1].split("val heroTrailerUri", 1)[0]
        self.assertIn("active && foreground && heroInView", scheduler)
        self.assertIn("ownedTrailer == null", scheduler)
        self.assertIn("delay(2_400L)", scheduler)
        cache = (UI / "library/LocalOpeningIntervalStore.kt").read_text("utf-8")
        self.assertIn("if (!permitted()) return@synchronized false", cache)
        self.assertIn('putString(key, "1:${value.startMs}:${value.endMs}:$now")', cache)
        for forbidden in ("audioMarks", "ContentDataSource", "ProviderSegment", "displayName"):
            self.assertNotIn(forbidden, cache)


if __name__ == "__main__":
    unittest.main()
