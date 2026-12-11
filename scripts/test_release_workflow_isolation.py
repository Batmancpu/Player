"""Static guard for release job boundaries and signing secret isolation."""
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[1]
WORKFLOW = ROOT / ".github/workflows/ci.yml"


def job_section(source: str, name: str) -> str:
    match = re.search(
        rf"(?m)^  {re.escape(name)}:\n(.*?)(?=^  [A-Za-z0-9_-]+:\n|\Z)",
        source,
        re.DOTALL,
    )
    if not match:
        raise AssertionError(f"Workflow job {name!r} is missing")
    return match.group(1)


class ReleaseWorkflowIsolationTest(unittest.TestCase):
    def test_build_has_read_only_permissions_and_no_signing_secrets(self):
        workflow = WORKFLOW.read_text(encoding="utf-8")
        verify = job_section(workflow, "verify")
        self.assertIn("permissions:\n  contents: read", workflow)
        self.assertIn("permissions:\n      contents: read", verify)
        self.assertNotIn("secrets.", verify)
        self.assertNotIn("PLAYER_RELEASE_KEY", verify)
        self.assertNotIn("GITHUB_ENV", workflow)

    def test_sign_job_only_signs_verified_artifact(self):
        workflow = WORKFLOW.read_text(encoding="utf-8")
        sign = job_section(workflow, "sign")
        self.assertIn("needs: verify\n", sign)
        self.assertNotIn("needs.instrumentation", sign)
        self.assertNotIn("needs.offline_playback", sign)
        self.assertNotIn("always()", sign)
        self.assertIn("inputs.run_device_tests != true", sign)
        self.assertIn("inputs.instrumentation_test == ''", sign)
        self.assertIn("contains(github.event.head_commit.message, '[publish-player-release]')", sign)
        self.assertIn("github.ref == 'refs/heads/main'", sign)
        self.assertIn("publish_release == true", sign)
        self.assertIn("contents: read", sign)
        self.assertNotIn("contents: write", sign)
        self.assertIn("actions/download-artifact@", sign)
        self.assertIn('zipalign" -c -P 16 -v 4', sign)
        self.assertIn('zipalign" -c -P 16 -v 4 app/build/outputs/apk/benchmark/app-benchmark.apk', workflow)
        self.assertIn('apksigner" sign', sign)
        self.assertIn('apksigner" verify', sign)
        self.assertIn("c3f17358492299a4adb169f6b726f8211922c094c8acc2c2161b6c6f66933eb9", sign)
        self.assertIn("4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf", sign)
        self.assertNotIn("actions/checkout@", sign)
        self.assertNotIn("gradle ", sign.lower())
        self.assertEqual(sign.count("GH_TOKEN: ${{ github.token }}"), 1)
        self.assertIn("Verify release version increases without an emulator", sign)
        self.assertNotIn("gh release create", sign)
        self.assertIn("${{ secrets.PLAYER_RELEASE_KEYSTORE_BASE64 }}", sign)
        self.assertIn("${{ secrets.PLAYER_RELEASE_KEYSTORE_PASSWORD }}", sign)

    def test_only_publish_job_gets_write_permission_and_release_token(self):
        workflow = WORKFLOW.read_text(encoding="utf-8")
        publish = job_section(workflow, "publish")
        self.assertIn("needs: sign\n", publish)
        self.assertNotIn("needs.upgrade", publish)
        self.assertNotIn("always()", publish)
        self.assertIn("inputs.run_device_tests != true", publish)
        self.assertIn("inputs.instrumentation_test == ''", publish)
        self.assertIn("contains(github.event.head_commit.message, '[publish-player-release]')", publish)
        self.assertIn("github.ref == 'refs/heads/main'", publish)
        self.assertIn("publish_release == true", publish)
        self.assertIn("contents: write", publish)
        self.assertEqual(workflow.count("contents: write"), 1)
        self.assertEqual(workflow.count("secrets."), job_section(workflow, "sign").count("secrets."))
        self.assertIn("GH_TOKEN: ${{ github.token }}", publish)
        self.assertIn("gh release create", publish)
        self.assertIn('--repo "$GITHUB_REPOSITORY"', publish)
        self.assertNotIn("secrets.", publish)
        self.assertNotIn("actions/checkout@", publish)
        self.assertNotIn("gradle ", publish.lower())

    def test_release_checks_version_without_emulator_and_retains_manual_upgrade(self):
        workflow = WORKFLOW.read_text(encoding="utf-8")
        sign = job_section(workflow, "sign")
        script = (ROOT / "scripts/verify_release_upgrade.sh").read_text(encoding="utf-8")
        self.assertNotIn("\n  upgrade:\n", workflow)
        self.assertIn('gh api "repos/$GITHUB_REPOSITORY/releases/latest"', sign)
        self.assertIn("GITHUB_RUN_NUMBER > previous_version", sign)
        self.assertIn("aapt2", sign)
        self.assertIn("versionCode='$GITHUB_RUN_NUMBER'", sign)
        self.assertIn("name='com.mangoloads.player'", sign)
        for job in ("native", "verify", "sign", "publish"):
            section = job_section(workflow, job)
            self.assertNotIn("system-images;", section)
            self.assertNotIn("connectedDebugAndroidTest", section)
            self.assertNotIn("emulator: 'true'", section)
        self.assertIn("primaryCpuAbi=arm64-v8a", script)
        self.assertEqual(script.count("\nassert_arm64_install\n"), 2)
        self.assertIn('adb shell rm -f "$ui_dump"', script)
        self.assertIn("adb shell am force-stop com.google.android.apps.nexuslauncher", script)
        self.assertIn('adb shell am start -W -n "$package/.MainActivity"', script)
        self.assertIn('adb install "$previous_apk"', script)
        self.assertIn('adb install -r "$current_apk"', script)
        self.assertIn("Choose library folder", script)
        self.assertIn("versionCode", script)
        self.assertIn("certificate SHA-256 digest", script)
        self.assertEqual(workflow.count("contents: write"), 1)

    def test_release_candidate_is_built_only_after_all_verification_gates(self):
        workflow = WORKFLOW.read_text(encoding="utf-8")
        verify = job_section(workflow, "verify")
        sign = job_section(workflow, "sign")
        self.assertIn(":app:assembleRelease", verify)
        self.assertIn("app-release-unsigned.apk", verify)
        self.assertLess(verify.index("Verify exported Room v1 through v6 schemas"), verify.index("Build optimized unsigned release APK"))
        instrumentation = job_section(workflow, "instrumentation")
        self.assertIn("Verify release-like benchmark APK native license assets and privacy manifest", instrumentation)
        self.assertIn("connectedDebugAndroidTest", instrumentation)
        self.assertIn("shard: ${{ fromJSON(", instrumentation)
        self.assertIn("'[0, 1, 2, 3]'", instrumentation)
        self.assertIn("numShards=3", instrumentation)
        self.assertIn("shardIndex=${{ matrix.shard }}", instrumentation)
        self.assertIn("fail-fast: false", instrumentation)
        self.assertIn("needs: native", verify)
        self.assertIn("needs: [native, fixtures]", instrumentation)
        self.assertIn("brrPlayer-unsigned-release-${{ github.sha }}", verify)
        self.assertIn("brrPlayer-unsigned-release-${{ github.sha }}", sign)
        self.assertIn("brrPlayer-release-v${{ github.run_number }}-${{ github.sha }}", sign)
        self.assertIn("brrPlayer-release-v${{ github.run_number }}-${{ github.sha }}", job_section(workflow, "publish"))

    def test_development_signer_is_manual_isolated_and_identity_bound(self):
        workflow = (WORKFLOW.parent / "device-apk.yml").read_text(encoding="utf-8")
        build = job_section(workflow, "apk")
        signer = job_section(workflow, "sign-device")
        self.assertNotIn("secrets.", build)
        self.assertIn("needs: apk", signer)
        self.assertIn("github.ref == 'refs/heads/main'", signer)
        self.assertIn("github.event_name == 'workflow_dispatch'", signer)
        self.assertIn("inputs.sign_device == true", signer)
        self.assertIn("needs.apk.outputs.candidate-id", signer)
        self.assertIn("sha256sum --check SHA256SUMS", signer)
        self.assertIn("name='com.mangoloads.player.dev'", signer)
        self.assertIn("4d2f1789ed27d3961335fe36456455bd9a310b0dcdf41e8ccc925398339e80bf", signer)
        self.assertNotIn("actions/checkout@", signer)
        self.assertNotIn("contents: write", workflow)


if __name__ == "__main__":
    unittest.main()
