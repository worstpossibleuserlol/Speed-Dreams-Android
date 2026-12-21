#!/usr/bin/env python3
"""Generate the original Festival Island terrain circuit for Speed Dreams.

The generated AC3D scene is a real heightfield mesh. The matching Version 5
track descriptor carries the road's elevation profile into Speed Dreams'
simulation, so the visible road and vehicle physics use the same route.
Only Python's standard library is required.
"""
from __future__ import annotations

import argparse
import math
import random
import struct
import zlib
from pathlib import Path

TRACK_ID = "festival-island"
TRACK_CATEGORY = "road"
ROAD_WIDTH = 18.0
TRACK_STEP = 5.0
CURVE_RADIUS = 350.0
CURVE_ARC = math.pi / 2.0
SEGMENTS = (
    ("coastal-straight", "str", 700.44255),
    ("north-east-bend", "lft", CURVE_RADIUS, CURVE_ARC),
    ("highland-straight", "str", 450.0),
    ("north-west-bend", "lft", CURVE_RADIUS, CURVE_ARC),
    ("ridge-straight", "str", 700.44255),
    ("south-west-bend", "lft", CURVE_RADIUS, CURVE_ARC),
    ("forest-straight", "str", 450.0),
    ("south-east-bend", "lft", CURVE_RADIUS, CURVE_ARC),
)
TOTAL_LENGTH = sum(s[2] if s[1] == "str" else s[2] * s[3] for s in SEGMENTS)
WORLD = (-1000.0, 1700.0, -900.0, 2000.0)
GRID_X = 161
GRID_Y = 173
SIDE_WIDTH = 12.0
BORDER_WIDTH = 3.0
ISLAND_CENTER = (350.0, 575.0)
ISLAND_RADII = (1450.0, 1510.0)

MATERIALS = [
    ("island-grass", (0.34, 0.43, 0.24), "grass.jpg", 18.0),
    ("exposed-rock", (0.42, 0.39, 0.32), "rock.jpg", 14.0),
    ("coastal-sand", (0.68, 0.61, 0.43), "sand.jpg", 10.0),
    ("coastal-asphalt", (0.16, 0.18, 0.19), "asphalt.jpg", 4.0),
    ("road-edge", (0.88, 0.88, 0.82), None, 2.0),
    ("tree-bark", (0.24, 0.15, 0.09), None, 2.0),
    ("pine-needles", (0.10, 0.22, 0.13), None, 2.0),
    ("ocean", (0.035, 0.18, 0.24), None, 80.0),
    ("boulder", (0.35, 0.35, 0.33), None, 4.0),
]


def road_height(distance: float) -> float:
    phase = (2.0 * math.pi * distance) / TOTAL_LENGTH
    return 82.0 + 20.0 * math.sin(2.0 * phase + 0.15) + 10.0 * math.sin(5.0 * phase + 0.4)


def road_grade(distance: float) -> float:
    phase = (2.0 * math.pi * distance) / TOTAL_LENGTH
    return (
        20.0 * 2.0 * math.pi * 2.0 / TOTAL_LENGTH * math.cos(2.0 * phase + 0.15)
        + 10.0 * 2.0 * math.pi * 5.0 / TOTAL_LENGTH * math.cos(5.0 * phase + 0.4)
    )


def segment_road_height(segment_start: float, segment_length: float,
                        local_distance: float) -> float:
    """Evaluate the cubic Hermite profile used by Speed Dreams Track v5."""
    t = max(0.0, min(1.0, local_distance / segment_length))
    t2 = t * t
    t3 = t2 * t
    z0 = road_height(segment_start)
    z1 = road_height(segment_start + segment_length)
    m0 = road_grade(segment_start) * segment_length
    m1 = road_grade(segment_start + segment_length) * segment_length
    return (
        (2.0 * t3 - 3.0 * t2 + 1.0) * z0
        + (t3 - 2.0 * t2 + t) * m0
        + (-2.0 * t3 + 3.0 * t2) * z1
        + (t3 - t2) * m1
    )


def island_boundary(x: float, y: float) -> float:
    cx, cy = ISLAND_CENTER
    rx, ry = ISLAND_RADII
    nx, ny = (x - cx) / rx, (y - cy) / ry
    radius = math.sqrt(nx * nx + ny * ny)
    angle = math.atan2(ny, nx)
    coast = (
        1.0
        + 0.045 * math.sin(3.0 * angle + 0.65)
        + 0.025 * math.sin(7.0 * angle - 0.8)
        + 0.016 * math.cos(11.0 * angle + 0.2)
    )
    return coast - radius


def raw_terrain_height(x: float, y: float) -> float:
    boundary = island_boundary(x, y)
    if boundary <= 0.0:
        return -18.0

    radial = max(0.0, min(1.0, boundary))
    base = 10.0 + 132.0 * (radial ** 1.18)
    peaks = (
        138.0 * math.exp(-(((x - 430.0) / 270.0) ** 2 + ((y - 730.0) / 310.0) ** 2)),
        112.0 * math.exp(-(((x - 940.0) / 300.0) ** 2 + ((y - 1160.0) / 340.0) ** 2)),
        72.0 * math.exp(-(((x + 340.0) / 245.0) ** 2 + ((y - 440.0) / 260.0) ** 2)),
        54.0 * math.exp(-(((x - 40.0) / 410.0) ** 2 + ((y - 1330.0) / 240.0) ** 2)),
    )
    rolling = (
        10.0 * math.sin(x / 175.0 + math.sin(y / 290.0))
        + 8.0 * math.sin(y / 148.0 + x / 360.0)
        + 5.0 * math.cos((x - y) / 115.0)
    ) * min(1.0, radial * 2.8)
    shore_shelf = 5.0 * min(1.0, boundary / 0.13)
    return max(1.5, base + sum(peaks) + rolling + shore_shelf)


def build_route_samples(step: float = TRACK_STEP) -> list[tuple[float, float, float, float, float]]:
    """Return road samples at the subdivision length used by the physics track."""
    x, y, heading, distance = 0.0, 0.0, 0.0, 0.0
    samples: list[tuple[float, float, float, float, float]] = []
    for segment in SEGMENTS:
        if segment[1] == "str":
            length = float(segment[2])
            count = max(2, int(length / step) + 1)
            for i in range(count + 1):
                along = length * i / count
                if samples and i == 0:
                    continue
                px = x + along * math.cos(heading)
                py = y + along * math.sin(heading)
                ds = distance + along
                z = segment_road_height(distance, length, along)
                samples.append((ds, px, py, heading, z))
            x += length * math.cos(heading)
            y += length * math.sin(heading)
            distance += length
        else:
            radius, arc = float(segment[2]), float(segment[3])
            length = radius * arc
            count = max(2, int(length / step) + 1)
            cx = x - radius * math.sin(heading)
            cy = y + radius * math.cos(heading)
            start_angle = heading - math.pi / 2.0
            for i in range(count + 1):
                along_angle = arc * i / count
                if samples and i == 0:
                    continue
                px = cx + radius * math.cos(start_angle + along_angle)
                py = cy + radius * math.sin(start_angle + along_angle)
                along = radius * along_angle
                ds = distance + along
                z = segment_road_height(distance, length, along)
                samples.append((ds, px, py, heading + along_angle, z))
            end_angle = start_angle + arc
            x = cx + radius * math.cos(end_angle)
            y = cy + radius * math.sin(end_angle)
            heading += arc
            distance += length
    samples.append((TOTAL_LENGTH, 0.0, 0.0, 2.0 * math.pi, road_height(TOTAL_LENGTH)))
    return samples


def point_segment_distance(px: float, py: float, a, b) -> float:
    ax, ay = a[1], a[2]
    bx, by = b[1], b[2]
    dx, dy = bx - ax, by - ay
    denom = dx * dx + dy * dy
    if denom <= 1e-9:
        return math.hypot(px - ax, py - ay)
    t = max(0.0, min(1.0, ((px - ax) * dx + (py - ay) * dy) / denom))
    return math.hypot(px - (ax + t * dx), py - (ay + t * dy))


def terrain_height(x: float, y: float, route_samples) -> float:
    height = raw_terrain_height(x, y)
    if height < 0.0:
        return height
    nearest = float("inf")
    nearest_z = 0.0
    for i in range(len(route_samples) - 1):
        a, b = route_samples[i], route_samples[i + 1]
        d = point_segment_distance(x, y, a, b)
        if d < nearest:
            nearest = d
            t = 0.0
            dx, dy = b[1] - a[1], b[2] - a[2]
            denom = dx * dx + dy * dy
            if denom > 1e-9:
                t = max(0.0, min(1.0, ((x - a[1]) * dx + (y - a[2]) * dy) / denom))
            nearest_z = a[4] + t * (b[4] - a[4])
    if nearest < 35.0:
        # Keep the ground just below the road rather than carving a deep trench.
        cut = nearest_z - 0.35 - (nearest / 35.0) * 0.65
        height = min(height, cut)
    return max(0.5, height)


def inside_island(x: float, y: float) -> bool:
    return island_boundary(x, y) > 0.0


def mat_line(name: str, rgb) -> str:
    r, g, b = rgb
    return (
        f'MATERIAL "{name}" rgb {r:.4f} {g:.4f} {b:.4f} '
        f'amb {r * 0.42:.4f} {g * 0.42:.4f} {b * 0.42:.4f} '
        "emis 0 0 0 spec 0.06 0.06 0.06 shi 16 trans 0"
    )


def write_object(name: str, material_index: int, texture: str | None,
                 vertices: list[tuple[float, float, float]],
                 faces: list[tuple[tuple[int, int, int], tuple[tuple[float, float], ...]]]) -> str:
    lines = ["OBJECT poly", f'name "{name}"']
    if texture:
        lines.extend((f'texture "{texture}"',))
    lines.append(f"numvert {len(vertices)}")
    lines.extend(f"{x:.3f} {y:.3f} {z:.3f}" for x, y, z in vertices)
    lines.append(f"numsurf {len(faces)}")
    for indices, uvs in faces:
        lines.extend(("SURF 0x30", f"mat {material_index}", "refs 3"))
        for index, uv in zip(indices, uvs):
            lines.append(f"{index} {uv[0]:.5f} {uv[1]:.5f}")
    lines.append("kids 0")
    return "\n".join(lines)


def grid_mesh(route_samples):
    xmin, xmax, ymin, ymax = WORLD
    dx = (xmax - xmin) / (GRID_X - 1)
    dy = (ymax - ymin) / (GRID_Y - 1)
    grid = []
    for iy in range(GRID_Y):
        row = []
        y = ymin + iy * dy
        for ix in range(GRID_X):
            x = xmin + ix * dx
            row.append((x, y, terrain_height(x, y, route_samples)))
        grid.append(row)
    buckets = {
        "grass": ([], [], 0),
        "rock": ([], [], 1),
        "sand": ([], [], 2),
    }
    for iy in range(GRID_Y - 1):
        for ix in range(GRID_X - 1):
            pts = (grid[iy][ix], grid[iy][ix + 1],
                   grid[iy + 1][ix + 1], grid[iy + 1][ix])
            if not all(inside_island(p[0], p[1]) and p[2] > 0.0 for p in pts):
                continue
            avg_z = sum(p[2] for p in pts) / 4.0
            if avg_z < 22.0:
                bucket = buckets["sand"]
            elif avg_z > 145.0:
                bucket = buckets["rock"]
            else:
                bucket = buckets["grass"]
            verts, faces, _ = bucket
            base = len(verts)
            verts.extend(pts)
            uvs = tuple((p[0] / MATERIALS[bucket[2]][3], p[1] / MATERIALS[bucket[2]][3]) for p in pts)
            faces.append(((base, base + 1, base + 2), (uvs[0], uvs[1], uvs[2])))
            faces.append(((base, base + 2, base + 3), (uvs[0], uvs[2], uvs[3])))
    return buckets


def build_road_mesh(route_samples):
    left_vertices: list[tuple[float, float, float]] = []
    right_vertices: list[tuple[float, float, float]] = []
    for _, x, y, heading, z in route_samples:
        nx, ny = -math.sin(heading), math.cos(heading)
        bank = 0.0
        left_vertices.append((x + nx * ROAD_WIDTH / 2.0, y + ny * ROAD_WIDTH / 2.0, z - bank * ROAD_WIDTH / 2.0 + 0.18))
        right_vertices.append((x - nx * ROAD_WIDTH / 2.0, y - ny * ROAD_WIDTH / 2.0, z + bank * ROAD_WIDTH / 2.0 + 0.18))
    vertices = []
    faces = []
    edge_vertices = []
    edge_faces = []
    for i in range(len(route_samples) - 1):
        base = len(vertices)
        a, b = route_samples[i], route_samples[i + 1]
        vertices.extend((right_vertices[i], left_vertices[i], left_vertices[i + 1], right_vertices[i + 1]))
        s0, s1 = a[0], b[0]
        u0, u1 = s0 / 14.0, s1 / 14.0
        uv = ((u0, 0.0), (u0, ROAD_WIDTH / 8.0), (u1, ROAD_WIDTH / 8.0), (u1, 0.0))
        # Reverse the strip's index order so the visible face normals point upward.
        faces.append(((base, base + 2, base + 1), (uv[0], uv[2], uv[1])))
        faces.append(((base, base + 3, base + 2), (uv[0], uv[3], uv[2])))
        for side, points in ((-1.0, (right_vertices[i], right_vertices[i + 1])),
                             (1.0, (left_vertices[i], left_vertices[i + 1]))):
            nx, ny = -math.sin(a[3]), math.cos(a[3])
            ex0 = (points[0][0] + side * nx * 0.42, points[0][1] + side * ny * 0.42, points[0][2] + 0.22)
            ex1 = (points[1][0] + side * nx * 0.42, points[1][1] + side * ny * 0.42, points[1][2] + 0.22)
            edge_base = len(edge_vertices)
            edge_vertices.extend((points[0], ex0, ex1, points[1]))
            ev = ((s0 / 10.0, 0), (s0 / 10.0, 1), (s1 / 10.0, 1), (s1 / 10.0, 0))
            if side > 0:
                edge_faces.append(((edge_base, edge_base + 2, edge_base + 1), (ev[0], ev[2], ev[1])))
                edge_faces.append(((edge_base, edge_base + 3, edge_base + 2), (ev[0], ev[3], ev[2])))
            else:
                edge_faces.append(((edge_base, edge_base + 1, edge_base + 2), (ev[0], ev[1], ev[2])))
                edge_faces.append(((edge_base, edge_base + 2, edge_base + 3), (ev[0], ev[2], ev[3])))
    return vertices, faces, edge_vertices, edge_faces


def build_forest(route_samples, seed=6400):
    rng = random.Random(seed)
    bark_vertices, bark_faces = [], []
    foliage_vertices, foliage_faces = [], []
    rocks_vertices, rocks_faces = [], []
    xmin, xmax, ymin, ymax = WORLD
    trees = 0
    attempts = 0
    while trees < 145 and attempts < 6000:
        attempts += 1
        x = rng.uniform(xmin + 35, xmax - 35)
        y = rng.uniform(ymin + 35, ymax - 35)
        if not inside_island(x, y):
            continue
        ground = raw_terrain_height(x, y)
        if ground < 27.0 or ground > 180.0:
            continue
        if min(point_segment_distance(x, y, a, b)
               for a, b in zip(route_samples[:-1], route_samples[1:])) < 42.0:
            continue
        if rng.random() < 0.35:
            continue
        height = rng.uniform(12.0, 21.0)
        radius = rng.uniform(3.8, 6.4)
        sides = 6
        base = len(bark_vertices)
        for z, r in ((ground, 0.72), (ground + 4.7, 0.42)):
            for k in range(sides):
                a = (2.0 * math.pi * k) / sides
                bark_vertices.append((x + math.cos(a) * r, y + math.sin(a) * r, z))
        for k in range(sides):
            n = (k + 1) % sides
            bark_faces.append(((base + k, base + n, base + sides + n),
                               ((k / sides, 0), ((k + 1) / sides, 0),
                                ((k + 1) / sides, 1))))
            bark_faces.append(((base + k, base + sides + n, base + sides + k),
                               ((k / sides, 0), ((k + 1) / sides, 1),
                                (k / sides, 1))))
        for tier, (offset, tier_height, tier_radius) in enumerate((
            (3.5, height * 0.48, radius),
            (height * 0.35, height * 0.42, radius * 0.76),
            (height * 0.62, height * 0.34, radius * 0.53),
        )):
            start = len(foliage_vertices)
            base_z = ground + offset
            for k in range(sides):
                a = 2.0 * math.pi * k / sides
                foliage_vertices.append((x + math.cos(a) * tier_radius,
                                         y + math.sin(a) * tier_radius, base_z))
            foliage_vertices.append((x, y, base_z + tier_height))
            apex = start + sides
            for k in range(sides):
                foliage_faces.append(((start + k, start + (k + 1) % sides, apex),
                                      ((k / sides, 0), ((k + 1) / sides, 0), (0.5, 1))))
        trees += 1

    rocks = 0
    attempts = 0
    while rocks < 72 and attempts < 3000:
        attempts += 1
        x = rng.uniform(xmin + 20, xmax - 20)
        y = rng.uniform(ymin + 20, ymax - 20)
        if not inside_island(x, y):
            continue
        ground = raw_terrain_height(x, y)
        if ground < 38.0:
            continue
        if min(point_segment_distance(x, y, a, b)
               for a, b in zip(route_samples[:-1], route_samples[1:])) < 33.0:
            continue
        radius = rng.uniform(3.0, 9.0)
        zheight = rng.uniform(2.0, 6.5)
        start = len(rocks_vertices)
        for k in range(6):
            angle = 2.0 * math.pi * k / 6.0
            scale = rng.uniform(0.72, 1.16)
            rocks_vertices.append((x + math.cos(angle) * radius * scale,
                                   y + math.sin(angle) * radius * scale,
                                   ground + rng.uniform(0.0, 0.8)))
        rocks_vertices.append((x + rng.uniform(-1, 1), y + rng.uniform(-1, 1), ground + zheight))
        top = start + 6
        for k in range(6):
            rocks_faces.append(((start + k, start + (k + 1) % 6, top),
                                ((k / 6, 0), ((k + 1) / 6, 0), (0.5, 1))))
        rocks += 1
    return (bark_vertices, bark_faces, foliage_vertices, foliage_faces,
            rocks_vertices, rocks_faces)


def track_scene_origin(route_samples):
    """Match the AC3D scene to the normalized coordinates used by trackv1."""
    extent = ROAD_WIDTH / 2.0 + SIDE_WIDTH + BORDER_WIDTH
    bounds = []
    minimum_z = min(sample[4] for sample in route_samples)
    for _, x, y, heading, _ in route_samples:
        nx, ny = -math.sin(heading), math.cos(heading)
        bounds.append((x - nx * extent, y - ny * extent))
        bounds.append((x + nx * extent, y + ny * extent))
    return (
        min(point[0] for point in bounds),
        min(point[1] for point in bounds),
        minimum_z,
    )


def shift_vertices(vertices, origin):
    ox, oy, oz = origin
    return [(x - ox, y - oy, z - oz) for x, y, z in vertices]


def write_ac3d(path: Path, route_samples):
    buckets = grid_mesh(route_samples)
    road, road_faces, edges, edge_faces = build_road_mesh(route_samples)
    (bark, bark_faces, foliage, foliage_faces, rocks, rocks_faces) = build_forest(route_samples)
    origin = track_scene_origin(route_samples)
    children = []
    for key, material_index in (("grass", 0), ("rock", 1), ("sand", 2)):
        verts, faces, _ = buckets[key]
        if faces:
            texture = MATERIALS[material_index][2]
            children.append(write_object(
                "terrain-" + key, material_index, texture, shift_vertices(verts, origin), faces
            ))
    ocean = [
        (-3600, -3400, -22), (4300, -3400, -22),
        (4300, 4500, -22), (-3600, 4500, -22),
    ]
    children.append(write_object(
        "island-ocean", 7, None, shift_vertices(ocean, origin),
        [((0, 1, 2), ((0, 0), (1, 0), (1, 1))),
         ((0, 2, 3), ((0, 0), (1, 1), (0, 1)))]
    ))
    children.append(write_object(
        "main-circuit-asphalt", 3, "asphalt.jpg", shift_vertices(road, origin), road_faces
    ))
    children.append(write_object(
        "painted-road-edge", 4, None, shift_vertices(edges, origin), edge_faces
    ))
    if bark_faces:
        children.append(write_object(
            "forest-trunks", 5, None, shift_vertices(bark, origin), bark_faces
        ))
    if foliage_faces:
        children.append(write_object(
            "forest-canopy", 6, None, shift_vertices(foliage, origin), foliage_faces
        ))
    if rocks_faces:
        children.append(write_object(
            "coastal-boulders", 8, None, shift_vertices(rocks, origin), rocks_faces
        ))

    lines = ["AC3Db"]
    for name, rgb, texture, _ in MATERIALS:
        lines.append(mat_line(name, rgb))
    lines.extend(("OBJECT world", 'name "festival-island-world"', f"kids {len(children)}"))
    lines.extend(children)
    path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def build_track_xml(path: Path):
    parts = [
        '<?xml version="1.0" encoding="UTF-8"?>',
        '<!DOCTYPE params SYSTEM "../../../libs/tgf/params.dtd">',
        '<params name="Festival Island" type="param" mode="mw">',
        '  <section name="Header">',
        '    <attstr name="name" val="Festival Island"/>',
        '    <attstr name="description" val="An original coastal mountain circuit with forest roads and a 3D relief landscape."/>',
        '    <attstr name="author" val="Speed Dreams Android"/>',
        '    <attstr name="category" val="road"/>',
        '    <attstr name="subcategory" val="circuit"/>',
        '    <attnum name="version" val="5"/>',
        '  </section>',
        '  <section name="Local Info">',
        '    <attstr name="station" val="WSSS"/>',
        '    <attnum name="time of day" unit="s" val="59400"/>',
        '    <attnum name="sun ascension" unit="deg" val="22"/>',
        '    <attnum name="altitude" unit="m" val="80"/>',
        '    <attnum name="latitude" val="-6.2"/>',
        '    <attnum name="longitude" val="106.8"/>',
        '    <attnum name="climat" val="9"/>',
        '    <attnum name="precipitation" unit="mm" val="850"/>',
        '  </section>',
        '  <section name="Graphic">',
        '    <attstr name="3d description" val="track.ac"/>',
        '    <attstr name="background image" val="background.png"/>',
        '    <attnum name="background type" val="0"/>',
        '    <attnum name="background color R" val="0.25"/>',
        '    <attnum name="background color G" val="0.42"/>',
        '    <attnum name="background color B" val="0.58"/>',
        '  </section>',
        '  <section name="Main Track">',
        f'    <attnum name="width" unit="m" val="{ROAD_WIDTH:.2f}"/>',
        '    <attnum name="start X" unit="m" val="0"/>',
        '    <attnum name="start Y" unit="m" val="0"/>',
        '    <attnum name="original bearing" unit="deg" val="0"/>',
        f'    <attnum name="profil steps length" unit="m" val="{TRACK_STEP:.2f}"/>',
        '    <attstr name="surface" val="asphalt"/>',
        '    <section name="Left Side">',
        '      <attnum name="width" unit="m" val="12"/>',
        '      <attstr name="surface" val="grass"/>',
        '      <attstr name="banking type" val="level"/>',
        '    </section>',
        '    <section name="Right Side">',
        '      <attnum name="width" unit="m" val="12"/>',
        '      <attstr name="surface" val="grass"/>',
        '      <attstr name="banking type" val="level"/>',
        '    </section>',
        '    <section name="Left Border">',
        '      <attnum name="width" unit="m" val="3"/>',
        '      <attstr name="surface" val="concrete"/>',
        '      <attstr name="style" val="curb"/>',
        '    </section>',
        '    <section name="Right Border">',
        '      <attnum name="width" unit="m" val="3"/>',
        '      <attstr name="surface" val="concrete"/>',
        '      <attstr name="style" val="curb"/>',
        '    </section>',
        '    <section name="Right Barrier">',
        '      <attstr name="style" val="fence"/>',
        '      <attnum name="height" unit="m" val="0.85"/>',
        '    </section>',
        '    <section name="Left Barrier">',
        '      <attstr name="style" val="fence"/>',
        '      <attnum name="height" unit="m" val="0.85"/>',
        '    </section>',
        '    <section name="Track Segments">',
    ]
    distance = 0.0
    for segment in SEGMENTS:
        name, kind = segment[0], segment[1]
        length = segment[2] if kind == "str" else segment[2] * segment[3]
        z0, z1 = road_height(distance), road_height(distance + length)
        slope0, slope1 = road_grade(distance), road_grade(distance + length)
        parts.extend((
            f'      <section name="{name}">',
            f'        <attstr name="type" val="{kind}"/>',
            f'        <attstr name="profil" val="spline"/>',
            f'        <attnum name="profil steps length" unit="m" val="{TRACK_STEP:.2f}"/>',
            f'        <attnum name="z start" unit="m" val="{z0:.5f}"/>',
            f'        <attnum name="z end" unit="m" val="{z1:.5f}"/>',
            f'        <attnum name="profil start tangent" val="{slope0:.7f}"/>',
            f'        <attnum name="profil end tangent" val="{slope1:.7f}"/>',
        ))
        if kind == "str":
            parts.append(f'        <attnum name="lg" unit="m" val="{length:.4f}"/>')
        else:
            parts.extend((
                f'        <attnum name="radius" unit="m" val="{segment[2]:.4f}"/>',
                f'        <attnum name="arc" unit="rad" val="{segment[3]:.8f}"/>',
            ))
        parts.append('      </section>')
        distance += length
    parts.extend((
        '    </section>',
        '  </section>',
        '  <section name="Surfaces">',
        '    <section name="asphalt">',
        '      <attnum name="friction" val="0.92"/>',
        '      <attnum name="rolling resistance" val="0.001"/>',
        '      <attnum name="roughness" val="0.002"/>',
        '      <attnum name="roughness wavelength" val="0.35"/>',
        '    </section>',
        '    <section name="grass">',
        '      <attnum name="friction" val="0.72"/>',
        '      <attnum name="rolling resistance" val="0.012"/>',
        '      <attnum name="roughness" val="0.02"/>',
        '      <attnum name="roughness wavelength" val="0.5"/>',
        '    </section>',
        '    <section name="concrete">',
        '      <attnum name="friction" val="0.84"/>',
        '      <attnum name="rolling resistance" val="0.003"/>',
        '    </section>',
        '  </section>',
        '  <section name="Cameras">',
        '    <section name="coast-camera">',
        '      <attstr name="segment" val="coastal-straight"/>',
        '      <attnum name="to right" unit="m" val="38"/>',
        '      <attnum name="to start" unit="m" val="160"/>',
        '      <attnum name="height" unit="m" val="10"/>',
        '      <attstr name="fov start" val="coastal-straight"/>',
        '      <attstr name="fov end" val="north-east-bend"/>',
        '    </section>',
        '    <section name="ridge-camera">',
        '      <attstr name="segment" val="ridge-straight"/>',
        '      <attnum name="to right" unit="m" val="36"/>',
        '      <attnum name="to start" unit="m" val="180"/>',
        '      <attnum name="height" unit="m" val="12"/>',
        '      <attstr name="fov start" val="ridge-straight"/>',
        '      <attstr name="fov end" val="south-west-bend"/>',
        '    </section>',
        '  </section>',
        '</params>',
    ))
    path.write_text("\n".join(parts) + "\n", encoding="utf-8")


def png_chunk(kind: bytes, payload: bytes) -> bytes:
    return struct.pack(">I", len(payload)) + kind + payload + struct.pack(">I", zlib.crc32(kind + payload) & 0xffffffff)


def write_preview(path: Path, route_samples):
    width, height = 480, 360
    xmin, xmax, ymin, ymax = WORLD
    pixels = bytearray()
    for py in range(height):
        pixels.append(0)
        y = ymax - (py / (height - 1)) * (ymax - ymin)
        for px in range(width):
            x = xmin + (px / (width - 1)) * (xmax - xmin)
            z = raw_terrain_height(x, y)
            if z < 0:
                r, g, b = 10, 52, 70
            elif z < 22:
                r, g, b = 173, 157, 112
            elif z > 145:
                r, g, b = 107, 100, 84
            else:
                r, g, b = 73, 112, 75
            if z > 0:
                shade = int(9.0 * math.sin(x / 120.0) * math.cos(y / 140.0))
                r, g, b = (max(0, min(255, c + shade)) for c in (r, g, b))
            pixels.extend((r, g, b))

    def paint_disc(cx, cy, radius, rgb):
        for oy in range(-radius, radius + 1):
            for ox in range(-radius, radius + 1):
                if ox * ox + oy * oy > radius * radius:
                    continue
                px, py = cx + ox, cy + oy
                if 0 <= px < width and 0 <= py < height:
                    offset = py * (width * 3 + 1) + 1 + px * 3
                    pixels[offset:offset + 3] = bytes(rgb)

    def paint_line(a, b, rgb, radius):
        x0 = int(round((a[1] - xmin) / (xmax - xmin) * (width - 1)))
        y0 = int(round((ymax - a[2]) / (ymax - ymin) * (height - 1)))
        x1 = int(round((b[1] - xmin) / (xmax - xmin) * (width - 1)))
        y1 = int(round((ymax - b[2]) / (ymax - ymin) * (height - 1)))
        dx, dy = abs(x1 - x0), abs(y1 - y0)
        sx = 1 if x0 < x1 else -1
        sy = 1 if y0 < y1 else -1
        error = dx - dy
        while True:
            paint_disc(x0, y0, radius, rgb)
            if x0 == x1 and y0 == y1:
                break
            twice = 2 * error
            if twice > -dy:
                error -= dy
                x0 += sx
            if twice < dx:
                error += dx
                y0 += sy

    # Draw the road as an overlay; the 3D model uses the same sampled route.
    for a, b in zip(route_samples[:-1], route_samples[1:]):
        paint_line(a, b, (218, 215, 197), 3)
        paint_line(a, b, (39, 43, 46), 2)

    header = struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0)
    data = b"\x89PNG\r\n\x1a\n" + png_chunk(b"IHDR", header)
    data += png_chunk(b"IDAT", zlib.compress(bytes(pixels), level=8))
    data += png_chunk(b"IEND", b"")
    path.write_bytes(data)


def copy_materials(data_root: Path, track_dir: Path):
    sources = {
        "grass.jpg": ("polyhaven-ground-terrain", "mud_forest", "2k/mud_forest_diff_2k.jpg"),
        "rock.jpg": ("polyhaven-ground-terrain", "rocky_terrain_02", "2k/rocky_terrain_02_diff_2k.jpg"),
        "sand.jpg": ("polyhaven-ground-terrain", "park_sand", "2k/park_sand_diff_2k.jpg"),
        "asphalt.jpg": ("ambientcg-asphalt", "Asphalt001", "2K-JPG/Asphalt001_2K-JPG_Color.jpg"),
    }
    texture_root = data_root / "textures" / "sd-enhanced"
    missing = []
    for output, (vendor, material, relative) in sources.items():
        source = texture_root / vendor / material / relative
        if not source.is_file():
            missing.append(str(source))
            continue
        (track_dir / output).write_bytes(source.read_bytes())
    if missing:
        raise FileNotFoundError(
            "Festival Island material maps are missing. Run the pinned CC0 material "
            "download before generating the track:\n" + "\n".join(missing)
        )


def generate(data_root: Path):
    track_dir = data_root / "tracks" / TRACK_CATEGORY / TRACK_ID
    track_dir.mkdir(parents=True, exist_ok=True)
    route_samples = build_route_samples()
    # The four quarter-turns and four straights must close at the start line.
    end = route_samples[-1]
    if math.hypot(end[1], end[2]) > 0.02 or abs(end[3] - 2.0 * math.pi) > 1e-6:
        raise RuntimeError(f"Generated route does not close: end={end}")
    copy_materials(data_root, track_dir)
    build_track_xml(track_dir / f"{TRACK_ID}.xml")
    write_ac3d(track_dir / "track.ac", route_samples)
    write_preview(track_dir / f"{TRACK_ID}.png", route_samples)
    print(
        f"Generated {TRACK_CATEGORY}/{TRACK_ID}: {TOTAL_LENGTH:.0f} m closed circuit, "
        f"{GRID_X}x{GRID_Y} heightfield, {len(route_samples)} road samples, "
        f"3D terrain, forest, rocks and 4 pinned CC0 textures."
    )


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--data-root", required=True, type=Path,
                        help="Speed Dreams data root (contains cars/, tracks/, textures/)")
    parser.add_argument("--validate-only", action="store_true")
    args = parser.parse_args()
    if args.validate_only:
        if len(SEGMENTS) != 8 or abs(TOTAL_LENGTH - 4500.0) > 0.01:
            raise SystemExit("Unexpected Festival Island route definition.")
        samples = build_route_samples()
        if math.hypot(samples[-1][1], samples[-1][2]) > 0.02:
            raise SystemExit("Festival Island route closure validation failed.")
        if not (min(road_height(s[0]) for s in samples) < 65.0
                and max(road_height(s[0]) for s in samples) > 100.0):
            raise SystemExit("The road elevation profile is unexpectedly flat.")
        print("Validated the closed 4.5 km circuit and non-flat road elevation profile.")
        return
    if not args.data_root.is_dir():
        raise SystemExit(f"Data root does not exist: {args.data_root}")
    generate(args.data_root)


if __name__ == "__main__":
    main()
