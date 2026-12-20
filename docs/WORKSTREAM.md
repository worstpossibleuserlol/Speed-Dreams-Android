# Lighting, shadows and reflections

**Branch:** `render/lighting-reflections`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Create convincing outdoor lighting with accurate exposure and stable reflections, while retaining substantial visual detail.

## Work items
1. Establish physically-based sun/sky lighting and an exposure pipeline before adding expensive effects.
2. Add filtered shadow maps with cascades or an equivalent technique supported by the renderer; test shadow stability at distance.
3. Use reflection probes/environment maps for cars and static surroundings; consider screen-space reflections only if the render path supports them reliably.
4. Add ambient occlusion and contact shading with conservative radius and temporal stability.
5. Add tone mapping and colour grading controls with separate day, overcast, sunset and night presets.

## Validation gates
- Compare daylight, overcast, sunset and night captures from fixed camera positions.
- Check shadow acne, peter-panning, reflection flicker and transparency sorting.
- Profile GPU cost on the Dimensity 6400-class target without deleting core visual features.

## Dependencies
- `render/pbr-foundation`
- `render/shader-materials`

## Source material
- https://github.com/ilkerzg/free-pbr-library
- https://github.com/ervin-macic/asset-commons

## Definition of done
The branch must contain actual engine-compatible code or imported assets with license/provenance manifests, pass the validation gates, and include a measured device result. This plan alone is not a completed feature.
