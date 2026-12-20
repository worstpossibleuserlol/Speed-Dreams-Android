# Racing AI and road traffic

**Branch:** `ai/opponents-traffic`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Improve opponents so racing feels competitive and safe rather than scripted or erratic.

## Work items
1. Audit existing Speed Dreams AI drivers and select a baseline before replacing behavior.
2. Improve racing-line following, braking points, corner speed, defensive lines, overtaking and recovery behavior.
3. Add difficulty scaling through pace, consistency and error distributions rather than unfair speed multipliers.
4. If road traffic is added, separate it from competitive opponents and define lane, spacing, right-of-way and safe interaction rules.
5. Use the same physics and surface state for AI and player vehicles.

## Validation gates
- AI runs the same route without repeated collisions or stuck states.
- Overtaking and defensive behavior respects track limits and collision margins.
- Difficulty levels are distinguishable without rubber-banding.

## Dependencies
- `engine/speed-dreams-code`
- `physics/surface-grip`
- `world/open-road-tracks`

## Source material
- https://www.speed-dreams.net/en/about
- https://github.com/Sparky-OS/speed-dreams-code

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
