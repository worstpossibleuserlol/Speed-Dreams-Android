# 3D vehicle and environment model ingestion

**Branch:** `vehicles/model-ingestion`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Make external assets reproducible, correctly scaled and safe to load in the Speed Dreams scene format.

## Work items
1. Inspect supported model/scene formats and the engine's coordinate, unit, material and animation conventions before selecting a converter.
2. Create a model-ingestion checklist for GLB/glTF, OBJ/MTL, FBX and Blender source; convert to the exact engine format only after a test import.
3. Normalize scale, forward/up axes, wheel pivots, origin, normals, tangent basis and material slots.
4. Generate collision proxies and distance-based LODs; do not use the high-detail render mesh for all physics queries.
5. Store original source link, exact license, author, checksum, conversion tool/version and modifications in an asset manifest.

## Validation gates
- Import one licensed car model and one environment prop into a standalone scene.
- Compare model dimensions and wheel contact positions against known measurements.
- Run asset linting for missing textures, invalid geometry, unsupported materials and oversized textures.

## Dependencies
- `android/cmake-build`
- `render/pbr-foundation`

## Source material
- https://github.com/Papyszoo/CC0-Public-Domain-Models
- https://github.com/mintdotgg/free-3d-models

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
