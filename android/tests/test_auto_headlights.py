import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grcarlight.cpp"


class WetWeatherLightTests(unittest.TestCase):
    def test_low_beams_and_running_lights_use_track_water(self):
        text = SOURCE.read_text(encoding="utf-8")
        self.assertIn("shouldEnableLowBeam(", text)
        self.assertIn("grTrack->local.water, grTrack->local.rain, grTrack->local.timeofday", text)
        self.assertIn("|| wetWeatherLights", text)
        self.assertIn("case LIGHT_TYPE_FRONT:", text)
        self.assertIn("case LIGHT_TYPE_REAR:", text)
        self.assertIn("case LIGHT_TYPE_REAR2:", text)

    def test_high_beam_remains_driver_controlled(self):
        text = SOURCE.read_text(encoding="utf-8")
        start = text.index("case LIGHT_TYPE_FRONT2:")
        end = text.index("case LIGHT_TYPE_REAR:", start)
        self.assertNotIn("wetWeatherLights", text[start:end])


if __name__ == "__main__":
    unittest.main()
