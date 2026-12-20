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

### Cockpit rain effects
- First-person views receive a restrained screen-space windshield droplet
  layer while the track is wet.
- An automatic wiper sweep is driven by rain intensity.
- The overlay saves and restores the legacy OpenGL state it changes and is
  not drawn over chase or mirror cameras.

This is a lightweight cockpit effect for the existing fixed-function renderer;
it is not a glass refraction or physically simulated fluid solver.

### Official vehicle and track content
- Added a safe archive installer for the verified 73-car / 74-track catalog.
- ZIP and TAR extraction rejects traversal, symlinks, hardlinks, special files,
  duplicate paths, oversized entries and hash/size mismatches.
- Package license and source metadata are written into the installed game data.
- The Android build now downloads and stages these packages; CI must pass before
  the complete pack set is considered integrated.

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


## Current high-resolution / vehicle-detail expansion

### Native-resolution CC0 source library
- Added a pinned Poly Haven selection with four native 16K surface masters
  (cracked asphalt, worn asphalt, track shoulder and anti-skid pit-lane tile),
  additional 8K road/gravel/concrete sets and a 16K environment HDRI master.
- Added a resumable source importer that requires HTTPS from the official API
  and CDN, checks provider byte counts and MD5 digests, computes SHA-256 for
  every local file, and enforces a 9.5 GiB total source-pack limit.
- CI validates the live provider metadata and can bundle the full 8K/16K source
  pack as a separate artifact. The phone APK does not load all source masters.
- The 16K masters are genuine provider-published resolutions; they are not
  generated by upscaling the existing 2K materials.

### Brake and under-car detail
- Replaced the old small speed-only brake-temperature tint update with a
  bounded thermal model driven by brake torque and wheel angular velocity.
- Added speed-dependent cooling and temperature-dependent brake fade, using
  the existing normalized brake-temperature telemetry field.
- Increased the procedural brake-disc mesh from 16 to 48 radial segments and
  added a steel-to-hot rotor colour progression.
- Added standalone C++ regression coverage for heat accumulation, cooling,
  temperature bounds and fade thresholds.

These changes improve the existing engine systems; they do not create new
manufacturer-accurate car meshes. The official 73-car / 74-track content pack
remains the source for additional complete vehicles and tracks.

### Still not complete
- The high-resolution PBR channels are preserved in the optional source pack;
  the current runtime SSG path still selects diffuse maps only.
- The 16K HDRI is an environment master, not yet a live cubemap or per-car
  dynamic reflection system.
- Dynamic wet-road reflections, shadow-map filtering, physically modelled glass
  refraction and 3D articulated wiper arms still need renderer integration.
- The existing wiper remains the cockpit overlay effect documented above.
- The source pack does not add 1,000 individually drivable cars or 1,000
  independent physics systems; vehicle packs still require license, model,
  setup, collision and driving validation.


## Verified expansion follow-up

### Native-resolution source pack (built)
- CI resolved 11 Poly Haven CC0 sources and downloaded **4,894,477,740 bytes**
  of native source maps before archive compression.
- The uploaded artifact is **4,775,660,913 bytes** and contains the
  Zstandard-compressed 8K/16K source pack, its SHA-256 sidecar and per-file
  manifest.
- Artifact: [speed-dreams-polyhaven-8k-16k-source-pack](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/actions/runs/50649702952/artifacts/17375524102)
- Artifact ZIP SHA-256: `7c3de3685cb38b8e4a166ca8de204ba75c1313bc31522ac8287e25cd92a39446`.
- The four 16K road/pit-lane sets each include diffuse, OpenGL normal,
  roughness, AO, packed ARM and displacement where published. Six 8K
  road/gravel/concrete sets and a 16K HDRI environment master complete the
  curated 11-asset pack.
- These high-resolution source maps remain an optional offline asset pack.
  They are not automatically installed in the Android APK or uploaded into
  GPU memory at once. Runtime use still requires tier selection and channel
  integration in SSG.

### Low-profile vehicle geometry and brake visuals
- Added a per-car procedural graphite undertray positioned from the actual
  front/rear wheel centers, wheel track and tire radii, plus four subtle
  longitudinal diffuser runners. This is generated as part of the car scene
  graph and follows the model transform.
- Brake rotors now use 48 radial segments (up from 16), with a staged steel to
  hot-glow tint driven by the brake simulation's normalized temperature.
- Brake temperature now accumulates from brake torque multiplied by wheel
  angular velocity, cools with vehicle speed, and progressively fades torque
  in the upper temperature range. Regression tests cover heat, cooling,
  saturation and fade.

### Android quality defaults
- Android's default texture-size residency cap is 4096 pixels per side. The
  existing OpenGL options menu retains higher 8192 and 16384 settings on
  devices whose driver reports support; the high-resolution masters can
  therefore be used as source for downscaled runtime textures.
- Android's default MSAA level is 2 samples rather than the desktop 8-sample
  default. The user can still change the supported setting in the OpenGL menu.
- Corrected the existing multitexture-unit default to read the supported unit
  count rather than the maximum texture-size value.

### Verification
- Fast expansion CI passed on commit `1df967ca290e36d182d318b743e504a70af11f5e`:
  [run 50650013133](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/actions/runs/50650013133).
- Subsequent full Android ARM64 compile runs are validating the undertray and
  graphics-default changes. Do not treat them as verified until the final
  engine compile and APK inspection complete.
