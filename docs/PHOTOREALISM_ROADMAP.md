# Photorealism and content expansion

## Visual direction

Target a modern, high-detail open-road racing presentation inspired by the visual quality of current premium racing games. The project must use original branding and only assets whose licenses permit the intended use. Do not copy Forza logos, UI, proprietary models, textures, liveries or audio.

## Content pinned in this branch

- 200 selected CC0 material variants across nine groups: 23 asphalt, 18 painted metal, 30 tiles, 29 terrain, 20 stone, 20 concrete, 20 plastic, 20 fabric and 20 wood. The Android downloader resolves the pinned source revisions and stages each selected 2K diffuse map plus available normal, roughness, ambient-occlusion, metalness or packed ARM maps, with per-map SHA-256 checksums.
- Additional CC0 libraries for stone, concrete, plastic, fabric, wood and outdoor / studio HDR environments.
- One CC0 showcase sports-car GLB with editable source.
- The separate Speed Dreams base-data repository.
- A catalog importer for official Speed Dreams car and track packs. It filters ambiguous licenses and validates HTTPS, archive size and SHA-256 before downloading.

See the assets README for the pinned source libraries and checkout commands.

## Renderer work

The Android graphics path targets the legacy SSG renderer through GL4ES. The 200-entry material selector is patched into the live SSG AC3D track texture loader: it deterministically chooses category-matched diffuse maps for environment surfaces while preserving vehicle artwork and vehicle-specific maps. The matching 2K source folders are pinned by commit, the build validates their available normal/roughness/AO/metalness channels, and APK staging copies those files plus their CC0 license texts.

The GLSL ES 1.00 shaders in `assets/shaders/gles2` remain prototypes only. They are not connected to SSG draw calls or material metadata. The current renderer path consumes the selected diffuse maps; do not describe the companion maps as active normal-mapped / metallic-roughness rendering yet.

The material shader prototype defines:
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

### Wet skidmark appearance
Fresh tyre marks now use each wheel's simulated water film to darken their
surface colour and adjust opacity modestly. The response is bounded from
fully dry to fully wet and has isolated unit tests.

### Per-wheel tyre spray
Tire spray now reads the same per-wheel contact-patch water film used by the
wet-grip simulation. At sufficient speed and water film, the graphics smoke
system emits pale, rearward-moving spray particles independently of tyre
skid smoke. Particle strength, lift and lifetime scale with the bounded film
value; dry wheels and low speeds do not emit this effect.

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

The current collision / vehicle model is not a BeamNG-style soft-body system. Full body deformation is a separate engineering milestone requiring deformable mesh topology, constraints, damage persistence, safe collision limits and per-model authoring. The Android recompile has not yet added deformable body panels, detachable cosmetic parts, or new damage persistence. Do not advertise dents, detachment or soft-body crashes until those functions work in-game.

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

These are project targets, not verified compatibility claims. The full Speed Dreams engine ARM64 compile and debug APK packaging passed in GitHub Actions run 50630554464, including native-module, 200-material, APK-content and 16 KB alignment checks. The current weather and official-content expansion is being revalidated in a new CI run. Physical-device launch, full-game rendering and device benchmarks remain unverified.

## Acceptance gates

A feature is complete only when its source and license are recorded, its asset loads in the runtime, the renderer shows it, the relevant code passes automated checks, and representative Android devices pass visual, stability and frame-time checks.


## Verified content acquisition

The official-content importer has verified 73 car archives and 74 track archives using HTTPS, declared-size, license and SHA-256 checks. The Android expansion now includes a separate safe installer that rechecks hashes, rejects unsafe archive entries, extracts the packages into the runtime cars/tracks roots and records license provenance. The new APK workflow downloads and stages these packages; this integration is pending the current CI run.

The separate photorealism source bundle contains the pinned source repositories and their license/notice files. It is a source bundle, not a ready-to-use game installation, and its showcase sports-car model is not a drivable vehicle by itself.


### Persistent windshield clearing
The cockpit windshield effect now tracks wetness per visible bead. The
animated blade uses its actual screen-space segment to clear only beads it
passes over. Rain replenishes the droplets, and after precipitation stops the
wiper continues while remaining water is gradually cleared or dries. This is
still a fixed-function screen-space effect, not real glass refraction.


### Wet-tyre telemetry
The existing advanced tyre telemetry overlay now includes one cyan water-film
bar per wheel. It reads each live contact-patch water value, allowing the
driver to see left/right and front/rear differences rather than relying only
on the global weather display.


### Progressive brake-light response
The existing brake-light billboards now scale their additive-looking glow from
one to four draw layers based on brake and handbrake demand. Non-brake lights
retain the existing draw count. The helper clamps invalid input and is covered
by a small standalone unit test.


### Numeric geometry safety
The AC3D loader rejects non-finite vertex positions/normals and unreasonable
model-space magnitudes before calculating model bounds. All parsed UV channels
are checked after texture repeat/offset transforms and before insertion into
SSG arrays. This closes a class of malformed-input rendering failures without
changing valid model geometry.


### Car-light crash guards
The graphics loader now bounds-checks the car index and 14-entry light arrays
before registering any headlight, tail-light or brake-light node. It also
checks allocation before clearing the per-car table and safely handles an
empty or failed allocation path.


### Particle-system safety
The smoke and exhaust particle system now validates per-car timer indexes,
checks allocation outcomes and tolerates missing wheel surface, track or
instrument data. Invalid smoke settings are bounded before allocating timers
or updating particles. The change is intended to avoid malformed-content and
partial-initialization crashes without changing valid particle behaviour.


### Brake heat and fade
The simulator's existing brake temperature state now contributes to braking
torque. Fade starts only after the normalized thermal value exceeds 0.65 and
increases smoothly to a maximum 28% reduction at full heat. The thermal model
bounds pressure, rotor radius and rotational/vehicle speed, and explicitly
initializes brake temperature after configuration.


### Per-wheel brake temperature display
The brake fade model now feeds the standard car telemetry field for all four
wheels. The advanced diagnostic panel shows a per-wheel heat bar, making
front/rear or left/right brake temperature differences visible alongside
water film, tyre slip and tread/temperature indicators.


### Recoverable Android installer UI
The first-run installer now uses a determinate byte-progress bar, displays
completed versus expected extracted data, provides a retry action after a
failed install, and can copy the exact app-specific OBB folder path when the
expansion file is missing. Extraction remains off the UI thread and retains
the existing path, size, duplicate and CRC validation before data activation.


### Automatic low-beam lighting in wet weather
When the track's shared water state is at least 0.15, vehicle low-beam and
rear running lights are drawn automatically. High beams remain driver
controlled, and a dry track does not force lighting on. The threshold is
centralized in a tested helper and reads the same track state used by wet
surface and tyre-spray systems.


### Automatic lights from actual track weather
Low beams and rear running lights now respond to the track's discrete weather
fields: active rain strengths 1–3 or standing-water levels 1–3 turn them on.
The random-weather setup sentinel is ignored after race initialization, and
high beams remain manually controlled.


### Automatic lights for night sessions
Automatic low beams now also activate between 18:00 and 06:00 track-local
time, based on TrackLocalInfo's seconds-from-midnight field. Invalid clock
values are ignored. Wet-weather logic remains driven by discrete rain and
standing-water levels; high beams remain driver controlled.


### Reverse-light activation
The existing pair of reverse-light billboards is now connected to the car's
reverse gear state. They illuminate only while `_gear == -1`; the model's
existing two reverse slots are used without adding new mesh requirements.


### Texture sampling consistency
SGI texture uploads now use the same extension-checked anisotropic filtering
path as PNG and JPEG uploads. This improves oblique-angle texture clarity for
legacy assets without requiring the extension on devices that do not support
it.


### Water-film telemetry interface
Per-wheel water film is now carried through the public car telemetry structure.
It is initialized during wheel setup and refreshed every simulation update.
The graphics HUD consumes the public accessor, keeping simulation-private
wheel state out of the renderer.


### Low-visibility light colour fix
The overcast/low-visibility lighting path now reads matching RGB components
for ambient, diffuse and specular sunlight rather than reusing the red channel
for all three. This preserves the intended sky and environment colour under
heavy cloud cover and reduced visibility.


### Installer resource and completion validation
The Android bootstrap now blocks concurrent retry workers, checks available
private storage before unpacking, and verifies the expected game-data folder
layout before creating or accepting the install marker. This avoids competing
extractors and prevents a partially staged directory from being treated as a
complete installation.


### Sky fog stability
The dynamic-sky fog pass now checks its sky object before use and computes
GL_EXP2 density through a finite, bounded helper. Zero, negative, non-finite
and extreme visibility values cannot pass an invalid density into the GL
state.


### Texture loader stability
The texture mipmap builder now validates image metadata, bounds the number of
generated levels, checks every allocation and prevents size-arithmetic
overflow. If the GPU rejects increasingly smaller proxy textures, the loader
stops at 1×1 or after a finite attempt limit and frees the remaining mip data.


### Decoded image budgets
All texture loaders now share a 256 MiB decoded-image ceiling with
overflow-safe dimension and channel calculations. SGI allocation failures
are rejected before conversion, and PNG/JPEG anisotropic filtering is applied
only after a successful mipmap upload. Very high-resolution source maps remain
asset-tier material and are not all decoded into runtime memory at once.


### Live wet-track diffuse response
The fixed-function track draw path now reads the current discrete track-water
level and slightly darkens upward-facing road and ground polygons. Vertical
trackside geometry receives little or no change. This creates a visible wet
surface cue while keeping the distinction clear: real reflections and
multi-channel PBR materials remain separate renderer milestones.

### Texture upload state restoration
The mipmap uploader saves and restores the caller's OpenGL unpack alignment
on both success and proxy-size failure paths, preventing texture upload from
leaking altered pixel-store state into later renderer work.


### Rain streak numerical guard
The precipitation cone now returns before dividing when its slice count is
zero or negative, caps the count before indexing its fixed rain-position
array, and computes the animation phase through a finite bounded period
helper. Invalid time/period values can no longer generate NaN streak vertices.


### Car shadow projection guards
The car-part renderer validates its stored car index against the current
vehicle count before reading per-car transform data. Shadow texture coordinates
now use a finite projection helper that handles degenerate extents, while
environment angles and distance offsets are made finite before matrix setup.


### Multi-texture array safety
The fixed-function SSG vertex table supports one base texture plus three
secondary maps. Construction and cloning now clamp layer counts to that
capacity, and its coordinate/state accessors validate both layer and
coordinate indexes before reading or replacing fixed-size array entries.


### Installer rollback protection
Game-data activation now preserves the previous install in a sibling backup
directory until the fully CRC-checked and folder-validated staging directory
has been renamed into place. Failed activation attempts restore the previous
directory, and interrupted transactions are recovered on the next run.


### Console-style Android entry experience
The verified installer now hands off to a dedicated landscape home screen
before launching SDL. Its original motorsport-festival layout has a large
hero panel, a single working start-game action, live content readiness
indicators, and compact feature cards for the integrated weather and surface
systems. D-pad/keyboard navigation, detected-controller status, restrained
focus feedback, reduced-motion preference and optional interface haptics are
included. Unsupported garage/career/store controls are not presented as
working buttons; the full game remains the source of simulation menus.
