# Buildings and world props

**Branch:** `world/buildings-props`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Dress routes with believable roadside architecture, bridges, tunnels, service buildings and street furniture.

## Work items
1. Create modular sets for roadside houses, garages, sheds, fuel/service stops, bridges, retaining walls, tunnels and urban blocks.
2. Use only assets with clearly documented redistribution terms; maintain author, license, URL and source hash for each imported model.
3. Apply the project's material library so props share a coherent PBR response.
4. Create collision proxies for large structures and keep decorative props non-colliding unless needed.
5. Use original signage and fictional event branding; do not copy real-world copyrighted advertising or game UI.

## Validation gates
- Models have correct scale, pivots and collision behavior.
- Route dressing does not block visibility or create unfair collision traps.
- Asset manifests are complete and building LODs are visually consistent.

## Dependencies
- `vehicles/model-ingestion`
- `world/open-road-tracks`
- `render/pbr-foundation`

## Source material
- https://github.com/Papyszoo/CC0-Public-Domain-Models
- https://github.com/mintdotgg/free-3d-models

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
