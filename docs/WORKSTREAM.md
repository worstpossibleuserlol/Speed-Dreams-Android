# Rain, wet roads and spray

**Branch:** `weather/rain-wet-roads`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Deliver weather that changes both the look of the world and the driving response.

## Work items
1. Inspect and reuse the engine's existing real-time weather support where possible; do not create a second independent weather state system.
2. Add rain intensity, wind direction, road wetness accumulation and dry-back over time.
3. Render rain streaks/splashes, tyre spray, subtle wet reflections and puddles based on local surface wetness.
4. Connect wetness to tyre/surface grip and braking distance through the surface physics model.
5. Keep water response distinct from a simple blue glossy overlay; avoid expensive effects without a measured visual benefit.

## Validation gates
- Rain intensity changes visibility, spray and wetness gradually.
- Wet grip and braking telemetry respond consistently to weather.
- Rain can start/stop mid-session without visual or physics state desynchronization.

## Dependencies
- `physics/surface-grip`
- `render/lighting-reflections`
- `effects/particles-skidmarks`

## Source material
- https://github.com/Spyridon-Pikoulas/godot-weather-fx-free
- https://www.speed-dreams.net/en

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
