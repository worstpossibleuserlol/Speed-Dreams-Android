import hashlib
import tempfile
import unittest
import sys
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from import_polyhaven_assets import (
    AssetImportError,
    _resolution_candidates,
    download_one,
    resolve_asset,
    resolve_texture_files,
    safe_https_url,
)


def file_meta(name: str, payload: bytes = b"texture bytes") -> dict:
    import hashlib
    return {
        "url": f"https://dl.polyhaven.org/file/ph-assets/{name}.jpg",
        "size": len(payload),
        "md5": hashlib.md5(payload).hexdigest(),
    }


class FakeResponse:
    def __init__(self, payload: bytes, url: str, status: int = 200):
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


class PolyHavenImporterTests(unittest.TestCase):
    def make_files(self, resolution="16k"):
        payloads = {
            "diffuse": b"diffuse-map",
            "normal": b"normal-map",
            "rough": b"roughness-map",
            "ao": b"ao-map",
            "arm": b"arm-map",
        }
        def entry(name):
            return {
                "url": f"https://dl.polyhaven.org/file/ph-assets/{name}.jpg",
                "size": len(payloads[name]),
                "md5": hashlib.md5(payloads[name]).hexdigest(),
                "_payload": payloads[name],
            }
        files = {
            "Diffuse": {resolution: {"jpg": entry("diffuse")}},
            "nor_gl": {resolution: {"jpg": entry("normal")}},
            "Rough": {resolution: {"jpg": entry("rough")}},
            "AO": {resolution: {"jpg": entry("ao")}},
            "arm": {resolution: {"jpg": entry("arm")}},
        }
        return files, payloads

    def test_native_16k_resolution_is_selected_without_upscaling(self):
        tiers = _resolution_candidates("16k", [16384, 16384])
        self.assertEqual(tiers[0], "16k")
        self.assertIn("8k", tiers)

    def test_source_limited_to_8k_falls_back_to_native_8k(self):
        tiers = _resolution_candidates("16k", [8192, 8192])
        self.assertEqual(tiers[0], "8k")
        self.assertNotIn("16k", tiers)

    def test_texture_channels_resolve_to_same_native_tier(self):
        files, _ = self.make_files()
        info = {
            "name": "Test asphalt",
            "max_resolution": [16384, 16384],
        }
        resolved = resolve_texture_files(info, files, "16k")
        self.assertEqual(
            set(resolved),
            {"diffuse", "normal_gl", "roughness", "ambient_occlusion", "packed_arm"},
        )
        self.assertEqual(
            {item["resolution"] for item in resolved.values()},
            {"16k"},
        )

    def test_missing_gl_normal_is_rejected(self):
        files, _ = self.make_files()
        del files["nor_gl"]
        with self.assertRaises(AssetImportError):
            resolve_texture_files(
                {"name": "No normal", "max_resolution": [16384, 16384]},
                files,
                "16k",
            )

    def test_non_https_or_unapproved_host_is_rejected(self):
        for url in (
            "http://dl.polyhaven.org/file.jpg",
            "https://example.com/file.jpg",
            "https://user@dl.polyhaven.org/file.jpg",
            "https://dl.polyhaven.org:443/file.jpg",
        ):
            with self.subTest(url=url):
                with self.assertRaises(AssetImportError):
                    safe_https_url(url, "dl.polyhaven.org", "test")

    def test_download_verifies_provider_md5_and_records_sha256(self):
        payload = b"verified PBR texture"
        metadata = {
            "url": "https://dl.polyhaven.org/file/ph-assets/test.jpg",
            "md5": hashlib.md5(payload).hexdigest(),
            "size_bytes": len(payload),
        }
        with tempfile.TemporaryDirectory() as tmp:
            target = Path(tmp) / "test.jpg"
            response = FakeResponse(payload, metadata["url"])
            with patch("import_polyhaven_assets.urlopen", return_value=response):
                record = download_one(metadata, target)
            self.assertTrue(target.is_file())
            self.assertEqual(target.read_bytes(), payload)
            self.assertEqual(record["md5"], metadata["md5"])
            self.assertEqual(record["sha256"], hashlib.sha256(payload).hexdigest())

    def test_bad_download_digest_is_rejected_and_partial_removed(self):
        payload = b"wrong texture"
        metadata = {
            "url": "https://dl.polyhaven.org/file/ph-assets/test.jpg",
            "md5": "0" * 32,
            "size_bytes": len(payload),
        }
        with tempfile.TemporaryDirectory() as tmp:
            target = Path(tmp) / "test.jpg"
            response = FakeResponse(payload, metadata["url"])
            with patch("import_polyhaven_assets.urlopen", return_value=response):
                with self.assertRaises(AssetImportError):
                    download_one(metadata, target)
            self.assertFalse(target.exists())
            self.assertFalse(target.with_suffix(".jpg.part").exists())


if __name__ == "__main__":
    unittest.main()
