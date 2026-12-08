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
        instrumentation = CI.split("  instrumentation:\n", 1)[1].split("  offline_playback:\n", 1)[0]
        self.assertIn("fromJSON((github.event_name == 'workflow_dispatch'", instrumentation)
        self.assertIn("'[0, 1, 2]'", instrumentation)
        self.assertNotIn("if: ${{ github.event_name != 'workflow_dispatch' || inputs.instrumentation_test == '' || matrix.shard == 0 }}", instrumentation)
        self.assertIn("needs: [verify, instrumentation, offline_playback]", CI)

    def test_instrumentation_collects_system_anr_evidence_without_suppressing_failures(self):
        self.assertIn("logcat -b events -d -s am_anr", CI)
        self.assertIn("dumpsys activity lastanr", CI)
        self.assertIn("player-anr-events.log", CI)
        self.assertIn("player-last-anr.log", CI)

    def test_android_fixtures_are_generated_once_and_bound_to_the_commit(self):
        fixture = CI.split("  fixtures:\n", 1)[1].split("  verify:\n", 1)[0]
        self.assertIn("timeout-minutes: 25", fixture)
        self.assertIn("timeout 1200 sudo apt-get", fixture)
        self.assertIn("scripts/generate_ci_fixtures.sh", fixture)
        self.assertIn("sha256sum --check --strict SHA256SUMS", fixture)
        self.assertIn("brrPlayer-fixtures-${{ github.sha }}", fixture)
        self.assertEqual(CI.count("sudo apt-get -o Acquire::Retries=2"), 2)
        self.assertEqual(CI.count("needs: [native, fixtures]"), 2)
        self.assertEqual(CI.count('test "$(cat "$fixtures/SOURCE_COMMIT")" = "$GITHUB_SHA"'), 2)
        self.assertEqual(CI.count("Download commit-linked synthetic video fixtures"), 2)

    def test_android_compilation_and_fixture_preparation_precede_emulator_boot(self):
        compile_step = CI.index("Compile app and instrumentation tests before emulator startup")
        fixture_step = CI.index("Verify and stage owned local video fixtures")
        emulator_step = CI.index("Start synthetic Android 15 test device")
        self.assertLess(compile_step, fixture_step)
        self.assertLess(fixture_step, emulator_step)
        self.assertIn(":app:compileDebugAndroidTestKotlin", CI)
        self.assertIn("adb shell pm path android", CI)
        offline = CI.split("  offline_playback:\n", 1)[1]
        self.assertLess(offline.index("Compile offline playback app and instrumentation before emulator startup"),
                        offline.index("Verify and stage isolated H.264 playback fixture"))
        self.assertLess(offline.index("Verify and stage isolated H.264 playback fixture"),
                        offline.index("Boot isolated Android 15 test device"))
        self.assertIn(":app:compileDebugAndroidTestKotlin", offline)
        self.assertIn("adb shell pm path android", offline)


if __name__ == "__main__":
    unittest.main()
