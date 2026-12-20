# Custom surface shader library

**Branch:** `render/shader-materials`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Add original, engine-compatible shaders that give roads, vehicle paint, glass, rubber and terrain their own response.

## Work items
1. Create road asphalt shader with roughness variation, aggregate detail, subtle normal breakup and rubbered-in racing lines.
2. Create clearcoat car-paint shader with metallic flakes as a restrained optional effect, layered reflections and dirt/wear masks.
3. Create glass and light-lens materials with controlled transparency and physically plausible reflections.
4. Create rubber, tyre-sidewall, brake-metal, carbon-composite, concrete, soil and foliage material variants.
5. Keep shader code compatible with the renderer version actually used by the engine; do not paste Godot shaders directly into the C++ renderer.

## Validation gates
- Shader compile tests on the selected GLES/GL context after capability discovery.
- Material gallery screenshots under sun, overcast and night lighting.
- Regression checks for transparency sorting, texture orientation and shader fallback.

## Dependencies
- `render/pbr-foundation`

## Source material
- https://github.com/zuujis-cc0/ambientcg-materials-asphalt
- https://github.com/zuujis-cc0/ambientcg-materials-painted-metal
- https://github.com/ilkerzg/free-pbr-library

## Definition of done
The branch must contain actual engine-compatible code or imported assets with license/provenance manifests, pass the validation gates, and include a measured device result. This plan alone is not a completed feature.
