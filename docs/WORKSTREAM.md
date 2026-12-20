# Engine and drivetrain simulation

**Branch:** `physics/powertrain-drivetrain`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Give each vehicle a distinct power delivery and drivetrain response.

## Work items
1. Record the existing torque curves, gear ratios, shift times, clutch and differential behavior as a baseline.
2. Add per-vehicle engine torque curves and rev limits with realistic engine braking and gearing.
3. Represent FWD, RWD and AWD torque delivery; model differential locking and torque bias only where data supports it.
4. Model gear change delays, clutch coupling and drivetrain losses with stable low-speed behavior.
5. Tie audio pitch and shift cues to actual RPM, load and gear state.

## Validation gates
- Engine RPM, wheel speed and gear ratio stay physically consistent.
- Launch, shift, engine braking and reverse tests pass for each drivetrain class.
- Telemetry and audio state remain in sync under rapid gear changes.

## Dependencies
- `engine/speed-dreams-code`
- `vehicles/car-library`
- `audio/engine-environment`

## Source material
- https://github.com/Sparky-OS/speed-dreams-code
- https://github.com/cmdr2/car-sim

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
