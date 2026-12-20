import unittest

from import_speed_dreams_content import (
    ImportErrorSafe,
    license_is_approved,
    select_assets,
    validate_asset,
)


def sample_asset(**overrides):
    value = {
        "name": "Example GT",
        "category": "sport",
        "directory": "example-gt",
        "url": "https://files.speed-dreams.net/public/example",
        "hash": "a" * 64,
        "hashtype": "sha256",
        "size": "4096",
        "author": "Example Author",
        "license": "Free Art License",
        "revision": "1",
    }
    value.update(overrides)
    return value


class LicenseTests(unittest.TestCase):
    def test_accepts_free_art_license(self):
        self.assertTrue(license_is_approved("Free Art License"))

    def test_accepts_creative_commons(self):
        self.assertTrue(license_is_approved("Creative Commons Attribution 4.0 International"))

    def test_accepts_explicit_dual_license(self):
        self.assertTrue(license_is_approved("Free Art License, GPLv2-or-later"))

    def test_rejects_ambiguous_label(self):
        self.assertFalse(license_is_approved("GNU Public License (v2?)"))

    def test_rejects_unknown_or_missing_label(self):
        self.assertFalse(license_is_approved("All rights reserved"))
        self.assertFalse(license_is_approved(""))


class AssetValidationTests(unittest.TestCase):
    def test_normalizes_hash_and_size(self):
        result = validate_asset("cars", sample_asset(hash="A" * 64), 1024 * 1024)
        self.assertEqual(result["sha256"], "a" * 64)
        self.assertEqual(result["size_bytes"], 4096)

    def test_rejects_path_traversal(self):
        with self.assertRaises(ImportErrorSafe):
            validate_asset("cars", sample_asset(directory="../outside"), 1024 * 1024)

    def test_rejects_non_https(self):
        with self.assertRaises(ImportErrorSafe):
            validate_asset("cars", sample_asset(url="http://example.test/car.zip"), 1024 * 1024)

    def test_rejects_invalid_digest(self):
        with self.assertRaises(ImportErrorSafe):
            validate_asset("cars", sample_asset(hash="not-a-hash"), 1024 * 1024)

    def test_rejects_excessive_size(self):
        with self.assertRaises(ImportErrorSafe):
            validate_asset("cars", sample_asset(size="2048"), 1024)


class CatalogSelectionTests(unittest.TestCase):
    def test_filters_unknown_license_and_preserves_kinds(self):
        catalog = {
            "cars": [
                sample_asset(),
                sample_asset(name="Unverified", directory="unverified", license="GNU Public License (v2?)"),
            ],
            "tracks": [
                sample_asset(name="Circuit", directory="circuit", license="CC BY 4.0"),
            ],
        }
        selected, skipped = select_assets(catalog, "all", 1024 * 1024)
        self.assertEqual([entry["kind"] for entry in selected], ["cars", "tracks"])
        self.assertEqual(len(skipped), 1)

    def test_kind_filter_only_selects_requested_type(self):
        catalog = {"cars": [sample_asset()], "tracks": [sample_asset(directory="track")]}
        selected, skipped = select_assets(catalog, "cars", 1024 * 1024)
        self.assertEqual(len(selected), 1)
        self.assertEqual(selected[0]["kind"], "cars")
        self.assertEqual(skipped, [])

    def test_missing_catalog_section_is_an_error(self):
        with self.assertRaises(ImportErrorSafe):
            select_assets({"cars": []}, "all", 1024 * 1024)


if __name__ == "__main__":
    unittest.main()
