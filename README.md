# Speed Dreams Android

An original, demanding Android racing-game project built around the open-source Speed Dreams simulation engine.

## Development hub

- [Vendored Speed Dreams engine source](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/main/engine/speed-dreams-code)
- [Engine source provenance and dependency notes](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/blob/main/docs/ENGINE_SOURCE.md)
- [37-branch development index](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/blob/project/branch-index/docs/BRANCH_INDEX.md)
- [200-item CC0 material catalogue](android/texture-materials.txt)
- [Photorealism and physics integration roadmap](docs/PHOTOREALISM_ROADMAP.md)
- [1,000-item photorealism expansion specification](docs/PHOTOREALISM_EXPANSION_1000.md)
- [Imported heavy assets and checkout instructions](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/blob/main/docs/ASSET_IMPORTS.md)

## Visual direction

Target a modern open-road racing presentation with high-detail cars, PBR road surfaces, lighting, reflections, weather, scenery and richer vehicle dynamics. This is an original visual direction; it does not use Forza branding or proprietary Forza assets.

**Hardware targets:** MediaTek Dimensity 6400 minimum, Dimensity 7050 recommended. The goal is to retain a demanding, visually rich presentation and make measured stability/performance improvements rather than aggressively removing visual features.

## Project status — 20 December 2026

The Speed Dreams engine source is now vendored directly in `main` at `engine/speed-dreams-code/` as 1,756 ordinary tracked files (about 24.55 MiB), rather than a submodule pointer.

**Pinned upstream source:** `Sparky-OS/speed-dreams-code`, branch `stereo3d`, commit `9a702d031fb09f946865fdcf077e9c2c4886647e`. See [ENGINE_SOURCE.md](docs/ENGINE_SOURCE.md) for provenance and dependency details.

Graphics catalogs and the original game-data dependency remain separate from the engine source. The upstream `speed-dreams-data` and `freesolid` submodule contents were not copied into the engine directory.

**Android status:** the GL4ES + GLU ARM64 foundation, 200-material manifest validation and engine patcher pass CI. A pinned full-engine ARM64 dependency/build workflow and SDL Android packaging project are in place and undergoing end-to-end CI verification. Do not treat an APK as ready until the full native engine, staged runtime modules, data extraction and APK inspection all pass. See [Android build status](docs/ANDROID_BUILD_STATUS.md).


## Android sideload package

The full-data build ships as two files to avoid the APK's 4 GiB ZIP32 limit:
the ARM64 APK and a ZIP64 expansion archive named
`main.1.org.speed_dreams.android.obb`. Install the APK, place the OBB in
`Android/obb/org.speed_dreams.android/`, then open the game. The first-run
installer extracts the expansion into private app storage. The CI artifact
also includes a SHA-256 checksum file.
