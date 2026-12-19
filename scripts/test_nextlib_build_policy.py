import pathlib
import re
import subprocess
import tempfile
import unittest

from verify_nextlib_source import validate_legacy_video_codec_mapping, validate_setup_script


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
        self.assertIn('"practical local legacy video decoder coverage"', settings)
        self.assertIn("mpeg4 msmpeg4v1 msmpeg4v2 msmpeg4v3 vc1 wmv1 wmv2 wmv3 mjpeg h263 flv cinepak dvvideo", settings)
        self.assertEqual(
            upstream_setup.count(
                'ENABLED_DECODERS="vorbis opus flac alac pcm_mulaw pcm_alaw mp3 amrnb amrwb aac ac3 eac3 dca '
                'mlp truehd h264 hevc mpeg2video mpegvideo vp8 vp9 libdav1d pgssub dvdsub dvbsub"\n'
            ),
            1,
            "The legacy decoder patch anchor must match the exact pinned upstream setup script",
        )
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
        self.assertIn('brrplayer-nextlib-policy-v7-ffmpeg-9.0.3-offline-agp-alignment-legacy-decoders-mpeg4-mime', settings)
        self.assertIn('case \\"video/mp4v-es\\" -> \\"mpeg4\\";', settings)
        self.assertIn('case MimeTypes.VIDEO_MPEG -> \\"mpegvideo\\";', settings)
        self.assertIn('NextLib MPEG-4 MIME patch expected one exact codec-map anchor', settings)
        self.assertIn('"agp = \\"9.5.1\\""', settings)
        self.assertIn('versionsCatalog.replace(upstreamAgpLine, "agp = \\"$rootAgpVersion\\"")', settings)
        self.assertIn('implementation("io.github.anilbeesetti:nextlib-media3ext:1.11.1-0.19.0")', app_build)
        release_variant = app_build.split('getByName("release") {', 1)[1].split('create("benchmark") {', 1)[0]
        benchmark_variant = app_build.split('create("benchmark") {', 1)[1].split("\n        }", 1)[0]
        self.assertIn('abiFilters += "arm64-v8a"', release_variant)
        self.assertIn('abiFilters += listOf("arm64-v8a", "x86_64")', benchmark_variant)
        self.assertIn(":app:assembleRelease", workflow)
        routine_assembly = re.search(r"(?m)^        run: .*ci_gradle.sh .*:app:testDebugUnitTest.*$", workflow)
        self.assertIsNotNone(routine_assembly)
        self.assertNotIn(":app:assembleRelease", routine_assembly.group(0))
        self.assertIn("scripts/verify_apk_abis.py", workflow)
        self.assertEqual(workflow.count("submodules: recursive"), 7)
        self.assertIn("ref: 582a5863e5c836ddb19ed0c47840a2894802e4f4", workflow)
        self.assertIn("Round5PerformanceAndroidTest#captureTrial", workflow)
        self.assertIn("ref: 066c8725312c70848d833c30dec696bb7401c586", workflow)
        toolchain = (ROOT / ".github/actions/android-toolchain/action.yml").read_text()
        native = (ROOT / ".github/actions/native-payload/action.yml").read_text()
        self.assertIn('"ndk;$ndk"', toolchain)
        self.assertIn('"cmake;$cmake"', toolchain)
        self.assertIn("meson==1.12.0", native)
        self.assertIn("scripts/player_native_payload.py verify", native)
        self.assertIn("actions/cache/restore@", native)
        self.assertIn("actions/cache/save@", native)
        self.assertIn(
            ".gradle/nextlib-patched/media3ext/src/main/java/io/github/anilbeesetti/nextlib/media3ext/ffdecoder/FfmpegLibrary.java",
            workflow,
        )
        self.assertIn('agp = "9.5.1"', upstream_versions)
        self.assertIn("gradle-version: '9.6.0'", toolchain)
        self.assertEqual(workflow.count("./.github/actions/android-toolchain"), 4)
        self.assertIn(".gradle/nextlib-patched/gradle/libs.versions.toml", workflow)
        self.assertIn("build.gradle.kts", workflow)
        checkout_steps = re.findall(
            r"(?ms)^      - (?:name: Checkout source\n        )?uses: actions/checkout@v6\n"
            r"(?:        if: [^\n]*\n)?        with:\n(.*?)(?=^      - |\Z)",
            workflow,
        )
        self.assertGreater(len(checkout_steps), 0)
        # Audit every checkout without freezing the job count.
        self.assertEqual(workflow.count('uses: actions/checkout@v6'), len(checkout_steps),
                         'Every checkout must be included in the credential-isolation audit')
        self.assertTrue(
            all(re.search(r"(?m)^          persist-credentials: false$", step) for step in checkout_steps),
            "Each checkout must remove its fetch credential before build/test steps",
        )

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
            'ENABLED_DECODERS="vorbis opus flac alac pcm_mulaw pcm_alaw mp3 amrnb amrwb aac ac3 eac3 dca mlp truehd '
            'h264 hevc mpeg1video mpeg2video mpegvideo mpeg4 msmpeg4v1 msmpeg4v2 msmpeg4v3 '
            'vc1 wmv1 wmv2 wmv3 mjpeg h263 flv cinepak dvvideo vp8 vp9 libdav1d pgssub dvdsub dvbsub"\n'
            "      --disable-network \\\n"
            "      --enable-protocol=file,pipe \\\n"
        )

    def test_legacy_xvid_and_wmv_decoder_coverage_is_required(self):
        from verify_nextlib_source import REQUIRED_LOCAL_DECODERS

        self.assertTrue({"mpeg4", "msmpeg4v3", "vc1", "wmv3", "mjpeg"}.issubset(REQUIRED_LOCAL_DECODERS))
        with tempfile.TemporaryDirectory() as temporary_directory:
            path = pathlib.Path(temporary_directory) / "setup.sh"
            path.write_text(
                "FFMPEG_VERSION=9.0.3\n"
                'ENABLED_DECODERS="h264 hevc"\n'
                "      --disable-network \\\n"
                "      --enable-protocol=file,pipe \\\n",
                encoding="utf-8",
            )
            with self.assertRaisesRegex(ValueError, "local decoder allowlist is missing"):
                validate_setup_script(path)

    def test_mpeg4_part2_ffmpeg_renderer_mapping_is_required(self):
        upstream = ROOT / "vendor/nextlib/media3ext/src/main/java/io/github/anilbeesetti/nextlib/media3ext/ffdecoder/FfmpegLibrary.java"
        upstream_source = upstream.read_text(encoding="utf-8")
        anchor = 'case MimeTypes.VIDEO_MPEG -> "mpegvideo";'
        self.assertEqual(upstream_source.count(anchor), 1)
        patched_source = upstream_source.replace(
            anchor,
            'case "video/mp4v-es" -> "mpeg4";\n      ' + anchor,
        )
        with tempfile.TemporaryDirectory() as temporary_directory:
            path = pathlib.Path(temporary_directory) / "FfmpegLibrary.java"
            path.write_text(patched_source, encoding="utf-8")
            validate_legacy_video_codec_mapping(path)

            path.write_text('case MimeTypes.VIDEO_MPEG -> "mpegvideo";\n', encoding="utf-8")
            with self.assertRaisesRegex(ValueError, "must map MPEG-4 Part 2"):
                validate_legacy_video_codec_mapping(path)

    def test_legacy_avi_fixture_reaches_ffmpeg_through_local_saf_content(self):
        workflow = (ROOT / ".github/workflows/ci.yml").read_text(encoding="utf-8")
        android_test = (
            ROOT / "app/src/androidTest/java/com/mangoloads/player/ui/library/LocalPlaybackAndroidTest.kt"
        ).read_text(encoding="utf-8")
        generator = (ROOT / "scripts/generate_ci_fixtures.sh").read_text(encoding="utf-8")
        self.assertIn("scripts/stage_ci_fixtures.py", workflow)
        self.assertIn("-c:v mpeg4 -vtag XVID", generator)
        self.assertIn('"$out/synthetic-xvid.avi"', generator)
        self.assertIn('assets.open("synthetic-xvid.avi")', android_test)
        self.assertIn('selectVideoDecoder(DecoderMode.FFMPEG)', android_test)
        self.assertIn('content://com.mangoloads.player.synthetic/video', android_test)
        self.assertIn("bundledFfmpegDecodesLegacyXvidAndLocalSidecarFromSelectedContentUri", android_test)
        self.assertIn("Synthetic Xvid sidecar caption", android_test)
        start = android_test.index("fun bundledFfmpegDecodesLegacyXvidAndLocalSidecarFromSelectedContentUri")
        end = android_test.index("\n    @Test", start)
        legacy_test = android_test[start:end]
        self.assertNotIn("engineReference.get().player.playbackState", legacy_test)
        self.assertIn("onPlaybackStateChanged(state: Int)", legacy_test)
        self.assertIn("tracksSnapshot.set(tracks)", legacy_test)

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
            if "ENABLED_DECODERS=" not in text:
                from verify_nextlib_source import REQUIRED_LOCAL_DECODERS

                allowlist = 'ENABLED_DECODERS="' + " ".join(sorted(REQUIRED_LOCAL_DECODERS)) + '"\n'
                text = text.replace("FFMPEG_VERSION=9.0.3\n", "FFMPEG_VERSION=9.0.3\n" + allowlist)
            path.write_text(text, encoding="utf-8")
            validate_setup_script(path)


if __name__ == "__main__":
    unittest.main()
