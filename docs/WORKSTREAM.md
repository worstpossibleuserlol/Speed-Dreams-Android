# Wheels, brakes and suspension visuals

**Branch:** `vehicles/wheels-brakes`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Improve close-up vehicle detail and believable wheel motion.

## Work items
1. Add wheel meshes with correct rim/barrel/ spokes and tyre sidewall geometry; separate brake rotor and caliper meshes.
2. Animate wheel rotation and steering angle from the physics state; prevent visual wheel spin from drifting away from simulation speed.
3. Show suspension compression and rebound through wheel travel rather than moving the entire car body unrealistically.
4. Add rotor roughness, caliper paint, tyre rubber and metallic rim material presets.
5. Add brake glow only as a restrained high-temperature visual cue after brake-temperature data exists.

## Validation gates
- Wheel rotation matches vehicle speed and wheel radius.
- Steering angle and suspension travel remain stable at full lock and over bumps.
- No clipping between tyre, fender, brake and ground across suspension extremes.

## Dependencies
- `vehicles/model-ingestion`
- `vehicles/cockpit-interiors`
- `physics/suspension-chassis`

## Source material
- https://github.com/ilkerzg/free-pbr-library
- https://github.com/Papyszoo/CC0-Public-Domain-Models

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
