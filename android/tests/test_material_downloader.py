import importlib.util
import pathlib
import sys
import tempfile
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
MODULE_PATH = ROOT / "android/download-materials.py"
SPEC = importlib.util.spec_from_file_location("speed_dreams_download_materials", MODULE_PATH)
MODULE = importlib.util.module_from_spec(SPEC)
sys.modules[SPEC.name] = MODULE
SPEC.loader.exec_module(MODULE)


class MaterialDownloaderTests(unittest.TestCase):
    def test_material_prefix_is_not_duplicated_in_staged_output_path(self):
        with tempfile.TemporaryDirectory(prefix="sd-material-path-") as temporary:
            root = pathlib.Path(temporary)
            source_root = root / "vendor"
            output_root = root / "output"
            vendor = "polyhaven-ground-terrain"
            material = "mud_forest"
            source_path = "mud_forest/2k/mud_forest_diff_2k.jpg"
            source = source_root / vendor / source_path
            source.parent.mkdir(parents=True)
            payload = b"\\xff\\xd8\\xff" + b"fixture-jpeg-data" * 128
            source.write_bytes(payload)

            row = {
                "vendor": vendor,
                "material": material,
                "repository": "example/materials",
                "revision": "0123456789abcdef",
            }
            result = MODULE.download_map(
                row, "diffuse", source_path, source_root, output_root
            )

            expected = (
                output_root / "sd-enhanced" / vendor / material /
                "2k" / "mud_forest_diff_2k.jpg"
            )
            duplicated = (
                output_root / "sd-enhanced" / vendor / material /
                material / "2k" / "mud_forest_diff_2k.jpg"
            )
            self.assertTrue(expected.is_file())
            self.assertEqual(expected.read_bytes(), payload)
            self.assertFalse(duplicated.exists())
            self.assertEqual(
                result["target"],
                f"sd-enhanced/{vendor}/{material}/2k/mud_forest_diff_2k.jpg",
            )


if __name__ == "__main__":
    unittest.main()
