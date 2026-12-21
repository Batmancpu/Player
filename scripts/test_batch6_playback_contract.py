"""Source contracts for Batch 6 lifecycle and offline update history."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1] / "app/src/main/java/com/mangoloads/player"

class Batch6PlaybackContractTest(unittest.TestCase):
    def test_player_artwork_is_not_timed_out_and_uses_reduced_motion(self):
        player = (ROOT / "ui/player/LocalPlayerScreen.kt").read_text()
        self.assertNotIn("artworkExpired", player)
        self.assertIn("keepOpeningArtwork(firstFrame && viewportReady && entryComplete", player)
        self.assertIn("videoViewportReady(", player)
        listener = player.split("override fun onRenderedFirstFrame()", 1)[1].split("override fun onPlayerError", 1)[0]
        self.assertIn("firstFrame = true", listener)
        self.assertIn("presentationMetrics.firstFrame()", listener)
        self.assertIn("firstFrameTrace.end()", listener)

    def test_back_and_episode_switch_checkpoint_before_disposal(self):
        player = (ROOT / "ui/player/LocalPlayerScreen.kt").read_text()
        leave = player.split("fun leavePlayer(", 1)[1].split("fun closePlayer", 1)[0]
        self.assertLess(leave.index("saveCurrentCheckpoint()"), leave.index("player.pause()"))
        self.assertLess(leave.index("player.pause()"), leave.index("action()"))
        self.assertIn("if (!leavingPlayer) saveCurrentCheckpoint(savedPlayIntent)", player)
        self.assertIn("leavePlayer { onPlayAdjacentEpisode(doc) }", player)

    def test_current_release_history_is_offline_and_version_bound(self):
        cinema = (ROOT / "ui/cinema/Cinema.kt").read_text()
        history = (ROOT / "ui/cinema/PlayerUpdateHistory.kt").read_text()
        self.assertIn("playerUpdates(BuildConfig.VERSION_CODE)", cinema)
        self.assertIn('Text("Updates"', cinema)
        self.assertNotIn("https://", history)
        self.assertIn("installedCode, null", history)

    def test_restore_uses_saved_edges_and_defers_empty_search_measure(self):
        cinema = (ROOT / "ui/cinema/Cinema.kt").read_text()
        self.assertIn("stateSaver = listSaver<PosterLinkStack, String>", cinema)
        self.assertIn("if (filtering && restoringSearchScroll)", cinema)
        self.assertIn("key(resolver, title.key, playFile)", cinema)

if __name__ == "__main__":
    unittest.main()
