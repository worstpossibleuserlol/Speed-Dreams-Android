# Open-road events and progression

**Branch:** `gameplay/open-world-events`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Create an original exploration and event loop that makes detailed routes useful beyond a single race.

## Work items
1. Add event types such as point-to-point sprint, circuit race, time trial, checkpoint route, drift score and endurance.
2. Create a route discovery layer with original fictional event names, checkpoints and unlock conditions.
3. Keep race simulation rules, difficulty, assists and vehicle eligibility transparent in event setup.
4. Add ghost/replay support for personal bests once deterministic replay exists.
5. Design a simple progression path with unlockable cars and upgrades without paid gambling mechanics or loot-box systems.

## Validation gates
- Each event can be started, completed, abandoned and resumed without corrupting save state.
- Timing, checkpoint validation and rewards are deterministic.
- Events remain playable with touch controls and supported controller input.

## Dependencies
- `world/open-road-tracks`
- `ai/opponents-traffic`
- `cameras/replay-photo-mode`
- `ui/garage-hud`

## Source material
- https://github.com/pmndrs/racing-game
- https://www.speed-dreams.net/en

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
