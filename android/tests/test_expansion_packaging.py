import hashlib
import pathlib
import subprocess
import sys
import tempfile
import unittest
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[2]
PACKAGER = ROOT / "android/package-game-data-obb.py"


class ExpansionArchiveTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = pathlib.Path(self.temp.name)
        self.data = self.root / "data"
        (self.data / "cars").mkdir(parents=True)
        (self.data / "tracks").mkdir()
        (self.data / "textures" / "sd-enhanced").mkdir(parents=True)
        (self.data / "cars" / "sample.xml").write_text("<car/>", encoding="utf-8")
        (self.data / "tracks" / "sample.xml").write_text("<track/>", encoding="utf-8")
        (self.data / "textures" / "sd-enhanced" / "MANIFEST.json").write_text(
            '{"count":200,"materials":[{}]}', encoding="utf-8"
        )
        self.output = self.root / "out" / "main.1.org.speed_dreams.android.obb"

    def run_packager(self):
        return subprocess.run(
            [sys.executable, str(PACKAGER), "--data-dir", str(self.data),
             "--output", str(self.output)],
            check=False, capture_output=True, text=True
        )

    def test_packages_all_data_under_expected_root_and_writes_checksum(self):
        result = self.run_packager()
        self.assertEqual(result.returncode, 0, result.stderr)
        with zipfile.ZipFile(self.output) as archive:
            self.assertIsNone(archive.testzip())
            self.assertEqual(archive.read("speed-dreams-data/cars/sample.xml"), b"<car/>")
            self.assertEqual(archive.read("speed-dreams-data/tracks/sample.xml"), b"<track/>")
            manifest = archive.read(
                "speed-dreams-data/textures/sd-enhanced/MANIFEST.json"
            )
            self.assertIn(b'"count":200', manifest)
            self.assertEqual(len(archive.namelist()), 3)

        expected = hashlib.sha256(self.output.read_bytes()).hexdigest()
        checksum = self.output.with_suffix(self.output.suffix + ".sha256")
        self.assertEqual(checksum.read_text(encoding="ascii").split()[0], expected)

    def test_rejects_symlinked_files(self):
        outside = self.root / "outside.txt"
        outside.write_text("not part of data", encoding="utf-8")
        link = self.data / "cars" / "linked.txt"
        try:
            link.symlink_to(outside)
        except (OSError, NotImplementedError):
            self.skipTest("symlinks unavailable")
        result = self.run_packager()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("non-regular game data file", result.stderr)


if __name__ == "__main__":
    unittest.main()
