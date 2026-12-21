import pathlib
import struct
import subprocess
import sys
import tempfile
import unittest
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parents[2]
GENERATOR = ROOT / "tools/generate_festival_island.py"


def read_object_vertices(lines, object_name):
    marker = f'name "{object_name}"'
    for index, line in enumerate(lines):
        if line.strip() != marker:
            continue
        for cursor in range(index + 1, len(lines)):
            candidate = lines[cursor].split()
            if candidate and candidate[0] == "OBJECT":
                break
            if candidate and candidate[0] == "numvert":
                count = int(candidate[1])
                return [
                    tuple(float(value) for value in lines[row].split())
                    for row in range(cursor + 1, cursor + 1 + count)
                ]
    return []


class FestivalTerrainTests(unittest.TestCase):
    def test_generated_island_is_a_real_relief_mesh_with_matching_road_xml(self):
        with tempfile.TemporaryDirectory(prefix="festival-island-") as temporary:
            data_root = pathlib.Path(temporary)
            materials = {
                "polyhaven-ground-terrain/mud_forest/2k/mud_forest_diff_2k.jpg": "grass.jpg",
                "polyhaven-ground-terrain/rocky_terrain_02/2k/rocky_terrain_02_diff_2k.jpg": "rock.jpg",
                "polyhaven-ground-terrain/park_sand/2k/park_sand_diff_2k.jpg": "sand.jpg",
                "ambientcg-asphalt/Asphalt001/2K-JPG/Asphalt001_2K-JPG_Color.jpg": "asphalt.jpg",
            }
            for relative in materials:
                source = data_root / "textures/sd-enhanced" / relative
                source.parent.mkdir(parents=True, exist_ok=True)
                source.write_bytes(b"fixture material map")

            subprocess.run(
                [sys.executable, str(GENERATOR), "--data-root", str(data_root)],
                check=True,
                capture_output=True,
                text=True,
                timeout=90,
            )

            track_dir = data_root / "tracks/road/festival-island"
            descriptor = track_dir / "festival-island.xml"
            model = track_dir / "track.ac"
            preview = track_dir / "festival-island.png"
            self.assertTrue(descriptor.is_file())
            self.assertTrue(model.is_file())
            self.assertGreater(model.stat().st_size, 100_000)
            self.assertTrue(preview.is_file())
            self.assertEqual(preview.read_bytes()[:8], b"\x89PNG\r\n\x1a\n")

            root = ET.parse(descriptor).getroot()
            graphic = root.find("./section[@name='Graphic']")
            self.assertIsNotNone(graphic)
            model_path = graphic.find("./attstr[@name='3d description']")
            self.assertEqual(model_path.attrib["val"], "track.ac")

            track_segments = root.findall(
                "./section[@name='Main Track']/section[@name='Track Segments']/section"
            )
            self.assertEqual(len(track_segments), 8)
            self.assertEqual(
                sum(node.find("./attstr[@name='type']").attrib["val"] == "lft"
                    for node in track_segments),
                4,
            )
            elevations = []
            for node in track_segments:
                for field in ("z start", "z end"):
                    elevations.append(float(node.find(f"./attnum[@name='{field}']").attrib["val"]))
            self.assertGreater(max(elevations) - min(elevations), 35.0)

            lines = model.read_text(encoding="utf-8").splitlines()
            self.assertEqual(lines[0], "AC3Db")
            self.assertIn('name "terrain-grass"', model.read_text(encoding="utf-8"))
            self.assertIn('name "terrain-rock"', model.read_text(encoding="utf-8"))
            self.assertIn('name "main-circuit-asphalt"', model.read_text(encoding="utf-8"))
            self.assertIn('name "forest-canopy"', model.read_text(encoding="utf-8"))
            self.assertIn('name "coastal-boulders"', model.read_text(encoding="utf-8"))

            road_vertices = read_object_vertices(lines, "main-circuit-asphalt")
            self.assertTrue(road_vertices)
            self.assertAlmostEqual(
                min(vertex[2] for vertex in road_vertices), 0.18, places=2,
                msg="visible road must share the physics track's normalized Z origin",
            )
            self.assertGreater(
                max(vertex[2] for vertex in road_vertices)
                - min(vertex[2] for vertex in road_vertices),
                35.0,
                "the rendered road mesh must retain non-flat physics elevation",
            )
            terrain_vertices = read_object_vertices(lines, "terrain-grass")
            self.assertGreater(len(terrain_vertices), 20_000)

            maximum_mesh_height = -1e9
            surface_count = 0
            index = 0
            while index < len(lines):
                parts = lines[index].split()
                if parts and parts[0] == "numvert":
                    count = int(parts[1])
                    for vertex_line in lines[index + 1:index + 1 + count]:
                        values = vertex_line.split()
                        self.assertEqual(len(values), 3)
                        maximum_mesh_height = max(maximum_mesh_height, float(values[2]))
                    index += count
                elif parts and parts[0] == "numsurf":
                    surface_count += int(parts[1])
                index += 1
            self.assertGreater(maximum_mesh_height, 180.0)
            self.assertGreater(surface_count, 10_000)

            for filename in materials.values():
                self.assertTrue((track_dir / filename).is_file())

    def test_generator_rejects_an_unclosed_or_flat_route_definition(self):
        result = subprocess.run(
            [sys.executable, str(GENERATOR), "--data-root", str(ROOT), "--validate-only"],
            check=True,
            capture_output=True,
            text=True,
            timeout=15,
        )
        self.assertIn("closed 4.5 km circuit", result.stdout)
        self.assertIn("non-flat road elevation profile", result.stdout)


if __name__ == "__main__":
    unittest.main()
