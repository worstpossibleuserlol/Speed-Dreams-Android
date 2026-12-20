import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grbackground.cpp"


class SkyFogSafetyTests(unittest.TestCase):
    def test_dynamic_sky_is_checked_before_visibility_access(self):
        text = SOURCE.read_text(encoding="utf-8")
        start = text.index("grPreDrawSky(tSituation* s")
        body = text[start:]
        guard = body.index("if (grSkyDomeDistance && TheSky)")
        visibility = body.index("TheSky->getVisibility()", guard)
        self.assertLess(guard, visibility)

    def test_gl_fog_uses_bounded_density_helper(self):
        text = SOURCE.read_text(encoding="utf-8")
        self.assertIn("sdskyfog::fogDensity(", text)
        self.assertNotIn("sqrt_m_log01 / TheSky->getVisibility()", text)


if __name__ == "__main__":
    unittest.main()
