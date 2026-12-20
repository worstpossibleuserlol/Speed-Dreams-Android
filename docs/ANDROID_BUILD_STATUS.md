# Android build status

Updated: 20 December 2026

## Verified Android ARM64 build

The GitHub Actions run for commit `31585f88e125f23187532c62f63c3a15370d2420`
completed successfully:

- Pinned Android ARM64 vcpkg dependencies built successfully.
- Full Speed Dreams engine configured and compiled for `arm64-v8a`.
- Required SDL entry library, GL4ES, graphics, sound, simulation, UI and
  Android driver modules were found and verified.
- 27 ARM64 shared libraries were staged for the Android application.
- The pinned base-data tree was staged at the runtime data root.
- All 200 selected CC0 2K material entries and their available companion maps
  were validated and staged with license texts.
- Gradle assembled the debug APK.
- APK inspection verified the required ARM64 libraries, the 200-material
  manifest, package metadata, APK ZIP alignment and 16 KB ELF load-segment
  alignment.
- The debug APK artifact was uploaded successfully.

Build run:
https://github.com/worstpossibleuserlol/Speed-Dreams-Android/actions/runs/50630554464

APK artifact:
https://github.com/worstpossibleuserlol/Speed-Dreams-Android/actions/runs/50630554464/artifacts/17368093491

The artifact is named `speed-dreams-android-shell-arm64` and is retained by
GitHub Actions until 3 January 2027. The APK inside the artifact is
`app-debug.apk`.

## Material and content scope

The 200 selected materials are CC0 2K diffuse maps across asphalt, painted
metal, tiles, terrain, stone, concrete, plastic, fabric and wood. The SSG
AC3D loader has a deterministic category-aware diffuse-map selector for
environment surfaces. It keeps vehicle-specific artwork mappings untouched.
Companion normal, roughness, AO, metalness and packed ARM maps are staged where
available, but are not all consumed by a completed multi-channel PBR renderer.

The official content importer separately verified 147 optional packages:
73 cars and 74 tracks. They are available in a separate Actions artifact and
are not all embedded in this APK. The base Speed Dreams data submodule is
staged in the debug app.

The PBR shader files remain prototypes rather than a fully integrated SSG PBR
pipeline. HDRI lighting, clearcoat, wet reflections, tyre temperature/wear
coupling and deformable crash damage still need implementation and runtime
validation. The 200 material entries must not be described as 200 drivable
cars or 200 completed graphics/physics features.

## Remaining validation

| Area | Status |
|---|---|
| Android ARM64 dependency build | Passed |
| Full Speed Dreams engine compile | Passed |
| Required native module checks | Passed |
| Base game-data and material staging | Passed |
| Debug Gradle APK build | Passed |
| APK contents and 200-material manifest | Passed |
| APK ZIP and ELF 16 KB alignment | Passed |
| Device install and first launch | Not yet tested on a physical device |
| In-game track rendering / driving session | Not yet tested on a physical device |
| Mali frame-time, thermal and graphics profiling | Not yet tested |

## Hardware targets

- Minimum target: MediaTek Dimensity 6400.
- Recommended target: MediaTek Dimensity 7050.

These remain project targets, not measured compatibility claims. The debug
APK is build-verified, but physical-device launch, gameplay and sustained
performance have not yet been verified.
