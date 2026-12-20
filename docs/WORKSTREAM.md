# Stone, cliffs and retaining walls

**Branch:** `materials/stone-cliffs`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Expand beyond the 100-item starter catalog with CC0 stone and rock materials for road cuts, cliffs and architecture.

## Work items
1. Evaluate the 37 source directories in the Poly Haven stone repository; choose cliff, rock wall, cobblestone, slate and retaining-wall materials by preview.
2. Use large-scale rock meshes plus PBR materials; avoid stretching a tile texture across whole mountains.
3. Create terrain-to-rock blending and vertex/height masks for road cuts.
4. Add roughness and colour variation to avoid a repeated procedural look.
5. Check asset scale and source metadata before importing the selected maps.

## Validation gates
- Inspect near, mid and far views for visible tiling and stretched UVs.
- Drive past rock walls at speed and check texture shimmer.
- Confirm CC0 source provenance stays with each imported file.

## Dependencies
- `render/pbr-foundation`
- `world/open-road-tracks`

## Source material
- https://github.com/zuujis-cc0/polyhaven-textures-stone-4

## Definition of done
The branch must contain actual engine-compatible code or imported assets with license/provenance manifests, pass the validation gates, and include a measured device result. This plan alone is not a completed feature.
