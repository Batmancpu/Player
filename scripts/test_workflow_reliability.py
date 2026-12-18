"""Guards for the observed Android CI queue and test-selection failure modes."""
from pathlib import Path
import unittest
from tempfile import TemporaryDirectory

from stage_ci_fixtures import ARCHIVE, EXPECTED, stage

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
        self.assertIn("fromJSON(inputs.instrumentation_test ==", instrumentation)
        self.assertIn("((github.event_name == 'workflow_dispatch'", instrumentation)
        self.assertIn("phoneParityNavigationCapturesRenderedFrames", instrumentation)
        self.assertIn("Configure synthetic visual profile", instrumentation)
        self.assertIn("wm size 320x640", instrumentation)
        self.assertIn("wm size 412x870", instrumentation)
        self.assertIn("wm size 760x360", instrumentation)
        self.assertIn("playerProfile=", instrumentation)
        self.assertIn("ref: 066c8725312c70848d833c30dec696bb7401c586", instrumentation)
        self.assertIn("comparisonSide=candidate", instrumentation)
        self.assertIn("comparisonSide=baseline", instrumentation)
        self.assertIn("baseline-metrics.json", instrumentation)
        self.assertIn("candidate-metrics.json", instrumentation)
        self.assertIn("'[0, 1, 2, 3]'", instrumentation)
        self.assertNotIn("if: ${{ github.event_name != 'workflow_dispatch' || inputs.instrumentation_test == '' || matrix.shard == 0 }}", instrumentation)
        self.assertIn("run_device_tests:", CI)
        self.assertIn("github.event_name == 'workflow_dispatch' && inputs.publish_release != true", instrumentation)
        self.assertIn("inputs.run_device_tests == true || inputs.instrumentation_test != ''", instrumentation)
        offline = CI.split("  offline_playback:\n", 1)[1]
        self.assertIn("github.event_name == 'workflow_dispatch' && inputs.publish_release != true && inputs.run_device_tests == true && inputs.instrumentation_test == ''", offline)
        sign = CI.split("  sign:\n", 1)[1].split("  publish:\n", 1)[0]
        self.assertIn("needs: verify\n", sign)
        self.assertNotIn("needs.instrumentation", sign)
        self.assertNotIn("needs.offline_playback", sign)
        self.assertIn("HOME_DOCK_TEST: com.mangoloads.player.ui.library.PreviewUiAndroidTest#productionDockHomeExpandsOnlyAtActualTop", instrumentation)
        self.assertIn('"-Pandroid.testInstrumentationRunnerArguments.class=$HOME_DOCK_TEST"', instrumentation)
        self.assertIn('OfflinePlaybackAndroidTest,$HOME_DOCK_TEST', instrumentation)
        self.assertIn('len(cases) == 1', instrumentation)
        self.assertIn('player-host-samples.log', instrumentation)
        self.assertIn('gpu=swangle', instrumentation)
        self.assertNotIn('gpu=swiftshader', instrumentation)
        self.assertIn('player-emulator-exit.log', instrumentation)
        self.assertIn('player-host-crash-summary.log', instrumentation)

    def test_ui_boot_requires_focus_and_only_retries_before_tests(self):
        boot = CI.split("Start synthetic Android 15 test device", 1)[1].split("Run Room and cursor integration tests", 1)[0]
        self.assertIn("for boot_attempt in 1 2", boot)
        self.assertIn("-wipe-data", boot)
        self.assertIn("scripts/wait_for_android_ui.py", boot)
        self.assertNotIn("input keyevent", boot)
        self.assertIn("adb emu kill", boot)
        self.assertIn('wait "$emulator_pid"', boot)
        self.assertIn("player-boot-attempt-$boot_attempt-anr.log", boot)
        self.assertIn("No healthy Android UI boot; instrumentation was not executed", boot)
        self.assertNotIn("connectedDebugAndroidTest", boot)
        self.assertIn("player-ui-readiness.log", CI)
        self.assertIn("player-boot-attempt-*.log", CI)

    def test_instrumentation_collects_system_anr_evidence_without_suppressing_failures(self):
        self.assertIn("logcat -b events -d -s am_anr", CI)
        self.assertIn("dumpsys activity lastanr", CI)
        self.assertIn("player-anr-events.log", CI)
        self.assertIn("player-last-anr.log", CI)
        self.assertIn("player-offline-anr-events.log", CI)
        self.assertIn("player-offline-host-emulator-dmesg.log", CI)
        self.assertEqual(CI.count('kill -0 "$emulator_pid"'), 2)
        self.assertEqual(CI.count("timeout 10 adb shell pm path android"), 2)
        self.assertIn("timeout 45 adb pull", CI)

    def test_android_fixtures_are_staged_offline_and_bound_to_the_commit(self):
        fixture = CI.split("  fixtures:\n", 1)[1].split("  verify:\n", 1)[0]
        self.assertIn("timeout-minutes: 5", fixture)
        self.assertIn("python3 scripts/stage_ci_fixtures.py", fixture)
        self.assertNotIn("apt-get", fixture)
        self.assertNotIn("actions/cache", fixture)
        self.assertNotIn("generate_ci_fixtures.sh", fixture)
        self.assertIn("sha256sum --check --strict SHA256SUMS", fixture)
        self.assertIn("brrPlayer-fixtures-${{ github.sha }}", fixture)
        self.assertEqual(CI.count("needs: [native, fixtures]"), 2)
        self.assertEqual(CI.count('test "$(cat "$fixtures/SOURCE_COMMIT")" = "$GITHUB_SHA"'), 2)
        self.assertEqual(CI.count("Download commit-linked synthetic video fixtures"), 2)

    def test_checked_in_fixture_archive_is_complete_and_tampering_fails_closed(self):
        with TemporaryDirectory() as directory:
            root = Path(directory)
            output = root / "valid"
            stage(output)
            self.assertEqual({p.name for p in output.iterdir()}, set(EXPECTED) | {"SHA256SUMS"})
            damaged = root / "damaged.tar.xz"
            data = ARCHIVE.read_bytes()
            damaged.write_bytes(data[:-1] + bytes([data[-1] ^ 1]))
            rejected = root / "rejected"
            with self.assertRaisesRegex(ValueError, "SHA-256 mismatch"):
                stage(rejected, damaged)
            self.assertFalse(rejected.exists())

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
