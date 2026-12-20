import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grvtxtable.cpp"


class CarShadowProjectionTests(unittest.TestCase):
    def test_car_index_is_checked_before_per_car_draw_data_access(self):
        text = SOURCE.read_text(encoding="utf-8")
        for signature in (
            "void cgrVtxTableCarPart::draw ()",
            "void cgrVtxTableCarPart::draw_geometry ()",
            "void cgrVtxTableCarPart::draw_geometry_array ()",
        ):
            start = text.index(signature)
            guard = text.index("if (!grCarInfo || _carIndex < 0 || _carIndex >= grNbCars)", start)
            first_access = text.index("grCarInfo[_carIndex]", guard) if "grCarInfo[_carIndex]" in text[guard:] else guard
            self.assertLess(guard, first_access)

    def test_shadow_projection_uses_safe_coordinate_helper(self):
        text = SOURCE.read_text(encoding="utf-8")
        self.assertIn("sdshadow::projectedCoordinate(", text)
        self.assertNotIn("(shad_xmax-shad_xmin)", text)
        self.assertNotIn("(shad_ymax-shad_ymin)", text)
        self.assertIn("sdshadow::finiteOr(grCarInfo[_carIndex].envAngle", text)


if __name__ == "__main__":
    unittest.main()
