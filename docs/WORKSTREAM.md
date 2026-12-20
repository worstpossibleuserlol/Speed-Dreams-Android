# Suspension and chassis dynamics

**Branch:** `physics/suspension-chassis`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Improve weight transfer, bump response, roll and wheel contact while keeping the engine's existing vehicle model as the baseline.

## Work items
1. Document the current suspension implementation, units, integration timestep and per-car tuning fields before editing.
2. Review spring/damper rates, bump stops, travel limits, anti-roll balance, roll/pitch inertia and wheel contact geometry.
3. Model load transfer coherently with chassis mass properties and suspension geometry; avoid stacking duplicate weight-transfer calculations.
4. Tune separate road, GT, rally and off-road setups without making every class feel identical.
5. Capture wheel travel, chassis roll, pitch, ride height and tyre loads in telemetry.

## Validation gates
- Bump, curb, braking dive and cornering-roll tests are repeatable.
- No wheel penetration, unstable oscillation or sudden launch on contact transitions.
- Vehicle remains controllable over uneven surfaces without excessive damping.

## Dependencies
- `engine/speed-dreams-code`
- `physics/tire-model`

## Source material
- https://github.com/cmdr2/car-sim
- https://github.com/Sparky-OS/speed-dreams-code

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
