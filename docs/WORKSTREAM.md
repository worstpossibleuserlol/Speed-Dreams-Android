# Vegetation and roadside nature

**Branch:** `world/vegetation`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Create convincing road environments with varied trees, shrubs, grass and terrain transitions.

## Work items
1. Use CC0 vegetation models as discovery candidates, checking model geometry, texture quality, scale and source license individually.
2. Build tree/plant material presets with leaf translucency, roughness and wind animation appropriate to the renderer.
3. Use instancing/batched draw calls and distance LODs for large roadside populations without removing close-range detail.
4. Blend grass/soil/rock at terrain edges and avoid visible hard borders along roads.
5. Prefer realistic-looking models for hero roadside areas; reserve simple kits for distant scenery only.

## Validation gates
- Vegetation density and LOD transitions remain stable at speed.
- Wind animation has no visible snapping or excessive GPU cost.
- All selected models have recorded provenance and redistribution terms.

## Dependencies
- `world/open-road-tracks`
- `render/pbr-foundation`
- `weather/wind-storms`

## Source material
- https://github.com/Papyszoo/CC0-Public-Domain-Models
- https://github.com/TMHSDigital/Free-Game-Dev-Assets

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
