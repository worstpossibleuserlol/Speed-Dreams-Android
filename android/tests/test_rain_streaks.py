import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grrain.cpp"


class RainStreakSafetyTests(unittest.TestCase):
    def test_slice_count_is_validated_before_angular_division(self):
        text = SOURCE.read_text(encoding="utf-8")
        start = text.index("cGrRain::drawCone")
        end = text.index("cGrRain::drawRain", start)
        body = text[start:end]
        self.assertLess(body.index("if (slices <= 0)"),
                        body.index("SG_PI * 2.0f / (float)slices"))
        self.assertLess(body.index("if (slices > MAX_RAIN_SLICE)"),
                        body.index("for( int i = 0 ; i < slices ; i++ )"))

    def test_streak_phase_and_length_use_bounded_helpers(self):
        text = SOURCE.read_text(encoding="utf-8")
        start = text.index("cGrRain::drawCone")
        end = text.index("cGrRain::drawRain", start)
        body = text[start:end]
        self.assertIn("sdwindshield::safeStreakPeriod(", body)
        self.assertIn("sdwindshield::safeStreakPhase(elapsed_time, speedf)", body)
        self.assertIn("sdwindshield::safeStreakLength(", body)
        self.assertNotIn("fmod((float) elapsed_time, speedf) / speedf", body)


if __name__ == "__main__":
    unittest.main()
