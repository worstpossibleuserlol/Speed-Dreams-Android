# Painted metal for barriers and track furniture

**Branch:** `materials/metal-barriers`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Apply realistic painted-metal PBR materials to guardrails, fences, signs and track infrastructure.

## Work items
1. Review TEX-054 through TEX-071 and select distinct painted-metal variants for guardrails, poles, gantries and sign supports.
2. Build material presets for new painted metal, weathered paint, scratched exposed metal and dirty barrier sections.
3. Use correct metalness/roughness values and separate painted surfaces from exposed steel.
4. Add damage and dirt as optional masks; do not bake one universal colour onto every object.
5. Keep text, logos and sponsor graphics original or properly licensed.

## Validation gates
- Inspect metal response under direct sun, cloud cover and night lights.
- Verify roughness and normal maps are not inverted or incorrectly colour-managed.
- Check sign readability and barrier silhouette at racing speed.

## Dependencies
- `resources/catalog-100`
- `render/pbr-foundation`

## Source material
- https://github.com/zuujis-cc0/ambientcg-materials-painted-metal

## Definition of done
The branch must contain actual engine-compatible code or imported assets with license/provenance manifests, pass the validation gates, and include a measured device result. This plan alone is not a completed feature.
