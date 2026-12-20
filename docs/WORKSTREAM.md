# Dynamic day/night cycle

**Branch:** `weather/day-night`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Support changing sun angle, sky colour and artificial lighting through a full day.

## Work items
1. Create a deterministic time-of-day clock that can be fixed for replay and test captures.
2. Drive sun direction, colour temperature, sky gradient and ambient illumination from time.
3. Enable vehicle headlights, brake lights, track floodlights and road lamps based on environment lighting.
4. Tune exposure and tone mapping so dark scenes remain readable without flattening daytime contrast.
5. Keep weather/cloud state composable with the day/night cycle.

## Validation gates
- Capture the same scene at dawn, noon, sunset and night with consistent exposure.
- Headlight and brake-light visibility tests at multiple weather levels.
- Time progression is deterministic in saved replays and benchmark runs.

## Dependencies
- `render/lighting-reflections`
- `weather/fog-clouds`
- `vehicles/cockpit-interiors`

## Source material
- https://github.com/ervin-macic/asset-commons
- https://www.speed-dreams.net/en

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
