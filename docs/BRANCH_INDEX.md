# Speed Dreams Android — development branch index

## Project direction

Build an original, high-detail open-road racing experience using the **Speed Dreams simulation engine** as the foundation. The visual target is modern open-world racing presentation: detailed cars and roads, convincing lighting, strong weather variety, richly dressed environments, and responsive handling. This is a quality target, not permission to copy Forza branding, proprietary models, textures, audio, maps or UI.

**Hardware target:** MediaTek Dimensity 6400 class. Keep the experience intentionally demanding and visually rich; apply modest, measured stability and memory improvements rather than stripping out visual features.

## Current repository reality

At the time this branch plan was created, `main` contained only the initial `README.md`. There was no Android source, native build configuration, application project, renderer integration or game code in this repository. The branches below therefore establish a traceable engineering plan and source catalog; they are not evidence of a working Android port.

## 37 focused branches

1. [`project/branch-index`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/project/branch-index) — Master index, vision, branch strategy and integration order.
2. [`resources/catalog-100`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/resources/catalog-100) — 100 verified CC0 material examples with per-asset source links.
3. [`engine/speed-dreams-code`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/engine/speed-dreams-code) — Pinned Speed Dreams engine-code submodule; base game-data graphics excluded.
4. [`android/arm64-port`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/android/arm64-port) — Android ARM64 integration, app lifecycle, input, storage and surface handling.
5. [`android/cmake-build`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/android/cmake-build) — Native CMake/NDK build chain, dependencies, ABI and reproducible build.
6. [`render/pbr-foundation`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/render/pbr-foundation) — PBR material contract and renderer-side material ingestion.
7. [`render/shader-materials`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/render/shader-materials) — Custom road, paint, glass, rubber, foliage and terrain shaders.
8. [`render/lighting-reflections`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/render/lighting-reflections) — Lighting, shadows, reflections, ambient occlusion and tone mapping.
9. [`materials/asphalt-roads`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/materials/asphalt-roads) — 23 asphalt texture candidates and road surface material setup.
10. [`materials/terrain-gravel`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/materials/terrain-gravel) — 30 dirt, mud, gravel and terrain material candidates.
11. [`materials/metal-barriers`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/materials/metal-barriers) — 18 painted-metal material candidates for barriers, rails and signage.
12. [`materials/concrete-tiles`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/materials/concrete-tiles) — 29 tile/paved material candidates for pit lanes and built environments.
13. [`materials/stone-cliffs`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/materials/stone-cliffs) — 37 additional CC0 Poly Haven stone materials for cliffs and retaining walls.
14. [`vehicles/model-ingestion`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/vehicles/model-ingestion) — Model import pipeline, scale, coordinate conventions, LOD and collision proxies.
15. [`vehicles/car-library`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/vehicles/car-library) — Curated additional car models; per-model license, quality and provenance checks.
16. [`vehicles/wheels-brakes`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/vehicles/wheels-brakes) — Wheel, tyre, brake disc, caliper, suspension and rolling detail.
17. [`vehicles/cockpit-interiors`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/vehicles/cockpit-interiors) — Cockpit geometry, steering, instruments, mirrors and interior materials.
18. [`physics/tire-model`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/physics/tire-model) — Combined-slip tyre forces, load sensitivity, temperature, wear and pressure.
19. [`physics/suspension-chassis`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/physics/suspension-chassis) — Suspension travel, spring/damper, anti-roll, chassis balance and weight transfer.
20. [`physics/powertrain-drivetrain`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/physics/powertrain-drivetrain) — Engine curves, gears, clutch, differential, drivetrain loss and braking.
21. [`physics/aerodynamics`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/physics/aerodynamics) — Drag, lift/downforce, ride-height sensitivity and aero balance.
22. [`physics/surface-grip`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/physics/surface-grip) — Surface-specific grip, water film, dirt, gravel and dynamic transitions.
23. [`weather/rain-wet-roads`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/weather/rain-wet-roads) — Rain intensity, wetting/drying, puddles and wet-road grip feedback.
24. [`weather/fog-clouds`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/weather/fog-clouds) — Fog layers, cloud cover, visibility and atmospheric scattering.
25. [`weather/day-night`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/weather/day-night) — Time-of-day lighting, sun angle, sky colour and headlight response.
26. [`weather/wind-storms`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/weather/wind-storms) — Wind direction, gusts, vegetation motion, spray and storm presentation.
27. [`world/vegetation`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/world/vegetation) — Trees, grass, bushes, wind animation, density and terrain blending.
28. [`world/buildings-props`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/world/buildings-props) — Buildings, bridges, tunnels, road furniture and environment kits.
29. [`world/trackside-detail`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/world/trackside-detail) — Grandstands, fences, pit garages, banners, signs and trackside dressing.
30. [`world/open-road-tracks`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/world/open-road-tracks) — Long-form road routes, elevation, terrain transitions and race circuits.
31. [`effects/particles-skidmarks`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/effects/particles-skidmarks) — Tyre smoke, dust, gravel spray, debris, skid marks and collision effects.
32. [`audio/engine-environment`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/audio/engine-environment) — RPM-linked engine audio, gear changes, tyres, wind, rain and ambience.
33. [`cameras/replay-photo-mode`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/cameras/replay-photo-mode) — Chase/cockpit cameras, replay, photo mode, FOV and motion response.
34. [`ai/opponents-traffic`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/ai/opponents-traffic) — Racing line, opponent strategy, traffic flow, overtaking and difficulty.
35. [`gameplay/open-world-events`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/gameplay/open-world-events) — Exploration routes, time trials, events, discovery and progression systems.
36. [`ui/garage-hud`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/ui/garage-hud) — Garage, car selection, upgrades, race HUD, settings and accessibility.
37. [`quality/performance-release`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/quality/performance-release) — Profiling, memory budgets, thermal stability, QA, packaging and release gates.

## Integration order

1. **Engine and build foundation:** inspect the pinned Speed Dreams code, settle the official-upstream baseline, map CMake dependencies, define Android app lifecycle and establish an ARM64 native build.
2. **Renderer foundation:** document the existing renderer path, add a custom PBR material contract, then implement lighting and shader features behind capability checks.
3. **Asset pipeline:** ingest licensed materials and models with source manifests, hashes, scale checks, texture-map validation and LOD rules. The 100-item texture index is in the `resources/catalog-100` branch.
4. **Simulation:** baseline existing Speed Dreams handling first, then improve tyres, suspension, drivetrain, aero, surface grip and wet-weather response with repeatable telemetry tests.
5. **World and weather:** stage roads, trackside detail, vegetation, buildings, day/night, rain, fog, wind, particles and audio.
6. **Game systems and release:** cameras, AI, events, garage/HUD, save data, device profiling, QA and signed release packaging.

## Branch policy

- Every branch is deliberately isolated and starts from the original `main` commit. No branch is merged automatically.
- Keep source code and external asset data separate. Do not import the upstream Speed Dreams data submodule as part of the engine-only step.
- Store asset provenance and license evidence with every imported file. Prefer CC0 materials; preserve attribution where a source requires it.
- No Forza assets, brand marks, copied map layouts, proprietary music or car branding.
- Do not claim a build works until an Android/ARM64 build and on-device smoke test actually pass.

## Visual direction

- PBR road surfaces with patched tarmac, fine aggregate, edge wear, rubber deposits and surface variation.
- Vehicle materials for paint, clearcoat, glass, rubber, metal, carbon composites and interior trim.
- Long-range scenery with terrain blending, trees, rocks, roadside structures and atmospheric perspective.
- Sun/sky lighting, shadowing, reflections, ambient occlusion, exposure and restrained colour grading.
- Weather that changes both appearance and driving: rain accumulation, wet-road response, spray, fog visibility, gusts and changing daylight.
- Distinct handling by drivetrain, vehicle class, tyre compound, suspension tuning and surface conditions.

## Acceptance standard

Each feature needs visual captures or telemetry, a reproducible test case, license/provenance notes where assets are involved, and a performance measurement on the target class. A branch is not complete merely because a plan or asset link exists.
