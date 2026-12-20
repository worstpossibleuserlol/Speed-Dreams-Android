import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grbackground.cpp"


class SkyLightingChannelTests(unittest.TestCase):
    def test_low_visibility_branch_uses_matching_rgb_sun_channels(self):
        text = SOURCE.read_text(encoding="utf-8")
        start = text.index("    else\n    {\n        SceneAmbiant[0]", text.index("void grUpdateLight"))
        end = text.index("\n    }", start) + len("\n    }")
        block = text[start:end]
        for channel in range(3):
            self.assertIn(
                f"SceneAmbiant[{channel}] = (sun_color[{channel}]*0.25f",
                block,
            )
            self.assertIn(
                f"SceneDiffuse[{channel}] = (sun_color[{channel}]*0.25f",
                block,
            )
            self.assertIn(
                f"SceneSpecular[{channel}] = sun_color[{channel}] * sky_brightness;",
                block,
            )

    def test_low_visibility_branch_does_not_duplicate_red_channel(self):
        text = SOURCE.read_text(encoding="utf-8")
        start = text.index("    else\n    {\n        SceneAmbiant[0]", text.index("void grUpdateLight"))
        end = text.index("\n    }", start) + len("\n    }")
        block = text[start:end]
        for line in block.splitlines():
            if "SceneAmbiant[1]" in line or "SceneAmbiant[2]" in line:
                self.assertNotIn("sun_color[0]", line)
            if "SceneDiffuse[1]" in line or "SceneDiffuse[2]" in line:
                self.assertNotIn("sun_color[0]", line)
            if "SceneSpecular[1]" in line or "SceneSpecular[2]" in line:
                self.assertNotIn("sun_color[0]", line)


if __name__ == "__main__":
    unittest.main()
