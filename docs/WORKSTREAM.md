# Terrain, dirt and gravel materials

**Branch:** `materials/terrain-gravel`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Build varied roadside and off-road surfaces using the 30-item ground/terrain subset.

## Work items
1. Review TEX-024 through TEX-053 for mud, dirt, sand, pebbles, gravel and rocky ground candidates.
2. Create transition blends between asphalt, kerb, gravel trap, dirt shoulder and grass verge.
3. Use normal and roughness variation to break up flat terrain; reserve displacement for close views after profiling.
4. Pair visual material classes with physics surface classes so off-road handling responds consistently.
5. Prevent tiling repetition with masks, decal variation and multiple material layers.

## Validation gates
- Drive from asphalt to gravel, dirt, mud and grass without abrupt visual seams.
- Compare dry, damp and wet states.
- Check vehicle dust/gravel effects correspond to the contact surface.

## Dependencies
- `resources/catalog-100`
- `render/pbr-foundation`
- `physics/surface-grip`

## Source material
- https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4

## Definition of done
The branch must contain actual engine-compatible code or imported assets with license/provenance manifests, pass the validation gates, and include a measured device result. This plan alone is not a completed feature.
