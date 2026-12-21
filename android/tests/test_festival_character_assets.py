import importlib.util
import json
import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
STAGER = ROOT / "android/stage-festival-character-assets.py"
SPEC = importlib.util.spec_from_file_location("festival_asset_stager", STAGER)
STAGER_MODULE = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(STAGER_MODULE)


class FestivalCharacterAssetTests(unittest.TestCase):
    def test_git_blob_hash_uses_git_object_header(self):
        payload = b"pinned character data"
        self.assertEqual(
            STAGER_MODULE.git_blob_sha1(payload),
            "21cbc251bff2b8b16d8d7f20bb1ee58c50373f01",
        )

    def test_gltf_sanitizer_keeps_base_colour_and_rig_but_drops_unused_maps(self):
        source = {
            "asset": {"version": "2.0", "extras": {}},
            "images": [{"uri": "map-" + str(i) + ".png"} for i in range(7)],
            "textures": [{"source": i} for i in range(7)],
            "materials": [{
                "normalTexture": {"index": 0},
                "pbrMetallicRoughness": {
                    "baseColorTexture": {"index": 5},
                    "metallicRoughnessTexture": {"index": 6},
                },
            }],
            "skins": [{"joints": [1, 2, 3]}],
            "meshes": [{"name": "character-body"}],
            "nodes": [{"name": "root"}],
        }
        result = json.loads(
            STAGER_MODULE.sanitize_character_gltf(
                json.dumps(source).encode("utf-8"), "male"
            ).decode("utf-8")
        )
        self.assertEqual(len(result["images"]), 1)
        self.assertEqual(result["images"][0]["uri"], "map-5.png")
        self.assertEqual(len(result["textures"]), 1)
        self.assertEqual(result["textures"][0]["source"], 0)
        material = result["materials"][0]
        self.assertNotIn("normalTexture", material)
        self.assertNotIn("metallicRoughnessTexture",
                         material["pbrMetallicRoughness"])
        self.assertEqual(
            material["pbrMetallicRoughness"]["baseColorTexture"]["index"], 0
        )
        self.assertEqual(result["skins"][0]["joints"], [1, 2, 3])
        self.assertEqual(result["meshes"][0]["name"], "character-body")
        self.assertEqual(result["asset"]["extras"]["originalAuthor"], "Quaternius")
        self.assertEqual(result["asset"]["extras"]["license"], "CC0-1.0")

    def test_both_gender_models_and_preview_runtime_are_pinned(self):
        self.assertEqual(set(STAGER_MODULE.MODELS), {"male", "female"})
        for gender in ("male", "female"):
            model, model_hash = STAGER_MODULE.MODELS[gender]["gltf"]
            binary, binary_hash = STAGER_MODULE.MODELS[gender]["bin"]
            self.assertTrue(model.endswith(".gltf"))
            self.assertTrue(binary.endswith(".bin"))
            self.assertEqual(len(model_hash), 40)
            self.assertEqual(len(binary_hash), 40)
            self.assertEqual(len(STAGER_MODULE.MODELS[gender]["textures"]), 3)
        self.assertIn("js/three.min.js", STAGER_MODULE.THREE_FILES)
        self.assertIn("js/GLTFLoader.js", STAGER_MODULE.THREE_FILES)
        self.assertIn("js/SkeletonUtils.js", STAGER_MODULE.THREE_FILES)
        self.assertEqual(len(STAGER_MODULE.CHARACTER_COMMIT), 40)
        self.assertEqual(len(STAGER_MODULE.THREE_COMMIT), 40)


if __name__ == "__main__":
    unittest.main()
