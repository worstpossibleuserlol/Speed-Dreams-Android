# Android build status

Updated: 20 December 2026

## Verified foundation

- The vendored Speed Dreams engine source is pinned to upstream commit
  `9a702d031fb09f946865fdcf077e9c2c4886647e`.
- GL4ES plus the GLU compatibility shim compiled for Android `arm64-v8a`
  with NDK 27.2.12479018.
- The engine patcher has passed syntax, application, idempotence and
  whitespace checks.
- The Android graphics path uses the legacy SSG renderer; desktop OSG and
  Java TrackEditor are disabled in the Android build profile.

## Full-engine build blocker and fix

The first full-engine ARM64 dependency build reached PLIB and failed because
PLIB's `fntTXF.cxx` included GL4ES' desktop `GL/glx.h`, which pulled in
unavailable `X11/Xlib.h`.

The Android build branch now carries a pinned vcpkg overlay for PLIB. It
provides a narrowly scoped GLX header for the sole PLIB call
`glXGetCurrentContext()`, and the Android GL4ES target is configured to build
its `NOX11` GLX stubs. This avoids introducing X11 into the Android target.
The fix is not counted as verified until the next full CI run compiles PLIB
and continues through the remaining dependencies and engine.

## Remaining APK prerequisites

| Area | Current status |
|---|---|
| GL4ES + GLU ARM64 compile | Passed |
| Android PLIB/X11 compatibility | Android-only GLX override committed; CI retest in progress |
| Full Speed Dreams engine compile | Pending |
| Android app Activity / manifest | SDL 2.32.10 Activity, manifest and Gradle shell added; packaging test pending |
| SDL Android app lifecycle and input | Not yet implemented |
| Runtime library staging and assets | Not yet implemented |
| Gradle APK packaging | ARM64 Gradle app shell added; CI packaging test pending |
| APK inspection and install/launch test | Not yet implemented |
| Visual profiling on Mali device | Not yet implemented |

## Graphics and physics status

The 100-material set, additional CC0 source libraries, HDRI libraries and one
showcase vehicle source are pinned. Shader files are prototypes, not integrated
SSG renderer materials. The content bundle workflow is separate from the
native compile.

The 200-item goal means an audited content catalogue, not 200 already drivable
cars or 200 completed physics/graphics features. Every imported car needs a
license check, conversion, vehicle config, collision setup and runtime test.
Tire temperature/wear, weather coupling and soft-body deformation still need
actual simulation and rendering implementation.

## Target hardware

- Minimum target: MediaTek Dimensity 6400.
- Recommended target: MediaTek Dimensity 7050.

These remain targets, not measured compatibility claims. Optimization should
retain visible quality and focus on culling, batching, streaming, mipmaps,
loading and CPU/GPU frame-time reductions.
