import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grvtxtable.cpp"
TEXTURE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grtexture.cpp"


class WetTrackRenderTests(unittest.TestCase):
    def test_live_track_water_modulates_upward_facing_geometry(self):
        text = SOURCE.read_text(encoding="utf-8")
        start = text.index("void cgrVtxTableTrackPart::draw_geometry")
        end = text.index("// cgrVtxTableCarPart class", start)
        body = text[start:end]
        self.assertIn("sdwettrack::waterFraction(grTrack->local.water)", body)
        self.assertIn("sdwettrack::diffuseMultiplier(", body)
        self.assertIn("num_normals > 0", body)
        self.assertIn("cl[i][0] * wetFactor", body)
        self.assertIn("cl[0][0] * wetFactor", body)

    def test_texture_unpack_alignment_is_restored_on_all_exit_paths(self):
        text = TEXTURE.read_text(encoding="utf-8")
        start = text.index("bool grMakeMipMaps (GLubyte *image")
        end = text.index("void doAnisotropicFiltering", start)
        body = text[start:end]
        save = body.index("glGetIntegerv(GL_UNPACK_ALIGNMENT, &oldUnpackAlignment)")
        set_one = body.index("glPixelStorei(GL_UNPACK_ALIGNMENT, 1)", save)
        fail_restore = body.index("glPixelStorei(GL_UNPACK_ALIGNMENT, oldUnpackAlignment)", set_one)
        final_restore = body.rindex("glPixelStorei(GL_UNPACK_ALIGNMENT, oldUnpackAlignment)")
        self.assertLess(save, set_one)
        self.assertLess(set_one, fail_restore)
        self.assertLess(fail_restore, final_restore)


if __name__ == "__main__":
    unittest.main()
