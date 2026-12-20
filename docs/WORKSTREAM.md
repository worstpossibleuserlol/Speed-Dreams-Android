# Custom PBR material foundation

**Branch:** `render/pbr-foundation`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Build a consistent physically based material path for the new visual direction; do not import Speed Dreams base visual data.

## Work items
1. Inspect the existing OpenSceneGraph/OpenGL render path and identify its actual material hooks before selecting a shader strategy.
2. Define a material manifest with base colour, normal, roughness, metalness, ambient occlusion and optional height/displacement maps.
3. Add an asset importer that validates map dimensions, formats, color space, mipmaps, normal-map convention and missing-map fallbacks.
4. Create physically sensible material defaults for painted metal, asphalt, rubber, glass, concrete, soil and car paint.
5. Support material quality tiers without reducing the target visual ambition; use texture streaming/mips and measured memory control.

## Validation gates
- Render a standard material test sphere/plane under multiple light environments.
- Compare normal GL vs DX map orientation and verify the correct convention.
- Check gamma/sRGB, roughness response, mip transitions and missing-map fallbacks.

## Dependencies
- `engine/speed-dreams-code`
- `render/shader-materials`
- `render/lighting-reflections`

## Source material
- https://github.com/zuujis-cc0/ambientcg-materials-asphalt
- https://github.com/ilkerzg/free-pbr-library

## Definition of done
The branch must contain actual engine-compatible code or imported assets with license/provenance manifests, pass the validation gates, and include a measured device result. This plan alone is not a completed feature.
