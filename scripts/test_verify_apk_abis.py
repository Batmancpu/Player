import tempfile
import unittest
import zipfile
from pathlib import Path

from verify_apk_abis import inspect_apk_abis, verify_apk_abis


class VerifyApkAbisTest(unittest.TestCase):
    def make_apk(self, path: Path, abis: tuple[str, ...]) -> Path:
        with zipfile.ZipFile(path, "w", compression=zipfile.ZIP_DEFLATED) as archive:
            for index, abi in enumerate(abis):
                archive.writestr(f"lib/{abi}/libcodec{index}.so", b"A" * 4096)
            archive.writestr("classes.dex", b"dex")
        return path

    def test_reports_compressed_and_uncompressed_native_sizes(self):
        with tempfile.TemporaryDirectory() as temporary_directory:
            apk = self.make_apk(Path(temporary_directory) / "app.apk", ("arm64-v8a", "x86_64"))
            abis, sizes = inspect_apk_abis(apk)
            self.assertEqual(abis, {"arm64-v8a", "x86_64"})
            self.assertEqual(sizes["arm64-v8a"][0], 4096)
            self.assertLess(sizes["arm64-v8a"][1], sizes["arm64-v8a"][0])

    def test_accepts_only_the_declared_architectures(self):
        with tempfile.TemporaryDirectory() as temporary_directory:
            apk = self.make_apk(Path(temporary_directory) / "release.apk", ("arm64-v8a",))
            self.assertEqual(set(verify_apk_abis(apk, {"arm64-v8a"})), {"arm64-v8a"})
            with self.assertRaisesRegex(ValueError, "Unexpected native ABIs"):
                verify_apk_abis(apk, {"arm64-v8a", "x86_64"})

    def test_rejects_empty_native_payloads(self):
        with tempfile.TemporaryDirectory() as temporary_directory:
            apk = Path(temporary_directory) / "empty.apk"
            with zipfile.ZipFile(apk, "w") as archive:
                archive.writestr("classes.dex", b"dex")
            with self.assertRaisesRegex(ValueError, "contains no native libraries"):
                verify_apk_abis(apk, {"arm64-v8a"})


if __name__ == "__main__":
    unittest.main()
