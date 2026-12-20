/* SPDX-License-Identifier: GPL-2.0-or-later */

import hashlib
import json
import tempfile
import sys
import unittest
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[2] / "tools"))

from install_speed_dreams_content import InstallError, install_manifest


class OfficialContentInstallerTests(unittest.TestCase):
    def make_manifest(self, root: Path, archive: Path, kind="cars", directory="demo"):
        payload = archive.read_bytes()
        manifest = {
            "assets": [{
                "kind": kind,
                "directory": directory,
                "name": "Demo",
                "author": "Test",
                "license": "CC0-1.0",
                "url": "https://example.invalid/demo.zip",
                "sha256": hashlib.sha256(payload).hexdigest(),
                "size_bytes": len(payload),
                "local_archive": str(archive),
            }]
        }
        path = root / "official-content.json"
        path.write_text(json.dumps(manifest), encoding="utf-8")
        return path

    def test_installs_zip_with_kind_and_package_prefix(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            archive = root / "demo.archive"
            with zipfile.ZipFile(archive, "w") as bundle:
                bundle.writestr("data/cars/demo/car.xml", "<car/>")
                bundle.writestr("cars/demo/models/body.ac", "model")
            manifest = self.make_manifest(root, archive)
            data = root / "data"
            report = install_manifest(manifest, data)
            self.assertEqual(report["installed_count"], 1)
            self.assertTrue((data / "cars/demo/car.xml").is_file())
            self.assertTrue((data / "cars/demo/models/body.ac").is_file())
            self.assertTrue((data / "licenses/official-content/cars/demo.json").is_file())

    def test_rejects_zip_path_traversal(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            archive = root / "bad.archive"
            with zipfile.ZipFile(archive, "w") as bundle:
                bundle.writestr("../escape.txt", "no")
            manifest = self.make_manifest(root, archive)
            with self.assertRaises(InstallError):
                install_manifest(manifest, root / "data")
            self.assertFalse((root / "escape.txt").exists())

    def test_rejects_unsafe_manifest_package_directory(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            archive = root / "demo.archive"
            with zipfile.ZipFile(archive, "w") as bundle:
                bundle.writestr("car.xml", "<car/>")
            manifest = self.make_manifest(root, archive, directory="../escape")
            with self.assertRaises(InstallError):
                install_manifest(manifest, root / "data")

    def test_rejects_duplicate_package_paths(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            archive = root / "duplicate.archive"
            with zipfile.ZipFile(archive, "w") as bundle:
                bundle.writestr("demo/car.xml", "one")
                bundle.writestr("demo/car.xml", "two")
            manifest = self.make_manifest(root, archive)
            with self.assertRaises(InstallError):
                install_manifest(manifest, root / "data")


if __name__ == "__main__":
    unittest.main()
