# Android build status

Updated: 20 December 2026

## Verified graphics foundation

- Android GLES 2.0 / GL4ES initialization is integrated with the vendored
  engine source.
- GL4ES and the GLU compatibility shim compile for `arm64-v8a` using NDK
  27.2.12479018.
- The engine patcher passes source revision validation, patch application,
  idempotence and whitespace checks.
- CI evidence: [Android graphics foundation](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/actions/runs/50593455517).

## Full-engine ARM64 milestone

A separate full-engine CMake profile, vcpkg manifest and GitHub Actions
workflow have been added. The workflow pins the engine, GL4ES, FreeSOLID
and vcpkg dependency registry, then attempts to compile the complete native
engine and its official modules for Android `arm64-v8a`.

Pinned inputs:

- Speed Dreams engine: `9a702d031fb09f946865fdcf077e9c2c4886647e`
- GL4ES: `afa2a3466a91b6e84c284e95e7586107c4cbd869`
- FreeSOLID: `2c0071923be6afb487ed4e3b84da501f0a2e7e2d`
- vcpkg baseline: `9818f30a97c7d9a6e00fc86708cd065773d16ec8`

The Android dependency manifest includes PLIB, SDL2, SDL2_mixer, OpenAL
Soft, PNG/JPEG, cURL/OpenSSL, Expat, ENet, cJSON, minizip, RHash, zlib, Ogg
and Vorbis. The Android PLIB finder bridges the library names expected by
the engine's legacy CMake module to vcpkg's pinned PLIB archive names.

## Current status

| Area | Status |
|---|---|
| GL4ES + GLU ARM64 compile | **Passed** |
| Vendored-engine patcher checks | **Passed** |
| Pinned vcpkg manifest | Added; CI install pending |
| Android PLIB finder | Added; CI validation pending |
| FreeSOLID pinned checkout | Workflow configured; CI validation pending |
| Full Speed Dreams engine compile | **Not yet verified** |
| Base game data staging | Not included in this compile-only profile |
| SDL Android Activity / manifest | Not included |
| Gradle APK packaging | Not included |
| Device launch / touch controls / profiling | Not tested |

The new workflow must pass its final output checks for the engine executable
and the graphics, sound, simulation and legacy UI modules before this
milestone can be marked complete. A dependency-only or GL4ES-only result
does not count as a full engine build.

## Packaging boundary

The full-engine compile profile uses `SD_ASSUME_DATADIR=ON` to allow a
native source build without importing the separate data repository. The
result is not yet a launchable game. Base data, runtime library paths,
Android Activity/manifest, Gradle packaging, controls and device testing
remain follow-up work.
