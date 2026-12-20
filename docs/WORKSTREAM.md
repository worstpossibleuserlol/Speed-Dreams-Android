# Tyre dynamics and temperature

**Branch:** `physics/tire-model`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Improve tyre response with measurable slip, load, temperature, pressure and wear rather than arbitrary arcade grip.

## Work items
1. Baseline the existing Speed Dreams tyre model and capture force, slip angle, slip ratio, load and temperature telemetry before changing equations.
2. Evaluate combined longitudinal/lateral slip and load sensitivity; preserve stable low-speed and high-speed behavior.
3. Add tyre temperature and pressure state only if the simulation can update it at a reliable fixed timestep.
4. Model wear and degradation by compound and temperature window; expose the effect in telemetry and tuning.
5. Calibrate against repeatable skidpad, braking, acceleration and cornering tests; avoid grafting experimental physics code without validating units and assumptions.

## Validation gates
- Tyre force curves remain continuous and stable around zero slip.
- Skidpad, braking and acceleration results are repeatable across runs.
- Temperature and wear change lap performance gradually and predictably.

## Dependencies
- `engine/speed-dreams-code`
- `physics/surface-grip`
- `physics/suspension-chassis`

## Source material
- https://github.com/cmdr2/car-sim
- https://www.speed-dreams.net/en/about

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
