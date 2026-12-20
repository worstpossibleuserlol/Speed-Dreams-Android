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
    def test_creates_zip64_compatible_archive_and_checksum(self):
        with tempfile.TemporaryDirectory() as temporary:
            base = pathlib.Path(temporary)
            data = base / "data"
            (data / "cars" / "demo").mkdir(parents=True)
            (data / "cars" / "demo" / "car.dat").write_bytes(b"car-data")
            (data / "tracks").mkdir()
            (data / "tracks" / "track.dat").write_bytes(b"track-data")
            output = base / "main.1.org.speed_dreams.android.obb"
            subprocess.run([
                sys.executable, str(PACKAGER),
                "--data-dir", str(data), "--output", str(output)
            ], check=True, capture_output=True, text=True)
            with zipfile.ZipFile(output) as archive:
                self.assertIsNone(archive.testzip())
                self.assertEqual(
                    archive.read("speed-dreams-data/cars/demo/car.dat"),
                    b"car-data"
                )
                self.assertEqual(
                    archive.read("speed-dreams-data/tracks/track.dat"),
                    b"track-data"
                )
            expected = hashlib.sha256(output.read_bytes()).hexdigest()
            checksum = output.with_suffix(output.suffix + ".sha256").read_text()
            self.assertIn(expected, checksum)

    def test_rejects_symbolic_link_in_game_data(self):
        with tempfile.TemporaryDirectory() as temporary:
            base = pathlib.Path(temporary)
            data = base / "data"
            data.mkdir()
            outside = base / "outside"
            outside.write_text("not game data")
            (data / "linked").symlink_to(outside)
            output = base / "expansion.obb"
            result = subprocess.run([
                sys.executable, str(PACKAGER),
                "--data-dir", str(data), "--output", str(output)
            ], capture_output=True, text=True)
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("non-regular", result.stderr)


if __name__ == "__main__":
    unittest.main()
