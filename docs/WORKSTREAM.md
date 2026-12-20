# Engine, tyre and environmental audio

**Branch:** `audio/engine-environment`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Make audio react to vehicle state, speed, weather and environment.

## Work items
1. Map engine audio layers to RPM, throttle, load, gear and drivetrain; use crossfades rather than simple pitch-shifting alone.
2. Add tyre scrub/squeal, rolling tyre noise, gear shifts, brake cues, wind and road-surface audio.
3. Build rain, thunder, forest, city, pit-lane and crowd ambience layers with licensed or original recordings.
4. Use distance/panning/attenuation for opponents and trackside sources where the audio engine supports it.
5. Maintain a sound-source license manifest; do not rip or imitate proprietary Forza audio files.

## Validation gates
- Engine sound follows RPM and gear without clipping or popping.
- Tyre noise scales with slip and surface type.
- Pause/resume, audio focus loss and output-device changes are handled cleanly.

## Dependencies
- `android/arm64-port`
- `physics/powertrain-drivetrain`
- `physics/tire-model`
- `weather/rain-wet-roads`

## Source material
- https://github.com/Sparky-OS/speed-dreams-code
- https://github.com/pmndrs/racing-game

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measured results. This plan alone is not a completed feature.
