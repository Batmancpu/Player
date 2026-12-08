"""Guards for the observed Android CI queue and test-selection failure modes."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
CI = (ROOT / ".github/workflows/ci.yml").read_text(encoding="utf-8")
DEVICE = (ROOT / ".github/workflows/device-apk.yml").read_text(encoding="utf-8")


class WorkflowReliabilityTest(unittest.TestCase):
    def test_push_queue_preserves_pending_verification_and_ignores_progress_docs(self):
        self.assertIn("queue: max", CI)
        self.assertIn("cancel-in-progress: false", CI)
        self.assertIn("paths-ignore:", CI)
        self.assertIn("'docs/**'", CI)
        for document in ("AGENTS.md", "CHAT_HISTORY.md", "DEVELOPMENT_LOG.md", "ISSUES_AND_FIXES.md", "PROJECT_CONTEXT.md"):
            self.assertIn(f"'{document}'", CI)

    def test_development_apks_are_requested_at_checkpoints_not_every_source_push(self):
        event_block = DEVICE.split("permissions:", 1)[0]
        self.assertIn("workflow_dispatch:", event_block)
        self.assertNotIn("  push:", event_block)
        self.assertIn("queue: max", DEVICE)
        self.assertIn("inputs.sign_device == true", DEVICE)

    def test_focused_android_test_dispatch_is_isolated_from_release_gates(self):
        self.assertIn("instrumentation_test:", CI)
        self.assertIn("PLAYER_TEST_TARGET: ${{ inputs.instrumentation_test }}", CI)
        self.assertIn('"-Pandroid.testInstrumentationRunnerArguments.class=$target"', CI)
        self.assertIn("class or class#method", CI)
        self.assertIn("inputs.instrumentation_test == ''", CI)
        self.assertIn("matrix.shard == 0", CI)
        self.assertIn("needs: [verify, instrumentation, offline_playback]", CI)

    def test_android_compilation_and_fixture_preparation_precede_emulator_boot(self):
        compile_step = CI.index("Compile app and instrumentation tests before emulator startup")
        fixture_step = CI.index("Generate owned local video fixture")
        emulator_step = CI.index("Start synthetic Android 15 test device")
        self.assertLess(compile_step, fixture_step)
        self.assertLess(fixture_step, emulator_step)
        self.assertIn(":app:compileDebugAndroidTestKotlin", CI)
        self.assertIn("adb shell pm path android", CI)


if __name__ == "__main__":
    unittest.main()
