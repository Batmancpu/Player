import re
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
POLICIES = (
    "ui/library/CinemaMetadataPolicy.kt",
    "ui/library/AudienceScore.kt",
    "ui/player/PreviewCoordinator.kt",
    "ui/player/SeekIntentCoordinator.kt",
)
FORBIDDEN = re.compile(r"^import (?:android\.|androidx\.|.*(?:mango|glasmio|backdrop|water))", re.MULTILINE | re.IGNORECASE)


class QualityBoundaryTest(unittest.TestCase):
    def test_content_and_playback_policies_do_not_depend_on_renderers(self):
        for name in POLICIES:
            with self.subTest(name=name):
                source = (ROOT / "app/src/main/java/com/mangoloads/player" / name).read_text()
                self.assertFalse(FORBIDDEN.search(source))

    def test_rejects_platform_and_renderer_imports(self):
        for invalid in ("import androidx.compose.runtime.Composable",
                        "import android.content.Context",
                        "import com.example.mango.Glass"):
            self.assertIsNotNone(FORBIDDEN.search(invalid))
