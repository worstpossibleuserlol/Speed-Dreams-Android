# Wind and storm conditions

**Branch:** `weather/wind-storms`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Make weather feel dynamic through wind response and storm atmosphere without creating ungrounded physics effects.

## Work items
1. Define wind direction, average speed and gust envelope in a single weather state shared by visuals and simulation.
2. Use wind to sway trees/grass, move lightweight atmosphere effects and influence vehicle stability only if aero modelling supports it.
3. Add storm cloud cover, changing light, distant rain curtains and controlled lightning as authored effects.
4. Keep storm conditions optional per event/route and deterministic in replays.
5. Do not simulate debris hazards or unpredictable road obstructions that would make mobile controls unfair.

## Validation gates
- Wind direction and gusts remain deterministic from a saved seed.
- Vegetation motion is smooth and not excessively expensive.
- Vehicle response to wind is subtle, measurable and tied to aero data.

## Dependencies
- `weather/fog-clouds`
- `weather/day-night`
- `physics/aerodynamics`

## Source material
- https://github.com/ervin-macic/asset-commons
- https://github.com/Spyridon-Pikoulas/godot-weather-fx-free

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
