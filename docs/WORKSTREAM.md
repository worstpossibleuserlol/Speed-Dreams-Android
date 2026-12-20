# Asphalt and track-surface materials

**Branch:** `materials/asphalt-roads`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Select realistic road materials from the 23-entry asphalt subset and map them to track zones.

## Work items
1. Review TEX-001 through TEX-023 in the 100-item catalog; shortlist dry racing tarmac, worn public road, patched asphalt and degraded shoulders by preview.
2. Keep 1K/2K JPG map sets together; select GL or DX normal data to match the renderer.
3. Create track material slots for racing line, braking zone, patchwork, painted edge, kerb and shoulder rather than reusing one flat texture everywhere.
4. Add subtle decal/geometry layers for rubber deposits, cracks, tyre scuffs and repaired seams.
5. Track UV scale and texel density across road widths and long straights.

## Validation gates
- Check material repeat scale from cockpit and chase cameras.
- Compare dry and wet variants under the same lighting.
- Verify road grip lookup uses surface metadata, not merely the visual texture name.

## Dependencies
- `resources/catalog-100`
- `render/pbr-foundation`
- `physics/surface-grip`

## Source material
- https://github.com/zuujis-cc0/ambientcg-materials-asphalt
- https://github.com/ambientCG

## Definition of done
The branch must contain actual engine-compatible code or imported assets with license/provenance manifests, pass the validation gates, and include a measured device result. This plan alone is not a completed feature.
