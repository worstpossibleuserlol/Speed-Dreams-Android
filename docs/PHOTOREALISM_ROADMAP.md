# Photorealism and content expansion

## Visual direction

Target a modern, high-detail open-road racing presentation inspired by the visual quality of current premium racing games. The project must use original branding and only assets whose licenses permit the intended use. Do not copy Forza logos, UI, proprietary models, textures, liveries or audio.

## Content pinned in this branch

- 200 selected CC0 material variants across nine groups: 23 asphalt, 18 painted metal, 30 tiles, 29 terrain, 20 stone, 20 concrete, 20 plastic, 20 fabric and 20 wood. The Android material downloader currently stages each selected 2K diffuse map with a SHA-256 manifest; normal, roughness, AO, metalness and displacement maps remain a later renderer/data integration step.
- Additional CC0 libraries for stone, concrete, plastic, fabric, wood and outdoor / studio HDR environments.
- One CC0 showcase sports-car GLB with editable source.
- The separate Speed Dreams base-data repository.
- A catalog importer for official Speed Dreams car and track packs. It filters ambiguous licenses and validates HTTPS, archive size and SHA-256 before downloading.

See the assets README for the pinned source libraries and checkout commands.

## Renderer work

The Android graphics path currently targets the legacy SSG renderer through GL4ES. The GLSL ES 1.00 shaders in assets/shaders/gles2 are prototypes only. They are not connected to SSG draw calls, material metadata or the Android runtime yet.

The 200 selected 2K diffuse maps are mapped by the live Android SSG track loader. The downloader now also stages every pinned-source companion channel that exists for each selected material: normal (200), roughness (199), AO (97), metalness (19) and packed ARM (49). These additional channels are staged and checksummed but are not yet consumed by a live PBR shader. The material shader prototype defines:
- Base colour / albedo.
- Tangent-space normal maps for meshes that contain tangent data.
- Packed AO / roughness / metallic maps (R / G / B).
- Metallic-roughness lighting, Fresnel and a clearcoat response for car paint.
- A wet-surface prototype using a reflection cubemap and per-material wetness.

Before renderer integration, verify shader compilation on GL4ES and real Mali hardware. Connect material metadata to track and car mesh state. If the legacy SSG path cannot support a feature reliably, replace that path incrementally rather than presenting prototype shaders as working features.

### Cars and materials

Priorities are metallic paint and clearcoat, carbon-fibre weave, rubber tread and sidewalls, glass, lamps, wheel alloys, brake discs and calipers. Models need separate material slots, UVs and tangent data. Shaders cannot manufacture geometric detail missing from the source mesh.

### Tracks, lighting and environment

Use high-resolution albedo, normal, roughness and AO maps where available. Add mipmaps, sane texture sampling, varied asphalt and gravel, vegetation and grounded trackside materials. Use the pinned HDRIs for look-development and environment lighting after an Android-compatible sampling path is chosen.

### Weather

Build on the existing SSG rain, sky and track-surface systems. Planned work includes wetness accumulation, puddle masks, changing road friction, tyre spray, windshield water and wipers, fog, cloud transitions and day/night lighting. Wet visuals must be coupled to wet-surface grip changes; glossy roads with unchanged dry grip are not a complete weather implementation.

## Vehicle dynamics and crash damage

The existing simulation module already contains wheel, tyre, axle, brake, steering, suspension, differential, powertrain, collision and aerodynamics code. Improve and calibrate those systems rather than adding a disconnected second physics engine.

Priorities:
1. Tyre load sensitivity and combined longitudinal / lateral slip.
2. Temperature and wear state with stable, configurable update rates.
3. Per-surface grip and wetness coupling.
4. Suspension travel, damper response, wheel alignment and chassis load transfer.
5. Vehicle-specific collision zones, deformable visual panels and detachable cosmetic components.

The current collision / vehicle model is not a BeamNG-style soft-body system. Full body deformation is a separate engineering milestone requiring deformable mesh topology, constraints, damage persistence, safe collision limits and per-model authoring. Do not advertise dents, detachment or soft-body crashes until those functions work in-game.

## Medium optimization, with no visible downgrade

Preserve the selected visual preset. Prefer engineering changes that reduce work without silently reducing visual quality:

- Profile CPU and GPU frame time before optimizing a subsystem.
- Frustum and occlusion culling, sensible batching and fewer redundant render-state changes.
- Texture streaming, mipmaps, asset caching and asynchronous loading.
- LOD transitions for distant objects, with no noticeable pop-in at normal driving distance.
- Offline texture compression chosen for the target GPU, followed by image-quality checks.
- Reduce overdraw and shader cost without secretly removing reflections, weather or visible detail.
- Measure frame pacing, thermal stability and sustained performance, not only short benchmark spikes.

Do not quietly lower texture quality, disable reflections, remove weather or reduce visible geometry and then claim a no-compromise optimization.

## Target hardware

| Tier | Target |
|---|---|
| Minimum | MediaTek Dimensity 6400 |
| Recommended | MediaTek Dimensity 7050 |

These are project targets, not verified compatibility claims. The Android GL4ES + GLU foundation and 200-material manifest checks pass. The full-engine and APK workflow is under active CI verification; no successful full-engine APK, device launch, full-game render or device benchmark has been verified yet.

## Acceptance gates

A feature is complete only when its source and license are recorded, its asset loads in the runtime, the renderer shows it, the relevant code passes automated checks, and representative Android devices pass visual, stability and frame-time checks.
