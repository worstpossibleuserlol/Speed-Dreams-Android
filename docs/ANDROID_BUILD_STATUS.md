# Android build status

Updated: 20 December 2026

## Verified foundations

- Vendored Speed Dreams engine source is pinned to upstream commit
  `9a702d031fb09f946865fdcf077e9c2c4886647e`.
- GL4ES + GLU compatibility compiled for Android `arm64-v8a` with the
  pinned NDK in the foundation CI.
- The engine patcher passes Python syntax, application, idempotence and
  whitespace checks.
- The PLIB Android GLX header override is applied after PLIB targets exist;
  it avoids importing desktop X11 headers. Full dependency/engine retest is
  still running.
- The pinned Speed Dreams base-data submodule is fetched for Android builds,
  and its license/notice files are staged into the app package.
- The SDL 2.32.10 Java activity sources, Android manifest, ARM64 Gradle
  application shell, first-run data/module installer and runtime argument
  wiring are committed.

## Graphics and content inventory

- Exactly 200 pinned CC0 2K diffuse maps are listed in
  `android/texture-materials.txt`. The Android build downloads each from its
  pinned source commit, checks JPEG signatures and size limits, records
  SHA-256 hashes, and stages them into the game data tree.
- The Android SSG material selector is enabled for these 200 paths. It is a
  diffuse-map replacement path, not a completed multi-channel PBR renderer.
- The official content importer verified 147 optional packages: 73 cars and
  74 tracks. Nineteen other entries were skipped by the import checks. These
  optional packages are available separately in the photorealism asset bundle
  and are not all embedded in the APK.
- The photorealism bundle contains 13 pinned CC0 source repositories plus
  eligible official downloads, published as seven checksum-verified chunks:
  [asset release](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/releases/tag/photorealism-assets-f6359664e3e1).

## APK readiness gates

| Area | Status |
|---|---|
| GL4ES + GLU ARM64 compile | Passed |
| PLIB Android/X11 compatibility | Fix committed; full native CI retest pending |
| Full Speed Dreams engine ARM64 compile | Pending |
| SDL Android shared entry library and modules | Pending full-engine output verification |
| Base data and runtime module staging | Implemented; CI test pending |
| 200-map download and checksum staging | Implemented; CI test pending |
| Gradle APK packaging | Implemented; CI smoke test pending |
| APK contents and ABI inspection | Workflow check implemented; pending run |
| Install, launch and runtime module/data test | Not yet tested on a device |
| Mali frame-time and graphics profiling | Not yet tested |

## Visual and physics implementation boundary

The 200 maps and 147 optional official content packages are real source
content, not 200 completed renderer or physics features. The PBR shader
prototypes are not yet wired into SSG draw calls. Normal/roughness/AO maps,
HDRI lighting, clearcoat, wet reflections, tire temperature/wear coupling,
and crash deformation still require implementation and runtime validation.

## Hardware targets

- Minimum target: MediaTek Dimensity 6400.
- Recommended target: MediaTek Dimensity 7050.

These are design targets, not measured compatibility claims. Optimization is
intended to preserve visible quality and focus on culling, batching, streaming,
mipmaps, caching and CPU/GPU frame-time reductions.
