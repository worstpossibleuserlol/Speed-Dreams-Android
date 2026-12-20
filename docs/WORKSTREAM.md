# Cameras, replay and photo mode

**Branch:** `cameras/replay-photo-mode`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Deliver cinematic but controllable cameras that remain readable on mobile.

## Work items
1. Create chase, hood, cockpit and bumper camera profiles with per-car offsets and collision avoidance.
2. Use speed-reactive FOV sparingly; use bounded smoothing and motion response to avoid nausea and overcorrection.
3. Add replay camera rails or selectable trackside cameras only after simulation state can be recorded deterministically.
4. Create a photo mode with pause, camera orbit, exposure and depth-of-field controls if render support allows it.
5. Keep camera state independent of vehicle physics so camera tuning never changes handling.

## Validation gates
- Camera stays outside car geometry across pitch/roll and suspension travel.
- Replay reproduces vehicle motion and camera events deterministically.
- Photo mode restores the exact race state on exit.

## Dependencies
- `vehicles/cockpit-interiors`
- `render/lighting-reflections`
- `gameplay/open-world-events`

## Source material
- https://github.com/joppe2001/racing-game
- https://github.com/pmndrs/racing-game

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
