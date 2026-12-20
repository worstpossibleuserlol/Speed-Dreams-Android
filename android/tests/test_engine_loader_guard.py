import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grloadac.cpp"


class Ac3dMaterialBoundsTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.text = SOURCE.read_text(encoding="utf-8")

    def test_material_capacity_is_checked_before_allocation(self):
        check = self.text.index("if (num_materials >= MAX_MATERIALS)")
        allocation = self.text.index("mlist [ num_materials ] = new _ssgMaterial")
        self.assertLess(check, allocation)

    def test_material_indices_are_checked_before_array_access(self):
        guard = self.text.index("if (mat < 0 || mat >= num_materials || mat >= MAX_MATERIALS")
        read = self.text.index("current_material = mlist[mat];", guard)
        self.assertLess(guard, read)
        self.assertIn("!mlist[mat] || !clist[mat]", self.text[guard:read])

    def test_invalid_material_uses_non_null_fallback(self):
        self.assertIn("current_material = &fallback_material;", self.text)
        self.assertIn("current_colour = fallback_colour;", self.text)
        self.assertIn("static _ssgMaterial fallback_material", self.text)

    def test_malformed_material_keeps_its_slot_with_safe_values(self):
        malformed = self.text.index("Can't parse this MATERIAL", self.text.index("static int do_material"))
        fallback_copy = self.text.index("new _ssgMaterial(fallback_material)", malformed)
        fallback_colour = self.text.index("sgCopyVec4(clist[num_materials][0], fallback_colour[0])", malformed)
        next_increment = self.text.index("num_materials++", malformed)
        self.assertLess(fallback_copy, fallback_colour)
        self.assertLess(fallback_colour, next_increment)


if __name__ == "__main__":
    unittest.main()
