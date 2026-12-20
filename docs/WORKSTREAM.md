# Trackside detail and race infrastructure

**Branch:** `world/trackside-detail`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Increase circuit and road-route credibility with detailed, readable motorsport infrastructure.

## Work items
1. Add modular guardrails, catch fencing, kerbs, marshal posts, pit garages, grandstands, gantries, signs and lights.
2. Use the metal and tile material catalog branches for barriers, signs, pit floors and service areas.
3. Add track-specific decals and fictional sponsor/event graphics only; do not use unlicensed brand marks.
4. Make pit lane boundaries, marshal zones, runoff and braking boards readable at realistic racing speeds.
5. Use instancing for repeated fence/rail elements and meaningful LODs for stands and distant track furniture.

## Validation gates
- All trackside geometry respects the racing line, sightlines and collision margins.
- Signs remain legible at approach speed and in low light.
- Repeated props do not show obvious copy/paste seams.

## Dependencies
- `materials/metal-barriers`
- `materials/concrete-tiles`
- `world/buildings-props`

## Source material
- https://github.com/zuujis-cc0/ambientcg-materials-painted-metal
- https://github.com/zuujis-cc0/ambientcg-materials-tiles
- https://github.com/Papyszoo/CC0-Public-Domain-Models

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
