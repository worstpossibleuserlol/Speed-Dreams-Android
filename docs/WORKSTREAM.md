# Fog and cloud atmosphere

**Branch:** `weather/fog-clouds`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Build layered atmosphere and visibility variation for a believable outdoor world.

## Work items
1. Define volumetric or layered fog only after the renderer's depth and precision capabilities are known.
2. Add height-based atmospheric fog and distance fade with consistent colour under day, overcast and night.
3. Implement cloud coverage and sky gradients as part of one weather/time-of-day state.
4. Keep fog density and visibility range consistent with AI perception and headlight illumination.
5. Use low-frequency cloud movement and atmospheric perspective to improve long views without excessive particle counts.

## Validation gates
- Visibility changes smoothly with fog density and weather state.
- No z-fighting or abrupt fog cutoff across terrain and track geometry.
- Headlights and taillights remain visible in fog at reasonable distances.

## Dependencies
- `render/lighting-reflections`
- `weather/day-night`
- `ai/opponents-traffic`

## Source material
- https://github.com/Spyridon-Pikoulas/godot-weather-fx-free
- https://github.com/ervin-macic/asset-commons

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
