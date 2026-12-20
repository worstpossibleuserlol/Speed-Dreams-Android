# Surface-dependent vehicle grip

**Branch:** `physics/surface-grip`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Make asphalt, painted lines, kerbs, gravel, dirt, sand, grass and wet roads affect driving in a consistent way.

## Work items
1. Define a stable surface-type enum/material metadata table independent of texture filenames.
2. Assign grip, rolling resistance, roughness and loose-surface response per surface class; use a transition blend at material boundaries.
3. Connect water accumulation from the weather system to grip and tyre spray, with bounded and testable wetness values.
4. Add grip response for kerbs and painted lines without making visual decals accidentally alter physics.
5. Make the material catalog and physics surface table share stable IDs and validation.

## Validation gates
- Driving across each surface produces a measurable and repeatable change in slip and stopping distance.
- Visual materials and physics surface IDs remain aligned through track edits.
- Wet/dry transitions do not create discontinuous force spikes.

## Dependencies
- `resources/catalog-100`
- `physics/tire-model`
- `weather/rain-wet-roads`

## Source material
- https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4
- https://github.com/zuujis-cc0/ambientcg-materials-asphalt

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
