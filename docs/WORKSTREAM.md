# Garage, car setup and race HUD

**Branch:** `ui/garage-hud`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Provide a readable mobile-first garage and HUD that exposes the depth of the simulation without clutter.

## Work items
1. Create a garage flow for car selection, preview, class, drivetrain, tuning, paint and upgrade comparison.
2. Build HUD elements for speed, gear, RPM, lap/time, position, route markers, weather and optional telemetry.
3. Add touch-control layouts, left/right-handed layouts and safe-area handling.
4. Make assists, camera, audio, graphics and control settings discoverable and persistent.
5. Use a clear visual hierarchy and fictional game identity; do not reproduce Forza menu layouts or branding.

## Validation gates
- All primary screens are navigable with touch and a controller.
- HUD values match engine telemetry and remain legible at phone aspect ratios.
- Settings persist across force-close/relaunch.

## Dependencies
- `android/arm64-port`
- `gameplay/open-world-events`
- `vehicles/car-library`

## Source material
- https://github.com/joppe2001/racing-game
- https://github.com/pmndrs/racing-game

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
