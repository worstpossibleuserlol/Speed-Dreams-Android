# 200-material visual asset catalogue

This catalogue records the Android project's selected CC0 material set. The
count is **200 material variants**, not 200 drivable cars or 200 completed
renderer features.

## Selected material groups

| Material family | Selected variants |
|---|---:|
| Asphalt | 23 |
| Painted metal | 18 |
| Tiles and paving | 30 |
| Ground and terrain | 29 |
| Stone | 20 |
| Concrete | 20 |
| Plastic | 20 |
| Fabric | 20 |
| Wood | 20 |
| **Total** | **200** |

The canonical machine-readable selection is
[`android/texture-materials.txt`](../android/texture-materials.txt). Each row
points at a material and a 2K diffuse image inside a specific, pinned source
repository. The source pins are declared in
[`android/download-materials.py`](../android/download-materials.py).

## Available PBR channels

The pinned repository trees were audited for companion files. The downloadable
set contains the following source-backed map availability:

| Map channel | Available files |
|---|---:|
| Diffuse / base colour | 200 |
| Tangent-space normal (OpenGL convention) | 200 |
| Roughness | 199 |
| Ambient occlusion | 97 |
| Metalness | 19 |
| Packed AO / roughness / metalness (ARM) | 49 |

Some channels are absent from a source material by design. The downloader only
includes files that exist at the pinned revision; it does not synthesize
missing maps. Each downloaded image receives a SHA-256 entry in
`sd-enhanced/SHA256SUMS`, and
`sd-enhanced/MANIFEST.json` records the source revision, channel, byte size
and digest.

## Runtime integration

The Android SSG track loader is compiled with
`SD_ENHANCED_TRACK_MATERIALS=1`. It can deterministically select among the
200 diffuse maps based on the original track texture name. Vehicle artwork,
wheels, windows, signs, trees, lights, markings and other protected source
textures are excluded from automatic replacement.

The additional normal, roughness, AO, metalness and ARM images are staged with
the data set, but they are **not yet consumed by an active PBR SSG shader**.
The GLSL ES car and wet-surface shaders remain prototypes. Renderer work must
connect vertex tangents, mesh material metadata, texture units, lighting,
reflections and wet-grip physics before those extra channels can be described
as live in-game PBR.

## Vehicle and physics scope

The wider content set includes one showcase CC0 sports-car GLB and a separate
license-filtered Speed Dreams car/track data source. A source model is not a
drivable car: it still needs a Speed Dreams vehicle definition, mass and
centre-of-gravity calibration, wheel/tyre/suspension setup and collision data.
The 200-material count does not claim 200 vehicles.

The existing Speed Dreams simulation already contains the core wheel, tyre,
suspension, steering, brake, differential, powertrain, collision and
aerodynamics systems. Improving tyre temperature/wear, wet-grip coupling,
vehicle-specific collision visuals and deformable body panels remains separate
engineering work and requires runtime tests.

## Verification gates

- Material list: exactly 200 rows, with category counts checked by
  `android/download-materials.py --validate-only`.
- Source maps: companion paths are checked against the exact pinned Git trees
  by `android/download-materials.py --validate-source-maps`.
- Download: every staged JPEG is validated and SHA-256 hashed.
- Runtime: the SSG diffuse selector is compiled into the Android graphics
  module; a visual test on Android hardware is still required.
- PBR: normal/roughness/AO/metalness/ARM integration is not complete until the
  renderer uses those maps and the result is tested on the target Mali device.

## Project hardware targets

| Tier | Target SoC |
|---|---|
| Minimum | MediaTek Dimensity 6400 |
| Recommended | MediaTek Dimensity 7050 |

These are project targets, not benchmarked compatibility guarantees.
