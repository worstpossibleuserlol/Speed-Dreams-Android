# Open-road routes and circuit environments

**Branch:** `world/open-road-tracks`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Move beyond isolated racing circuits toward varied, high-detail road routes while preserving track readability and safe driving flow.

## Work items
1. Design original route layouts with elevation changes, long straights, linked corners, tunnels, bridges, villages, forest sections and scenic overlooks.
2. Keep route geometry separate from road surface materials and environment dressing so the road can be iterated independently.
3. Author clear route boundaries, checkpoints, safe runoff, collision barriers and recovery behavior.
4. Blend asphalt, gravel, dirt, grass and stone using shared material and physics surface IDs.
5. Use streaming/sector loading only after the engine's existing world and track loader is understood.

## Validation gates
- No holes, broken normals, stuck collision geometry or invisible barriers along the complete route.
- Checkpoint order and lap/sector timing are deterministic.
- Route performance is profiled from cockpit and chase cameras at speed.

## Dependencies
- `materials/asphalt-roads`
- `materials/terrain-gravel`
- `materials/stone-cliffs`
- `world/trackside-detail`

## Source material
- https://github.com/zuujis-cc0/ambientcg-materials-asphalt
- https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4
- https://github.com/zuujis-cc0/polyhaven-textures-stone-4

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
