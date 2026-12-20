# Tyre smoke, dust, skidmarks and particles

**Branch:** `effects/particles-skidmarks`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Connect visual effects to vehicle contact state so effects reinforce the physics rather than play as generic decoration.

## Work items
1. Trigger tyre smoke and skidmarks from slip ratio, slip angle, tyre load and surface type.
2. Generate gravel/dirt spray from wheel contact on loose surfaces and water spray from wetness.
3. Add limited sparks/debris only for appropriate collision/contact events; effects must not affect gameplay unpredictably.
4. Use pooled particles, deterministic lifetimes and distance-aware quality controls.
5. Keep skidmarks aligned to tyre contact and fade them gradually without filling memory.

## Validation gates
- Effects occur only when measured slip/contact conditions justify them.
- Particle pools remain bounded through long races.
- No visible jitter, floating smoke origins or excessive overdraw.

## Dependencies
- `physics/tire-model`
- `physics/surface-grip`
- `weather/rain-wet-roads`

## Source material
- https://github.com/pmndrs/racing-game
- https://github.com/Spyridon-Pikoulas/godot-weather-fx-free

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
