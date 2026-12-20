# Photorealism expansion

Updated: 20 December 2026

This work extends the existing Speed Dreams engine and Android port. It does
not replace the engine with a new renderer, and it does not treat a checklist
or asset count as proof that a feature works in-game.

## Implemented in this branch

### Wet-road handling
- Each simulated wheel now tracks a bounded contact-patch water-film value.
- Water accumulates with rain and drains with wheel speed, tread depth and the
  configured tyre tread-drain factor.
- Compound grip blends between dry and wet friction using the accumulated
  film instead of switching immediately from the global rain scalar.
- A bounded high-speed aquaplaning penalty increases with water film and tread
  wear.
- A standalone C++ unit test covers dry conditions, rain accumulation,
  drying, tread-dependent aquaplaning and value bounds.


### Wet-physics robustness follow-up
- Tyre tread depth is now recalculated from live wear and feeds the water-film
  drainage / aquaplaning model on the next physics update.
- Weather helpers clamp non-finite values, implausible speed inputs and large
  frame deltas before they can propagate invalid values through tyre grip.
- Regression coverage includes NaN / infinity, negative time steps, bounded
  time steps and tread-depth changes from new to fully worn tyres.

### Cockpit rain effects
- First-person views receive a restrained screen-space windshield droplet
  layer while the track is wet.
- An automatic wiper sweep is driven by rain intensity and elapsed time, not
  frame count, so its speed stays consistent across frame rates.
- Individual droplets slide down the glass with bounded vehicle-speed drift
  and short streaks; deterministic offsets avoid per-frame random allocation.
- The precipitation pass clamps invalid intensity/speed inputs, skips empty
  particle batches and restores the legacy OpenGL state it changes.
- The windshield overlay saves and restores the legacy OpenGL state it changes
  and is not drawn over chase or mirror cameras.
- Per-wheel tyre water film now drives short-lived pale spray particles,
  trailing behind moving cars even when their tyres are not skidding. Dry
  tyres and very low speeds do not emit the new water spray.
- Wet contact patches also tint new skid marks darker and adjust their
  opacity slightly. This uses each wheel's simulated water film, not only the
  track-wide rain flag.
- Standalone C++ regression tests cover frame-rate independence, invalid time
  values, droplet wrapping, and bounded speed/drift.
- Each windshield bead now retains its own wetness after rain stops. A blade
  sweep clears beads near its segment, rain replenishes them, and dry weather
  gradually removes the remaining water. The wiper continues briefly after
  precipitation ends until the glass is clear.

This is a lightweight cockpit effect for the existing fixed-function renderer;
it is not a glass refraction or physically simulated fluid solver.

### Official vehicle and track content
- Added a safe archive installer for the verified 73-car / 74-track catalog.
- ZIP and TAR extraction rejects traversal, symlinks, hardlinks, special files,
  duplicate paths, oversized entries and hash/size mismatches.
- Package license and source metadata are written into the installed game data.
- The Android build now downloads and stages these packages; CI must pass before
  the complete pack set is considered integrated.
- The AC3D model loader now bounds-checks its fixed material table, rejects
  out-of-range material indices with a safe neutral material, and preserves
  material numbering when a malformed MATERIAL entry is encountered.
- It also bounds vertex/reference/surface/child/embedded-data counts,
  checks truncated records, validates each face vertex index before indexing
  model arrays, and validates strip geometry before building its vertex
  arrays. Malformed or oversized model files are rejected rather than allowed
  to corrupt adjacent memory.

### Large-content Android packaging
- The full base game data, 73-car / 74-track import, 200 material catalogue,
  and companion PBR channel maps are staged outside the APK and packaged in a
  ZIP64 expansion archive. This avoids the APK's ZIP32 4 GiB entry limit
  without silently dropping content.
- The sideload pair is the ARM64 APK plus
  `main.1.org.speed_dreams.android.obb`; the latter includes a SHA-256
  sidecar. First launch extracts into a staging directory, validates each
  entry's path, declared size, duplicate name and CRC, then atomically
  activates the installed data directory.
- CI checks the archive contents, CRCs, checksum sidecar, official cars and
  tracks, and the 200-material manifest. Runtime installation still needs
  validation on a physical Android device.

### Android shell UI
- The first-run installer has a branded title, edition subtitle, clearer
  install status and a tinted progress indicator.

## Existing foundation retained

- The pinned Speed Dreams engine and Android ARM64 build pipeline remain the
  project foundation.
- The existing 200-entry CC0 material catalogue remains intact.
- The verified official content set contains 73 car packages and 74 track
  packages. This branch adds a safe ZIP/TAR installer that verifies each
  archive hash again, rejects path traversal and special files, extracts into
  the runtime cars/tracks roots, and records per-package license provenance.
  CI must validate the complete package set before it is claimed as integrated.
- The SSG selector currently replaces selected diffuse maps. Companion maps
  and the PBR shader prototypes are not yet a fully integrated multi-channel
  material renderer.

## Photorealism engineering backlog

The next work is grouped into systems with explicit acceptance gates:

1. **Materials and surfaces:** import additional CC0 materials; keep source,
   revision, license and per-file hashes; stage diffuse, normal, roughness,
   ambient-occlusion and metalness maps; add material metadata and correct
   channel use in SSG.
2. **Resolution and streaming:** retain 2K/4K for common track assets; reserve
   8K/12K+ for selected hero assets and close-up surfaces; build mip chains,
   GPU-friendly compression, texture streaming and memory budgets. Never
   upscale a small source and label it native 12K.
3. **Vehicle geometry:** expand the legal car catalogue; audit each model's
   scale, wheelbase, track width, wheel pivots, suspension travel, UVs,
   normals, tangent data, glass, lamps, brake discs, underbody and cockpit.
4. **Track environments:** add verified track packages, terrain blending,
   road shoulders, kerbs, gravel traps, vegetation, trackside props, decals,
   drainage, surface variation and better track lighting.
5. **Lighting and reflections:** integrate a mobile-safe environment
   reflection path, car-paint Fresnel/clearcoat, glass response, wet-road
   reflections, shadow filtering and stable day/night lighting. Shader
   prototypes alone do not pass this gate.
6. **Weather:** couple rain rate, surface water, puddle persistence, drainage,
   tyre spray, fog, clouds, windshield droplets and wiper state to the same
   weather state.
7. **Vehicle dynamics:** calibrate load-sensitive tyres, combined slip,
   pressure, temperature, wear, tread drainage, suspension and aero. Any new
   handling model must be compared against baseline telemetry and regression
   tests.
8. **Damage and small details:** add authored underbody parts, wheel-well
   geometry, brake heat, dirt accumulation, paint chips, glass dirt and
   damage states. Deformable body panels require a separate per-model system;
   they are not claimed as implemented.
9. **UI and controls:** modernize the Android first-run experience, touch
   controls, HUD hierarchy, race setup, garage browsing, graphics options,
   weather feedback and accessibility while retaining gamepad support.
10. **Performance and quality assurance:** profile CPU/GPU frame time, shader
    cost, texture residency, draw calls, memory, thermals and frame pacing on
    the Dimensity 6400 minimum target and Dimensity 7050 recommended target.
    Optimization must preserve the selected visible quality.

## Resolution policy

12K+ is an asset-source tier, not a universal runtime texture setting. A
12K RGBA texture alone can consume hundreds of MiB before mipmaps and GPU
copies. The project will retain very high-resolution source assets where
licensed and useful, then stream and select resolution by projected screen
coverage. The Android runtime must not load every 12K source at once.

## Acceptance rules

A feature is complete only when:
- Its code and source asset are committed or pinned.
- Its license and provenance are recorded.
- Automated tests pass.
- The Android ARM64 build passes.
- The feature is visible or measurable in the actual game.
- Relevant gameplay, stability, memory and frame-time checks pass.

A successful APK compile does not prove photorealistic rendering or device
compatibility. The new weather code must pass CI and then be validated in an
in-game wet session on Android hardware.
## Follow-on 1,000-item expansion

The companion [1,000-item expansion specification](PHOTOREALISM_EXPANSION_1000.md)
contains exactly 1,000 individually numbered implementation targets across
materials, vehicles, weather, physics, tracks, UI, Android stability and QA.
These are planned work items, not a claim that 1,000 additional runtime
features have already shipped. The repository validator checks numbering,
uniqueness and completeness; individual items only become implemented when
their code, assets, tests and in-game evidence pass the acceptance rules above.


### Wet-tyre telemetry
- The advanced four-wheel telemetry panel now includes a cyan contact-patch
  water-film bar for each wheel, beside its existing slip, tread and tyre
  temperature indicators. The bars read the live simulation water-film values
  and clamp them to the panel range.


### Progressive brake-light glow
- Brake-light billboard layers now scale from one to four with the greater of
  service-brake or handbrake demand. Headlight and tail-light behaviour stays
  on its existing four-layer setting.
- Inputs are clamped and non-finite brake values cannot increase glow.
- A standalone C++ test covers off, partial, full, handbrake and invalid input.


### AC3D numeric validation
- Vertex coordinates are rejected if non-finite or outside a conservative
  model-space bound before model bounds are calculated.
- Vertex normals and transformed UV channels reject NaN/infinity; UV values
  are bounded before insertion into SSG arrays.
- Regression checks verify both validation paths execute before geometry
  transforms or array insertion.


### Car-light bounds safety
- Car-light registration rejects null cars, invalid car indexes, missing
  anchors and entries beyond the fixed per-car light capacity before any
  array write.
- The car-light table now checks non-positive counts and allocation failure
  before initialization; shutdown tolerates missing allocations.
- Python regression tests cover capacity ordering and allocation checks.


### Smoke-system crash guards
- Smoke initialization validates the configured particle count, delta and
  lifetime, bounds particle count, and handles timer/list allocation failure.
- Per-car smoke updates reject invalid car indexes or incomplete resources
  before indexing wheel/exhaust timers.
- Missing wheel surface/material data uses safe default particle parameters;
  missing track data and invalid exhaust instrument values are guarded.
- Shutdown cleans up safely even after partial initialization.


### Temperature-based brake fade
- Each brake's existing normalized heat value now reduces brake torque
  progressively above 65% temperature, reaching a bounded 28% reduction at
  the hottest state.
- Temperature input, brake pressure, rotor radius and wheel/car speed are
  finite-checked and bounded before thermal updates.
- Brake temperature is explicitly initialized to cold on configuration.
- Standalone C++ tests cover cold brakes, fade onset, hot brakes and invalid
  input. Existing ABS/TCL logic remains upstream of the thermal fade.


### Brake-temperature telemetry
- The live brake temperature from each simulated wheel is now exported to
  the car's public telemetry structure.
- The advanced tyre/brake panel displays four per-wheel brake temperature
  bars, shifting from cool blue toward hot orange with the normalized heat.


### Recoverable Android expansion installer
- The first-run screen now reports determinate extraction progress using the
  actual uncompressed bytes copied from the verified ZIP64 expansion.
- Missing expansion archives reveal the exact Android OBB folder and a
  one-tap copy-path action; installation errors reveal a retry action.
- File path, size, duplicate-entry and CRC checks remain in place, and data
  is still activated only after the complete staging extraction succeeds.


### Wet-weather automatic lights
- The renderer now enables low-beam and rear running-light billboards when
  the shared track water state reaches the wet-weather threshold.
- High beams remain controlled by the driver; normal manual lighting remains
  unchanged when the track is dry.
- The threshold helper treats non-finite water values as dry and is unit
  tested.


### Weather-driven automatic lighting
- Low-beam and rear running lights now activate for live rain levels 1–3 or
  standing-water levels 1–3. The race-setup random sentinel is ignored.
- High beams remain driver-controlled; dry conditions do not force lights on.


### Night-session automatic lighting
- Low beams and rear running lights now also activate between 18:00 and
  06:00 local track time, using the documented seconds-after-midnight field.
- Invalid time values do not trigger the night rule; rain and standing-water
  triggers continue to use the discrete weather levels.
- High beams remain driver-controlled.


### Functional reverse lights
- The two existing reverse-light slots now illuminate when the vehicle's
  documented reverse gear value is active (`_gear == -1`).
- Reverse lights turn off outside reverse; normal tail, brake and auto-low-beam
  lighting remains controlled by its existing conditions.


### Consistent anisotropic texture filtering
- The SGI texture upload path now uses the same extension-checked anisotropic
  filtering setup already used by PNG and JPEG uploads. It only applies when
  the renderer reports support, preserving the fallback on unsupported GPUs.


### Public per-wheel water-film telemetry
- The simulator now exports each wheel's contact-patch water film through the
  public car interface, initialized at wheel setup and refreshed after every
  water-film physics update.
- The HUD reads the public telemetry accessor rather than reaching into
  simulation-private wheel structures.


### Overcast lighting correction
- Corrected the low-visibility/high-cloud lighting branch to use the matching
  red, green and blue sun-colour components for ambient, diffuse and specular
  scene light. This removes an unintended red-channel tint during heavy
  cloud or reduced-visibility conditions.


### Installer storage and completion checks
- Install retries are serialized so a fast double tap cannot start two
  simultaneous extraction workers against the same staging directory.
- The installer checks available private storage against the pre-scanned
  expansion size plus a 128 MiB safety margin before extracting.
- A completion marker is accepted only when the installed game-data root
  contains cars, tracks, drivers, config and data directories. The same
  directory checks run before writing the marker after a new extraction.


### Safe sky-fog calculation
- Exponential sky fog now clamps invalid or extreme visibility and density
  inputs before passing them to OpenGL.
- The sky pre-draw path also checks that the dynamic sky object exists before
  reading its visibility or updating its position.
- Regression coverage includes zero, negative, NaN, infinite and very large
  visibility values.


### Texture mipmap failure handling
- Texture upload validates dimensions and channel counts, caps the mip chain
  at the 20 available levels, and checks allocation-size arithmetic and
  allocation success before generating each mip.
- The GPU proxy-size fallback stops at 1×1 or after 20 attempts, frees
  unconsumed mip buffers, and returns a clean failure instead of shifting
  dimensions toward zero indefinitely.


### Decoded texture memory budget
- PNG, JPEG and SGI image paths share a 256 MiB per-image decoded-memory
  ceiling and overflow-safe width × height × channel calculations.
- SGI row/image allocations are checked before pixel conversion; failed
  allocations abort texture loading without passing invalid buffers onward.
- PNG/JPEG anisotropic filtering is now applied only after mipmap upload
  succeeds.


### Wet track surface shading
- Track geometry now uses the live track-water level to apply a restrained
  diffuse darkening to upward-facing surfaces. The response is strongest on
  horizontal road/ground surfaces and fades out on vertical walls.
- The effect runs through the existing fixed-function SSG vertex-colour path;
  it does not claim screen-space reflections or PBR material rendering.
- The texture uploader now restores the previous OpenGL unpack alignment
  after successful mip upload and after a GPU proxy-size rejection.


### Rain-streak numerical safety
- The rain cone validates the slice count before computing angular steps and
  caps it before any rain-position array access.
- Streak periods are forced positive and bounded; elapsed-time phase uses a
  finite modulo helper, and streak lengths are bounded before vertex creation.
- Regression coverage exercises invalid clocks, zero/negative/non-finite
  periods, and invalid streak lengths.


### Car shadow-map index and projection safety
- Car-part drawing now rejects a missing car-info table or car indexes outside
  the live car count before accessing per-car transforms.
- Shadow-map projected coordinates use finite, bounded inputs and return the
  texture centre when the projection extent is zero, reversed or invalid.
- Environment rotation and distance offsets are protected from non-finite
  values before building fixed-function texture matrices.


### Multi-texture array bounds
- The SSG vertex table clamps requested texture layers to its four-map
  capacity (one base map plus three secondary layers) during construction
  and cloning.
- Multi-texture coordinate/state accessors reject negative or out-of-range
  layer indexes, reject negative coordinate indexes, and fall back safely
  when a secondary coordinate array is absent.


### Transactional game-data activation
- The installer validates the extracted staging directory before replacing
  the current game-data directory.
- Existing data is renamed to a same-filesystem backup, staging is activated,
  and the backup is removed only after the new directory is in place.
- If activation fails, the previous directory is restored; an interrupted
  backup/activation is recovered at the start of the next installation run.


### Console-style Android home screen
- Replaced the installer's automatic jump into the simulator with an original
  motorsport-festival home screen that has a hero scene, clear play entry point,
  content readiness indicators and a compact feature board.
- Added keyboard/gamepad-friendly focus navigation, controller detection,
  soft entrance motion, restrained focus feedback and optional UI haptics.
- Options are limited to real interface preferences (UI motion and haptic
  feedback); simulation graphics and driving settings remain in the game.
