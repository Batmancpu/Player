"""Regression checks for the intentionally separate brrPlayer package identity."""
from pathlib import Path
import re
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]

class AppIdentityTest(unittest.TestCase):
    def test_namespace_and_application_id_are_brrplayer(self):
        source = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
        self.assertRegex(source, r'namespace\s*=\s*"com\.mangoloads\.player"')
        self.assertRegex(source, r'applicationId\s*=\s*"com\.mangoloads\.player"')

    def test_manifest_uses_adaptive_brand_icon_and_no_backup(self):
        root = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot()
        app = root.find("application")
        self.assertIsNotNone(app)
        self.assertEqual("false", app.get("{http://schemas.android.com/apk/res/android}allowBackup"))
        self.assertEqual("@mipmap/ic_launcher", app.get("{http://schemas.android.com/apk/res/android}icon"))
        self.assertTrue((ROOT / "app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml").is_file())
        res = ROOT / "app/src/main/res"
        mark = (res / "drawable-nodpi/brrplayer_brand_mark.webp").read_bytes()
        self.assertEqual(b"RIFF", mark[:4])
        self.assertEqual(b"WEBPVP8X", mark[8:16])
        self.assertEqual((256, 256), tuple(1 + int.from_bytes(mark[i:i+3], "little") for i in (24, 27)))
        self.assertTrue(mark[20] & 0x10, "brand mark must retain transparency")
        self.assertFalse((res / "drawable-nodpi/brrplayer_launcher_foreground.png").exists())
        android = "{http://schemas.android.com/apk/res/android}"
        foreground = ET.parse(res / "drawable/brrplayer_launcher_foreground.xml").getroot()
        self.assertEqual("@drawable/brrplayer_brand_mark", foreground.get(android + "drawable"))
        for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
            for qualifier in ("v26", "v33"):
                icon = ET.parse(res / f"mipmap-anydpi-{qualifier}" / name).getroot()
                self.assertEqual("@drawable/brrplayer_launcher_foreground", icon.find("foreground").get(android + "drawable"))
                if qualifier == "v33":
                    self.assertEqual("@drawable/brrplayer_icon_monochrome", icon.find("monochrome").get(android + "drawable"))
        self.assertEqual("@mipmap/ic_launcher_round", app.get(android + "roundIcon"))
        mono = ET.parse(res / "drawable/brrplayer_icon_monochrome.xml").getroot()
        self.assertEqual("vector", mono.tag)
        self.assertTrue(mono.findall(".//path"))
        for variant in ("values", "values-night"):
            palette = ET.parse(res / variant / "colors.xml").getroot()
            self.assertIsNotNone(palette.find("color[@name='brrplayer_icon_background']"))
        self.assertIn("brrplayer_brand_mark.webp", (ROOT / "README.md").read_text(encoding="utf-8"))

    def test_release_optimization_is_enabled_and_benchmark_inherits_release(self):
        source = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
        release = source.split('getByName("release") {', 1)[1].split('create("benchmark")', 1)[0]
        self.assertIn("optimization {", release)
        self.assertIn("enable = true", release)
        self.assertIn('initWith(getByName("release"))', source)

    def test_r8_variant_gets_ci_only_android_launch_smoke(self):
        workflow = (ROOT / ".github/workflows/ci.yml").read_text(encoding="utf-8")
        smoke = (ROOT / "scripts/smoke_minified_app.sh").read_text(encoding="utf-8")
        self.assertIn(":app:assembleBenchmark", workflow)
        self.assertIn("scripts/smoke_minified_app.sh app/build/outputs/apk/benchmark/app-benchmark.apk", workflow)
        self.assertIn("com.mangoloads.player.benchmark", smoke)
        self.assertIn("Choose library folder", smoke)
        self.assertIn("Never uploads or publishes this APK", smoke)

    def test_android_12_startup_uses_brrplayer_brand_treatment(self):
        style = ET.parse(ROOT / "app/src/main/res/values-v31/styles.xml").getroot()
        theme = next(node for node in style.findall("style") if node.get("name") == "Theme.brrPlayer")
        items = {node.get("name").split(":")[-1]: node.text for node in theme.findall("item")}
        self.assertEqual("@drawable/brrplayer_splash_mark", items["windowSplashScreenAnimatedIcon"])
        splash = ET.parse(ROOT / "app/src/main/res/drawable/brrplayer_splash_mark.xml").getroot()
        self.assertEqual("@drawable/brrplayer_brand_mark", splash.get("{http://schemas.android.com/apk/res/android}drawable"))
        self.assertEqual("@color/brrplayer_splash_background", items["windowSplashScreenBackground"])

    def test_display_name_and_room_schema_snapshots_are_migrated(self):
        strings = ET.parse(ROOT / "app/src/main/res/values/strings.xml").getroot()
        app_name = next(node for node in strings.findall("string") if node.get("name") == "app_name")
        self.assertEqual("brrPlayer", app_name.text)
        schema_dir = ROOT / "app/schemas/com.mangoloads.player.ui.library.PlayerLibraryDatabase"
        schemas = {p.name for p in schema_dir.glob("*.json")}
        # v7 is first generated by the exact KSP CI run, then checked in byte-for-byte.
        historical = {f"{version}.json" for version in range(1, 7)}
        self.assertIn(schemas, (historical, historical | {"7.json"}))

    def test_room_schema_writers_are_serialized_between_android_variants(self):
        source = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
        self.assertIn('tasks.matching { it.name == "kspBenchmarkKotlin" }.configureEach {\n    mustRunAfter("kspDebugKotlin")', source)
        self.assertIn('tasks.matching { it.name == "kspReleaseKotlin" }.configureEach {\n    mustRunAfter("kspDebugKotlin", "kspBenchmarkKotlin", "kspDevelopmentKotlin")', source)

    def test_room_v7_schema_is_logged_after_structural_validation(self):
        workflow = (ROOT / ".github/workflows/ci.yml").read_text(encoding="utf-8")
        self.assertIn("ROOM_SCHEMA_7_JSON_BEGIN", workflow)
        self.assertIn('json.dumps(schemas["7"]', workflow)
        validated = workflow.index('print("Verified historical Room v1-v6 schemas and the v7 nullable local revision index")')
        start = workflow.index('print("ROOM_SCHEMA_7_JSON_BEGIN")')
        end = workflow.index('print("ROOM_SCHEMA_7_JSON_END")')
        self.assertLess(validated, start)
        self.assertLess(start, end)

    def test_room_revision_verifier_accepts_omitted_nullable_flag_but_rejects_not_null(self):
        workflow = (ROOT / ".github/workflows/ci.yml").read_text(encoding="utf-8")
        start = workflow.index('          if [field["columnName"] for field in revisions]')
        end = workflow.index('          print("Verified historical', start)
        verifier = compile("\n".join(line[10:] for line in workflow[start:end].splitlines()), "room-v7-gate", "exec")
        cols = [{"columnName": name, "affinity": "INTEGER"} for name in ("sizeBytes", "modifiedAtEpochMs")]
        exec(verifier, {"revisions": cols})
        exec(verifier, {"revisions": [{**col, "notNull": False} for col in cols]})
        for column_override in ({"notNull": True}, {"notNull": None}, {"affinity": "TEXT"}, {"defaultValue": "0"}):
            with self.assertRaises(SystemExit):
                exec(verifier, {"revisions": [cols[0], {**cols[1], **column_override}]})

    def test_app_source_no_longer_declares_legacy_package(self):
        for root in (ROOT / "app/src/main", ROOT / "app/src/debug", ROOT / "app/src/test", ROOT / "app/src/androidTest"):
            for source in root.rglob("*.kt"):
                self.assertNotIn("com.batmancpu.player", source.read_text(encoding="utf-8"), str(source))

    def test_visible_app_copy_uses_brrplayer_brand(self):
        for path in (ROOT / "app/src/main/res/values/strings.xml",):
            root = ET.parse(path).getroot()
            for node in root.iter("string"):
                self.assertNotRegex(node.text or "", r"\bPlayer\b", f"stale product name in {node.get('name')}")

if __name__ == "__main__":
    unittest.main()
