# Concrete, tile and paved surfaces

**Branch:** `materials/concrete-tiles`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Use the 29 selected tile materials for pit lanes, walkways, plazas and building surfaces.

## Work items
1. Review TEX-072 through TEX-100; select concrete/paving variants that fit an outdoor motorsport environment.
2. Create separate materials for pit garage floors, pedestrian paths, retaining surfaces and service areas.
3. Keep roughness variation and normal detail at realistic scale; avoid oversized tile patterns.
4. Use decals for oil marks, tyre scuffs, painted bay lines and repaired concrete.
5. Do not use indoor-looking tile assets on large roads unless the preview and scale genuinely fit.

## Validation gates
- Inspect material scale and repetition at both close and distance camera ranges.
- Confirm decals layer correctly without z-fighting.
- Check wet appearance and roughness response.

## Dependencies
- `resources/catalog-100`
- `render/pbr-foundation`

## Source material
- https://github.com/zuujis-cc0/ambientcg-materials-tiles

## Definition of done
The branch must contain actual engine-compatible code or imported assets with license/provenance manifests, pass the validation gates, and include a measured device result. This plan alone is not a completed feature.
