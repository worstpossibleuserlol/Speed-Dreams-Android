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

    def test_png_and_jpeg_keep_the_shared_filtering_path(self):
        self.assertEqual(self.text.count("doAnisotropicFiltering();"), 4)  # declaration plus three upload paths


if __name__ == "__main__":
    unittest.main()
