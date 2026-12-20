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
        limits = (ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/texture_limits.h").read_text(encoding="utf-8")
        self.assertIn("channels < 1 || channels > 4", limits)

    def test_all_texture_formats_enforce_a_decoded_memory_budget(self):
        text = self.text
        self.assertIn("sdtexture::isSafeDecodedImage(sgihdr->xsize", text)
        self.assertIn("sdtexture::isSafeDecodedImage(w, h, 4)", text)
        self.assertIn("new (std::nothrow)", text)
        limits = (ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/texture_limits.h").read_text(encoding="utf-8")
        self.assertIn("MAX_DECODED_TEXTURE_BYTES = 256u * 1024u * 1024u", limits)
        self.assertIn("std::numeric_limits<size_t>::max()", limits)

    def test_anisotropy_is_only_set_after_successful_png_and_jpeg_upload(self):
        for loader, next_loader in (("bool grLoadPngTexture", "bool grLoadJpegTexture"),
                                    ("bool grLoadJpegTexture", "} // namespace ssggraph")):
            start = self.text.index(loader)
            end = self.text.index(next_loader, start + len(loader))
            body = self.text[start:end]
            call = body.index("doAnisotropicFiltering();")
            success = body.index("if (res)", body.index("grMakeMipMaps"))
            self.assertLess(success, call)

    def test_png_and_jpeg_keep_the_shared_filtering_path(self):
        self.assertEqual(self.text.count("doAnisotropicFiltering();"), 4)  # declaration plus three upload paths


if __name__ == "__main__":
    unittest.main()
