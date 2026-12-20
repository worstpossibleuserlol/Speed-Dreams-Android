import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grtexture.cpp"


class TextureSamplingTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.text = SOURCE.read_text(encoding="utf-8")

    def test_sgi_upload_applies_anisotropy_after_successful_mipmap_upload(self):
        call = self.text.index("if (loadSGI_bool)\n        doAnisotropicFiltering();")
        upload = self.text.index(
            "loadSGI_bool = grMakeMipMaps(image, sgihdr->xsize, sgihdr->ysize, sgihdr->zsize, mipmap);"
        )
        self.assertLess(upload, call)

    def test_filtering_remains_extension_gated(self):
        start = self.text.index("static void doAnisotropicFiltering()")
        end = self.text.index("bool grLoadPngTexture", start)
        body = self.text[start:end]
        self.assertIn("GfglFeatures::AnisotropicFiltering", body)
        self.assertIn("GfglFeatures::InvalidInt", body)
        self.assertIn("GL_TEXTURE_MAX_ANISOTROPY_EXT", body)

    def test_mipmap_builder_has_a_bounded_minimum_size_fallback(self):
        start = self.text.index("bool grMakeMipMaps (GLubyte *image")
        end = self.text.index("void doAnisotropicFiltering", start)
        body = self.text[start:end]
        self.assertIn("(xsize <= 1 && ysize <= 1)", body)
        self.assertIn("++proxyAttempts >= 20", body)
        self.assertIn("xsize = std::max(1, xsize >> 1)", body)
        self.assertIn("ysize = std::max(1, ysize >> 1)", body)
        self.assertIn("grFreeMipLevels(texels)", body)

    def test_mipmap_allocation_and_level_count_are_checked(self):
        start = self.text.index("bool grMakeMipMaps (GLubyte *image")
        end = self.text.index("void doAnisotropicFiltering", start)
        body = self.text[start:end]
        self.assertIn("if (l2 >= 20)", body)
        self.assertIn("if (!texels[l2])", body)
        self.assertIn("std::numeric_limits<size_t>::max()", body)
        self.assertIn("zsize < 1 || zsize > 4", body)

    def test_png_and_jpeg_keep_the_shared_filtering_path(self):
        self.assertEqual(self.text.count("doAnisotropicFiltering();"), 4)  # declaration plus three upload paths


if __name__ == "__main__":
    unittest.main()
