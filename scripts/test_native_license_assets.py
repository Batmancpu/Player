import pathlib
import tempfile
import unittest
import zipfile

import verify_native_license_assets as license_assets


class NativeLicenseAssetsTest(unittest.TestCase):
    def _apk(self, include_native: bool = True) -> pathlib.Path:
        self.temp_dir = tempfile.TemporaryDirectory()
        path = pathlib.Path(self.temp_dir.name) / "candidate.apk"
        names = set(license_assets.APP_LICENSES)
        if include_native:
            names |= license_assets.NEXTLIB_NATIVE_LICENSES
        with zipfile.ZipFile(path, "w") as archive:
            for name in names:
                archive.writestr(name, b"license notice " * 40)
        return path

    def test_complete_license_set_is_accepted(self):
        apk = self._apk()
        try:
            license_assets.verify(apk)
        finally:
            self.temp_dir.cleanup()

    def test_missing_transitive_native_notice_fails_closed(self):
        apk = self._apk(include_native=False)
        try:
            with self.assertRaisesRegex(ValueError, "libass-0.17.5/COPYING"):
                license_assets.verify(apk)
        finally:
            self.temp_dir.cleanup()

    def test_non_apk_archive_is_rejected(self):
        self.temp_dir = tempfile.TemporaryDirectory()
        path = pathlib.Path(self.temp_dir.name) / "not-an-apk"
        path.write_text("not zip data")
        try:
            with self.assertRaisesRegex(ValueError, "Not a valid APK archive"):
                license_assets.verify(path)
        finally:
            self.temp_dir.cleanup()


if __name__ == "__main__":
    unittest.main()
