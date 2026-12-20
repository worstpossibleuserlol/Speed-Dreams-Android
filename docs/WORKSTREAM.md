# Cockpit and interior detail

**Branch:** `vehicles/cockpit-interiors`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Make cockpit view credible with functional instrumentation and layered interior materials.

## Work items
1. Add separate dashboard, steering wheel, seats, door cards, mirrors, glass and instrument-cluster material slots.
2. Drive speedometer, tachometer, gear and warning indicators from the live vehicle state.
3. Add adjustable cockpit camera position, FOV and mirror views; keep readable controls at mobile aspect ratios.
4. Use realistic glass/metal/rubber/leather-like materials only where source maps and shader support justify them.
5. Keep interior and exterior meshes as independent LOD/culling groups.

## Validation gates
- All gauges agree with telemetry at idle, acceleration, braking and gear changes.
- Cockpit camera does not intersect seats, roof or windshield across supported FOV values.
- Interior materials render consistently at noon, overcast and night.

## Dependencies
- `vehicles/model-ingestion`
- `render/shader-materials`
- `cameras/replay-photo-mode`

## Source material
- https://github.com/zuujis-cc0/ambientcg-materials-painted-metal
- https://github.com/ilkerzg/free-pbr-library

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
