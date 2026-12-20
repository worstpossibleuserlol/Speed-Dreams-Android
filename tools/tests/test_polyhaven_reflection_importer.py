import hashlib
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from import_polyhaven_reflection import (
    ImportErrorSafe,
    download,
    resolve_tonemapped,
)


class FakeResponse:
    def __init__(self, payload, url, status=200):
        self.payload = payload
        self.url = url
        self.status = status
        self.offset = 0

    def __enter__(self):
        return self

    def __exit__(self, *args):
        return False

    def geturl(self):
        return self.url

    def getcode(self):
        return self.status

    def read(self, size=-1):
        if size < 0:
            size = len(self.payload) - self.offset
        chunk = self.payload[self.offset:self.offset + size]
        self.offset += len(chunk)
        return chunk


class ReflectionImporterTests(unittest.TestCase):
    def selection(self):
        payload = b"\xff\xd8\xff" + b"test-image-data"
        return {
            "asset_id": "sunset_jhbcentral",
            "license": "CC0-1.0",
            "download_url": "https://dl.polyhaven.org/file/ph-assets/env.jpg",
            "size_bytes": len(payload),
            "md5": hashlib.md5(payload).hexdigest(),
        }, payload

    def test_resolve_tonemapped_metadata_from_official_api(self):
        selection, payload = self.selection()
        info = {"license": "CC0", "max_resolution": [24576, 12288]}
        files = {"tonemapped": {
            "url": selection["download_url"],
            "size": len(payload),
            "md5": selection["md5"],
        }}
        with patch("import_polyhaven_reflection.get_json", side_effect=[info, files]):
            resolved = resolve_tonemapped(selection)
        self.assertEqual(resolved["md5"], selection["md5"])
        self.assertEqual(resolved["size"], len(payload))

    def test_reject_changed_provider_digest(self):
        selection, payload = self.selection()
        info = {"license": "CC0"}
        files = {"tonemapped": {
            "url": selection["download_url"],
            "size": len(payload),
            "md5": "0" * 32,
        }}
        with patch("import_polyhaven_reflection.get_json", side_effect=[info, files]):
            with self.assertRaises(ImportErrorSafe):
                resolve_tonemapped(selection)

    def test_reject_non_cc0_source(self):
        selection, payload = self.selection()
        with patch("import_polyhaven_reflection.get_json",
                   side_effect=[{"license": "CC-BY"}, {}]):
            with self.assertRaises(ImportErrorSafe):
                resolve_tonemapped(selection)

    def test_download_verifies_md5_and_records_sha256(self):
        selection, payload = self.selection()
        meta = {
            "url": selection["download_url"],
            "size": len(payload),
            "md5": selection["md5"],
        }
        with tempfile.TemporaryDirectory() as tmp:
            target = Path(tmp) / "env-polyhaven.jpg"
            response = FakeResponse(payload, meta["url"])
            with patch("import_polyhaven_reflection.urlopen", return_value=response):
                result = download(meta, target)
            self.assertEqual(target.read_bytes(), payload)
            self.assertEqual(result["sha256"], hashlib.sha256(payload).hexdigest())
            self.assertEqual(result["md5"], meta["md5"])

    def test_invalid_asset_url_is_rejected(self):
        meta = {
            "url": "https://example.com/image.jpg",
            "size": 100,
            "md5": "0" * 32,
        }
        with tempfile.TemporaryDirectory() as tmp:
            with self.assertRaises(ImportErrorSafe):
                download(meta, Path(tmp) / "bad.jpg")


if __name__ == "__main__":
    unittest.main()
