# Android build status

Updated: 20 December 2026

## Completed in this integration milestone

- The Android patcher now supports the project's vendored engine directory.
  For a vendored checkout, it validates the engine revision using the exact
  pinned commit in `docs/ENGINE_SOURCE.md`; it no longer assumes a nested
  `.git` directory exists.
- The Android GL4ES/GLU foundation has been moved into the mainline integration
  branch and fetches GL4ES at a fixed commit.
- Texture activation is opt-in and guarded by
  `SD_ENHANCED_TRACK_MATERIALS`, so a build without the optional texture
  payload retains its original track textures.
- CI is configured to apply the patch to the vendored engine, verify
  idempotence and whitespace, and compile GL4ES plus the GLU shim for
  `arm64-v8a`.

## CI evidence

- Successful run: [Verify Android mainline foundation](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/actions/runs/50593455517)
- The run compiled `libGL.so` and `libspeed_dreams_glu_compat.a` for Android `arm64-v8a`.
- This result covers GL4ES and the GLU shim only; it is not a full engine build.

## Not completed

| Area | Status |
|---|---|
| GL4ES + GLU Android ARM64 compile | **Passed** (NDK 27.2.12479018, `arm64-v8a`, API 26) |
| Android patcher on vendored engine | **Passed**: syntax, patch application, GL4ES initializer, texture gate, idempotence and `git diff --check` |
| Full Speed Dreams engine compile | Not yet attempted; Android dependency closure is incomplete |
| Base game data | Separate pinned dependency; not integrated into app assets |
| SDL Android Activity / app manifest | Not yet present |
| Gradle APK packaging | Not yet present |
| Device launch / touch controls / runtime profiling | Not yet tested |

## Full-engine dependency work still required

The current upstream engine CMake has mandatory references to PLIB, SDL2,
SDL2_mixer, PNG/JPEG, CURL and FreeSOLID, with additional audio/network/image
dependencies depending on selected options. The Android availability,
configuration and link behavior of these libraries must be verified as a
coherent ARM64 dependency set before the full engine is added to the Android
superbuild. A GL4ES-only check is not evidence that the engine compiles.

The source tree's upstream submodule pins include:

- FreeSOLID: `2c0071923be6afb487ed4e3b84da501f0a2e7e2d`
- Speed Dreams data: `dd1cce133c0fd94f8535803fe5fd60ed338fe401`

They remain separate from the vendored engine snapshot.
