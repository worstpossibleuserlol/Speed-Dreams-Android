import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grvtxtable.cpp"


class MultiTextureBoundsTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.text = SOURCE.read_text(encoding="utf-8")

    def function_body(self, signature, next_signature):
        start = self.text.index(signature)
        end = self.text.index(next_signature, start)
        return self.text[start:end]

    def test_constructor_and_clone_clamp_supported_layer_count(self):
        self.assertIn("nTexMaps > NMaxTexMaps ? NMaxTexMaps : nTexMaps", self.text)
        self.assertIn("src->_nTexMaps > NMaxTexMaps ? NMaxTexMaps : src->_nTexMaps", self.text)

    def test_coordinate_accessor_checks_layer_and_coordinate_indexes(self):
        body = self.function_body(
            "float *cgrVtxTable::getMultiTexCoord",
            "cgrMultiTexState *cgrVtxTable::getMultiTexState"
        )
        self.assertIn("nStateInd < 0 || nStateInd >= NMaxTexMaps - 1", body)
        self.assertIn("nCoordInd < 0", body)
        self.assertIn("numCoordinates <= 0", body)
        self.assertIn("!_mTexCoords[nStateInd]", body)

    def test_state_accessors_reject_out_of_range_layer_indexes(self):
        getter = self.function_body(
            "cgrMultiTexState *cgrVtxTable::getMultiTexState",
            "void cgrVtxTable::setMultiTexState"
        )
        setter = self.function_body(
            "void cgrVtxTable::setMultiTexState",
            "void cgrVtxTable::draw_geometry_array"
        )
        self.assertIn("nStateInd < 0 || nStateInd >= NMaxTexMaps - 1", getter)
        self.assertIn("nStateInd < 0 || nStateInd >= NMaxTexMaps - 1", setter)
        self.assertLess(setter.index("if (nStateInd < 0"), setter.index("_mTexStates[nStateInd] = st;"))


if __name__ == "__main__":
    unittest.main()
