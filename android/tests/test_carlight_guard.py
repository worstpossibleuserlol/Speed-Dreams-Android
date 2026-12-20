import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grcarlight.cpp"


class CarLightCapacityTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.text = SOURCE.read_text(encoding="utf-8")

    def body(self, signature, next_marker):
        start = self.text.rindex(signature)
        end = self.text.index(next_marker, start)
        return self.text[start:end]

    def test_car_index_and_light_capacity_are_checked_before_array_write(self):
        body = self.body(
            "void grAddCarlight(tCarElt *car, int type, sgVec3 pos, double size)",
            "void grLinkCarlights"
        )
        car_guard = body.index("car->index >= grCarLightCount")
        capacity_guard = body.index("lightIndex >= MAX_NUMBER_LIGHT", car_guard)
        array_write = body.index("carLights->lightArray[lightIndex] =", capacity_guard)
        self.assertLess(car_guard, capacity_guard)
        self.assertLess(capacity_guard, array_write)
        self.assertIn("!car || !theCarslight", body)
        self.assertIn("!carLights->lightAnchor", body)

    def test_light_table_allocation_is_checked_before_initialization(self):
        body = self.body("void grInitCarlight(int index)", "void grShutdownCarlight")
        allocation = body.index("malloc(sizeof(tgrCarlight)")
        null_guard = body.index("if (!theCarslight)", allocation)
        initialize = body.index("memset(theCarslight", null_guard)
        self.assertLess(allocation, null_guard)
        self.assertLess(null_guard, initialize)

    def test_link_and_update_paths_validate_car_index(self):
        link = self.body("void grLinkCarlights(tCarElt *car)", "/* OLD version")
        self.assertIn("!car || !theCarslight", link)
        self.assertIn("car->index >= grCarLightCount", link)
        update = self.body(
            "void grUpdateCarlight(tCarElt *car,class cGrPerspCamera *curCam, int disp)",
            "} // namespace ssggraph"
        )
        self.assertIn("!car || !theCarslight", update)
        index_guard = update.index("car->index >= grCarLightCount")
        first_array_access = update.index("theCarslight[car->index]", index_guard)
        self.assertLess(index_guard, first_array_access)

    def test_reinitialization_shuts_down_previous_light_table(self):
        body = self.body("void grInitCarlight(int index)", "void grShutdownCarlight")
        cleanup = body.index("grShutdownCarlight();")
        allocation = body.index("malloc(sizeof(tgrCarlight)")
        self.assertLess(cleanup, allocation)

    def test_update_rejects_missing_per_car_anchor(self):
        body = self.body(
            "void grUpdateCarlight(tCarElt *car,class cGrPerspCamera *curCam, int disp)",
            "} // namespace ssggraph"
        )
        self.assertIn("!theCarslight[car->index].lightAnchor", body)
        self.assertLess(body.index("!theCarslight[car->index].lightAnchor"),
                        body.index("theCarslight[car->index].numberCarlight"))

    def test_nonpositive_car_count_is_rejected(self):
        body = self.body("void grInitCarlight(int index)", "void grShutdownCarlight")
        guard = body.index("if (index <= 0)")
        allocation = body.index("malloc(sizeof(tgrCarlight)")
        self.assertLess(guard, allocation)


if __name__ == "__main__":
    unittest.main()
