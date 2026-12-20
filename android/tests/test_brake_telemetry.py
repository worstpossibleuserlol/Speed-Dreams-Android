import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
WHEEL = ROOT / "engine/speed-dreams-code/src/modules/simu/simuv5/wheel.cpp"
BOARD = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grboard.cpp"


class BrakeTelemetryTests(unittest.TestCase):
    def test_simulation_exports_each_wheel_brake_temperature(self):
        text = WHEEL.read_text(encoding="utf-8")
        self.assertIn("car->carElt->_brakeTemp(index) = wheel->brake.temp;", text)
        self.assertLess(text.index("SimBrakeUpdate(car, wheel, &(wheel->brake));"),
                        text.index("car->carElt->_brakeTemp(index) = wheel->brake.temp;"))

    def test_advanced_hud_displays_all_four_brake_temperatures(self):
        text = BOARD.read_text(encoding="utf-8")
        for index in range(4):
            self.assertIn(f"car_->_brakeTemp({index})", text)
        self.assertIn("cool blue to hot orange", text)
        self.assertIn("0.10f + 0.90f * s", text)
        self.assertIn("0.95f * (1.0f - s) + 0.05f", text)


if __name__ == "__main__":
    unittest.main()
