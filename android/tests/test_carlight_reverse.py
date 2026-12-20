import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
LIGHTS = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grcarlight.cpp"
HEADER = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grcarlight.h"
CAR_HEADER = ROOT / "engine/speed-dreams-code/src/interfaces/car.h"


class ReverseLightTests(unittest.TestCase):
    def test_reverse_light_type_is_connected_to_reverse_gear(self):
        text = LIGHTS.read_text(encoding="utf-8")
        start = text.index("case LIGHT_TYPE_REVERSE:")
        end = text.index("default:", start)
        branch = text[start:end]
        self.assertIn("if (car->_gear == -1)", branch)
        self.assertIn("DoDraw = true", branch)

    def test_vehicle_interface_documents_reverse_as_minus_one(self):
        text = CAR_HEADER.read_text(encoding="utf-8")
        self.assertIn("[-1,MAX_GEARS - 2] for gear selection", text)

    def test_vehicle_light_model_reserves_two_reverse_lights(self):
        text = HEADER.read_text(encoding="utf-8")
        self.assertIn("2 reverse", text)
        self.assertIn("#define LIGHT_TYPE_REVERSE", text)
        self.assertIn("#define MAX_NUMBER_LIGHT 4+4+4+2", text)


if __name__ == "__main__":
    unittest.main()
