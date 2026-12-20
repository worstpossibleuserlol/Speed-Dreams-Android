import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SOURCE = ROOT / "engine/speed-dreams-code/src/modules/graphic/ssggraph/grloadac.cpp"


class Ac3dMaterialBoundsTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.text = SOURCE.read_text(encoding="utf-8")

    def body(self, signature, next_marker):
        start = self.text.rindex(signature)
        end = self.text.index(next_marker, start)
        return self.text[start:end]

    def test_material_capacity_is_checked_before_allocation(self):
        body = self.body("static int do_material ( char *s )", "static int do_object")
        guard = body.index("if (num_materials >= MAX_MATERIALS)")
        allocation = body.index("mlist [ num_materials ] = new _ssgMaterial")
        self.assertLess(guard, allocation)

    def test_material_indices_are_checked_before_array_access(self):
        body = self.body("static int do_mat ( char *s )", "static int do_refs")
        guard = body.index("if (mat < 0 || mat >= num_materials || mat >= MAX_MATERIALS")
        read = body.index("current_material = mlist[mat];", guard)
        self.assertLess(guard, read)
        self.assertIn("!mlist[mat] || !clist[mat]", body[guard:read])

    def test_invalid_material_uses_non_null_fallback(self):
        self.assertIn("current_material = &fallback_material;", self.text)
        self.assertIn("current_colour = fallback_colour;", self.text)
        self.assertIn("static _ssgMaterial fallback_material", self.text)

    def test_vertex_count_is_bounded_before_model_allocation(self):
        body = self.body("static int do_numvert  ( char *s )", "static int do_numsurf")
        guard = body.index("vertexCount < 0 || vertexCount > MAX_SAFE_AC3D_VERTICES")
        allocation = body.index("vtab = new sgVec3[nv]")
        read_record = body.index("if (!FGETS(buffer, 1024, loader_fd))", allocation)
        self.assertLess(guard, allocation)
        self.assertLess(allocation, read_record)

    def test_face_vertex_indices_are_checked_before_array_access(self):
        body = self.body("static int do_refs( char *s )", "static int do_kids")
        guard = body.index("tn < 3 || vtx < 0 || vtx >= nv")
        index_read = body.index("t0tab[vtx][0]", guard)
        self.assertLess(guard, index_read)
        self.assertIn("referenceCount > MAX_SAFE_AC3D_REFS", body)

    def test_strip_geometry_requires_a_valid_vertex_table(self):
        body = self.body("static int do_kids ( char *s )", "static int do_ignore")
        guard = body.index("if (nv <= 0 || !vtab")
        allocation = body.index("new ssgVertexArray(totalnv)", guard)
        self.assertLess(guard, allocation)

    def test_vertex_coordinates_reject_nonfinite_and_extreme_values(self):
        body = self.body("static int do_numvert  ( char *s )", "static int do_numsurf")
        guard = body.index("!std::isfinite(vtab[i][axis])")
        bound = body.index("std::fabs(vtab[i][axis]) > 1.0e7f", guard)
        transform = body.index("vtab[i][1] = -vtab[i][2]", bound)
        self.assertLess(guard, transform)
        self.assertLess(bound, transform)
        self.assertIn("!std::isfinite(ntab[i][axis])", body)

    def test_texture_coordinates_are_validated_before_ssg_array_insertion(self):
        body = self.body("static int do_refs( char *s )", "static int do_kids")
        guard = body.index("!std::isfinite(value)")
        bound = body.index("std::fabs(value) > 1.0e6f", guard)
        insert = body.index("tlist->add ( tc )", bound)
        self.assertLess(guard, insert)
        self.assertLess(bound, insert)
        self.assertIn("if (loader_failed)", body[bound:insert])

    def test_embedded_data_buffer_ownership_is_preserved(self):
        body = self.body("static int do_data     ( char *s )", "#define NOTEXTURE")
        transfer = body.index("current_options->createBranch(current_data)")
        self.assertIn("current_data = 0;", body[transfer:])
        self.assertNotIn("delete [] current_data;", body[transfer:])

    def test_surface_child_and_embedded_data_counts_are_bounded(self):
        self.assertIn("surfaceCount > MAX_SAFE_AC3D_SURFACES", self.text)
        self.assertIn("childCount > MAX_SAFE_AC3D_CHILDREN", self.text)
        self.assertIn("dataLength > MAX_SAFE_AC3D_DATA_BYTES", self.text)
        self.assertIn("unexpected end of file in embedded data", self.text)

    def test_malformed_material_keeps_its_slot_with_safe_values(self):
        malformed = self.text.index("Can't parse this MATERIAL", self.text.index("static int do_material"))
        fallback_copy = self.text.index("new _ssgMaterial(fallback_material)", malformed)
        fallback_colour = self.text.index("sgCopyVec4(clist[num_materials][0], fallback_colour[0])", malformed)
        next_increment = self.text.index("num_materials++", malformed)
        self.assertLess(fallback_copy, fallback_colour)
        self.assertLess(fallback_colour, next_increment)


if __name__ == "__main__":
    unittest.main()
