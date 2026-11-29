import pathlib
import subprocess
import tempfile
import unittest

from verify_nextlib_source import validate_setup_script


ROOT = pathlib.Path(__file__).resolve().parents[1]
NEXTLIB_COMMIT = "539411ccb4740251252a2cc8896c6579d0c43c3d"


class NextLibBuildPolicyTest(unittest.TestCase):
    def test_vendor_submodule_is_exactly_the_reviewed_upstream_tag(self):
        result = subprocess.run(
            ["git", "-C", str(ROOT / "vendor/nextlib"), "rev-parse", "HEAD"],
            check=True,
            capture_output=True,
            text=True,
        )
        self.assertEqual(result.stdout.strip(), NEXTLIB_COMMIT)

    def test_gradle_builds_pinned_source_with_checked_policy_patch(self):
        settings = (ROOT / "settings.gradle.kts").read_text(encoding="utf-8")
        app_build = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
        workflow = (ROOT / ".github/workflows/ci.yml").read_text(encoding="utf-8")
        upstream_setup = (ROOT / "vendor/nextlib/ffmpeg/setup.sh").read_text(encoding="utf-8")
        upstream_versions = (ROOT / "vendor/nextlib/gradle/libs.versions.toml").read_text(encoding="utf-8")

        self.assertIn('includeBuild(nextlibBuild)', settings)
        self.assertIn('using(project(":media3ext"))', settings)
        self.assertIn('replaceExactlyOnce("FFMPEG_VERSION=9.0.1", "FFMPEG_VERSION=9.0.3"', settings)
        self.assertIn('"      --disable-network', settings)
        self.assertIn('--enable-protocol=file,pipe', settings)
        self.assertIn('replaceExactlyOnce("      --enable-mbedtls', settings)
        self.assertIn('buildCmake mbedtls', settings)
        self.assertIn('buildCmake mbedtls \\"\\$MBEDTLS_DIR\\"', settings)
        self.assertEqual(
            upstream_setup.count(
                'buildCmake mbedtls "$MBEDTLS_DIR" '
                "-DUSE_STATIC_MBEDTLS_LIBRARY=ON -DUSE_SHARED_MBEDTLS_LIBRARY=OFF "
                "-DENABLE_PROGRAMS=OFF -DENABLE_TESTING=OFF\n"
            ),
            1,
            "The patch anchor must match the exact pinned upstream script",
        )
        self.assertIn("nextlibBuild.deleteRecursively()", settings)
        self.assertIn('brrplayer-nextlib-policy-v2-ffmpeg-9.0.3-offline-agp-alignment', settings)
        self.assertIn('"agp = \\"9.5.1\\""', settings)
        self.assertIn('versionsCatalog.replace(upstreamAgpLine, "agp = \\"$rootAgpVersion\\"")', settings)
        self.assertIn('implementation("io.github.anilbeesetti:nextlib-media3ext:1.11.1-0.19.0")', app_build)
        self.assertEqual(workflow.count("submodules: recursive"), 2)
        self.assertEqual(workflow.count("Install Android SDK package CLI required by NextLib's source build"), 2)
        self.assertEqual(workflow.count("meson==1.12.0"), 2)
        self.assertIn('agp = "9.5.1"', upstream_versions)
        self.assertIn("Set up Gradle 9.6.0", workflow)
        self.assertEqual(workflow.count("gradle-version: '9.6.0'"), 2)
        self.assertIn(".gradle/nextlib-patched/gradle/libs.versions.toml", workflow)
        self.assertIn("build.gradle.kts", workflow)

    def test_generated_catalog_and_root_android_plugins_must_align(self):
        from verify_nextlib_source import validate_android_plugin_alignment

        with tempfile.TemporaryDirectory() as temporary_directory:
            root = pathlib.Path(temporary_directory) / "build.gradle.kts"
            catalog = pathlib.Path(temporary_directory) / "libs.versions.toml"
            root.write_text(
                'plugins {\n'
                '    id("com.android.application") version "9.3.1" apply false\n'
                '    id("com.android.test") version "9.3.1" apply false\n'
                '}\n',
                encoding="utf-8",
            )
            catalog.write_text('[versions]\nagp = "9.3.1"\n', encoding="utf-8")
            validate_android_plugin_alignment(catalog, root)

            catalog.write_text('[versions]\nagp = "9.5.1"\n', encoding="utf-8")
            with self.assertRaisesRegex(ValueError, "must match the root build"):
                validate_android_plugin_alignment(catalog, root)

            root.write_text(
                'plugins {\n'
                '    id("com.android.application") version "9.3.1" apply false\n'
                '    id("com.android.test") version "9.5.1" apply false\n'
                '}\n',
                encoding="utf-8",
            )
            catalog.write_text('[versions]\nagp = "9.3.1"\n', encoding="utf-8")
            with self.assertRaisesRegex(ValueError, "one matching Android Gradle Plugin version"):
                validate_android_plugin_alignment(catalog, root)

    def test_hardened_source_fixture_is_accepted(self):
        self._validate_fixture(
            "FFMPEG_VERSION=9.0.3\n"
            "      --disable-network \\\n"
            "      --enable-protocol=file,pipe \\\n"
        )

    def test_network_protocols_are_rejected(self):
        with self.assertRaisesRegex(ValueError, "enable only file and pipe"):
            self._validate_fixture(
                "FFMPEG_VERSION=9.0.3\n"
                "      --disable-network \\\n"
                "      --enable-protocol=file,pipe \\\n"
                "      --enable-protocol=https \\\n"
            )

    def test_network_protocol_cannot_be_hidden_in_a_combined_protocol_list(self):
        with self.assertRaisesRegex(ValueError, "enable only file and pipe"):
            self._validate_fixture(
                "FFMPEG_VERSION=9.0.3\n"
                "      --disable-network \\\n"
                "      --enable-protocol=file,pipe,http \\\n"
            )

    def test_old_ffmpeg_version_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "FFMPEG_VERSION=9.0.3"):
            self._validate_fixture(
                "FFMPEG_VERSION=9.0.1\n"
                "      --disable-network \\\n"
                "      --enable-protocol=file,pipe \\\n"
            )

    def _validate_fixture(self, text: str) -> None:
        with tempfile.TemporaryDirectory() as temporary_directory:
            path = pathlib.Path(temporary_directory) / "setup.sh"
            path.write_text(text, encoding="utf-8")
            validate_setup_script(path)


if __name__ == "__main__":
    unittest.main()
