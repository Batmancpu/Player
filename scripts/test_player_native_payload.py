from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

from player_native_payload import LIBRARIES, MANIFEST


class NativePayloadTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.directory = Path(temp.name)
        self.seed = self.directory / "seed"
        abi = "arm64-v8a"
        libraries = self.seed / "lib" / abi
        libraries.mkdir(parents=True)
        for name in LIBRARIES:
            header = bytearray(20)
            header[:6] = b"\x7fELF\x02\x01"
            header[18:20] = (183).to_bytes(2, "little")
            (libraries / f"lib{name}.so").write_bytes(header)
        for header in ("ass/ass.h", "libavcodec/avcodec.h"):
            path = self.seed / "include" / abi / header
            path.parent.mkdir(parents=True)
            path.write_text("synthetic header")
        licenses = self.seed / "licenses"
        licenses.mkdir()
        for index in range(7):
            (licenses / str(index)).write_text("synthetic license")
        self.validator = Path(__file__).with_name("player_native_payload.py")

    def run_tool(self, mode, key="test-inputs", *flags):
        return subprocess.run(
            [sys.executable, str(self.validator), mode, str(self.seed), "--key", key,
             "--abis", "arm64-v8a", *flags],
            text=True, capture_output=True,
        )

    def test_exact_payload_can_be_installed(self):
        self.assertEqual(self.run_tool("record").returncode, 0)
        self.assertEqual(self.run_tool("verify").returncode, 0)
        target = self.directory / "installed"
        self.assertEqual(self.run_tool("install", "test-inputs", "--output", str(target)).returncode, 0)
        self.assertTrue((target / "lib" / "arm64-v8a" / "libavcodec.so").is_file())
        self.assertFalse((target / MANIFEST).exists())

    def test_changed_inputs_and_tampering_are_rejected(self):
        self.assertEqual(self.run_tool("record").returncode, 0)
        self.assertNotEqual(self.run_tool("verify", "changed").returncode, 0)
        (self.seed / "licenses" / "0").write_text("changed")
        self.assertNotEqual(self.run_tool("verify").returncode, 0)

    def test_wrong_elf_is_rejected_even_on_record(self):
        path = self.seed / "lib" / "arm64-v8a" / "libavcodec.so"
        header = bytearray(path.read_bytes())
        header[18:20] = (62).to_bytes(2, "little")
        path.write_bytes(header)
        self.assertNotEqual(self.run_tool("record").returncode, 0)
