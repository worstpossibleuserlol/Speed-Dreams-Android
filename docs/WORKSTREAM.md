# Aerodynamics and high-speed stability

**Branch:** `physics/aerodynamics`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Add vehicle-specific aerodynamic balance and drag with a stable relationship to speed and ride height.

## Work items
1. Inspect current aero fields and establish baseline top speed, acceleration and cornering stability.
2. Use drag, lift/downforce and centre-of-pressure parameters per vehicle; validate sign conventions and units.
3. Account for front/rear balance and speed-dependent downforce; introduce ground-effect terms only when ride height data is reliable.
4. Avoid exaggerated downforce that masks tyre or suspension problems.
5. Add telemetry for aero load, drag force and front/rear balance.

## Validation gates
- Straight-line top speed and coast-down behavior are repeatable.
- High-speed corner stability changes gradually with aero settings.
- No unphysical lift/downforce sign flips across the usable ride-height range.

## Dependencies
- `engine/speed-dreams-code`
- `physics/suspension-chassis`
- `physics/tire-model`

## Source material
- https://github.com/Sparky-OS/speed-dreams-code
- https://github.com/STANLEYKINYUA/Spartan-Engine

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
