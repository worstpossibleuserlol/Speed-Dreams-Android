# Quality assurance, profiling and release

**Branch:** `quality/performance-release`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Keep the graphics ambition while making stability and performance measurable on the target device class.

## Work items
1. Create a build/test matrix for ARM64 Android versions, GPU/driver details, storage and controller states.
2. Profile CPU, GPU, RAM, texture residency, frame-time spikes, thermal behavior and battery use using repeatable routes.
3. Set a high-quality default visual preset for the Dimensity 6400-class target; optimize by removing redundant work and fixing bottlenecks, not by deleting core visual detail.
4. Run soak tests for long races, repeated scene loads, weather changes, pause/resume and device sleep.
5. Record exact source revisions, asset licenses, build dependencies, test artifacts and release signing configuration.

## Validation gates
- Clean release build and install succeed on physical ARM64 device.
- No crash across repeated launch/race/pause/resume cycles.
- Frame-time and memory budgets are documented from device measurements, not guessed.
- License/provenance audit passes before packaging.

## Dependencies
- `android/arm64-port`
- `android/cmake-build`
- `engine/speed-dreams-code`
- `render/lighting-reflections`

## Source material
- https://github.com/Sparky-OS/speed-dreams-code
- https://github.com/zuujis-cc0/ambientcg-materials-asphalt
- https://github.com/mintdotgg/free-3d-models

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
