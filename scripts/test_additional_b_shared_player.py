"""Additional B source checks for the shared application-owned player."""
from pathlib import Path
import unittest
ROOT = Path(__file__).resolve().parents[1] / "app/src/main/java/com/mangoloads/player"
class SharedPlayerContractTest(unittest.TestCase):
    def test_common_chrome_has_no_media3_engine_or_local_source(self):
        screen = (ROOT/"ui/player/LocalPlayerScreen.kt").read_text()
        shared = screen.split("internal fun PlaybackChromeHost(",1)[1].split("internal fun formatPlaybackTime",1)[0]
        self.assertIn("state.capabilities.customControls",shared)
        motion = (ROOT/"ui/player/PlaybackTransportMotion.kt").read_text()
        self.assertIn("PlaybackTransportCluster(", shared)
        self.assertIn("transport.toggle()", motion)
        self.assertIn("fixedSkipTarget", motion)
        self.assertIn("transport.seekRelative(direction * 10_000L)", motion)
        self.assertIn("transport.seekRelative(step)", motion)
        controller = (ROOT/"ui/player/PlaybackBackend.kt").read_text()
        self.assertIn("seekIntent.propose(current, deltaMs, now)", controller)
        self.assertIn("seekIntent.accepted(target, now)", controller)
        self.assertIn("transport.seekTo(finalPosition)",shared)
        self.assertIn("state.capabilities.seek",shared)
        self.assertIn("state.capabilities.speed",shared)
        self.assertNotIn("player: Player",shared)
        self.assertNotIn("player.seekTo",shared)
        self.assertNotIn("LocalPlaybackTarget",shared)
        self.assertIn("videoContent()",shared)
        self.assertIn("menuContent()",shared)
        self.assertIn("errorContent()",shared)
        self.assertEqual(screen.count("PlaybackChromeHost("),2)

    def test_local_adapter_preserves_existing_engine_session_and_release(self):
        screen = (ROOT/"ui/player/LocalPlayerScreen.kt").read_text()
        main = (ROOT/"MainActivity.kt").read_text()
        engine = (ROOT/"ui/player/LocalPlayback.kt").read_text()
        adapter = (ROOT/"ui/player/Media3PlaybackBackend.kt").read_text()
        self.assertIn("key(target.uri, target.sessionId)",main)
        self.assertIn("PlaybackIdentity(target.sessionId, target.documentId, target.displayTitle)",screen)
        self.assertIn("createLocalPlaybackEngine(context, uiSettings.captionDelayMs(), localSidecars = target.sidecarSubtitles)",screen)
        self.assertIn("transport.release()",screen)
        self.assertIn("player.removeListener(listener)",screen)
        self.assertIn("ContentDataSource(context.applicationContext)",engine)
        self.assertIn("NextRenderersFactory",engine)
        self.assertIn("isCommandAvailable(required)",adapter)
        self.assertIn("Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM",adapter)
