# Speed Dreams Android

An original, demanding Android racing-game project built around the open-source Speed Dreams simulation engine.

## Development hub

- [Vendored Speed Dreams engine source](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/main/engine/speed-dreams-code)
- [Engine source provenance and dependency notes](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/blob/main/docs/ENGINE_SOURCE.md)
- [37-branch development index](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/blob/project/branch-index/docs/BRANCH_INDEX.md)
- [100-item CC0 texture catalog](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/blob/resources/catalog-100/docs/ASSET_CATALOG_100.md)
- [Imported heavy assets and checkout instructions](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/blob/main/docs/ASSET_IMPORTS.md)

## Visual direction

Target a modern open-road racing presentation with high-detail cars, PBR road surfaces, lighting, reflections, weather, scenery and richer vehicle dynamics. This is an original visual direction; it does not use Forza branding or proprietary Forza assets.

**Target hardware class:** MediaTek Dimensity 6400. The goal is to retain a demanding, visually rich presentation and make measured stability/performance improvements rather than aggressively removing visual features.

## Project status — 20 December 2026

The Speed Dreams engine source is now vendored directly in `main` at `engine/speed-dreams-code/` as 1,756 ordinary tracked files (about 24.55 MiB), rather than a submodule pointer.

**Pinned upstream source:** `Sparky-OS/speed-dreams-code`, branch `stereo3d`, commit `9a702d031fb09f946865fdcf077e9c2c4886647e`. See [ENGINE_SOURCE.md](docs/ENGINE_SOURCE.md) for provenance and dependency details.

Graphics catalogs and the original game-data dependency remain separate from the engine source. The upstream `speed-dreams-data` and `freesolid` submodule contents were not copied into the engine directory.

**Android status:** the mainline integration branch now has a CI-verified GL4ES + GLU ARM64 graphics foundation and a patcher that works with the vendored engine source. The full Speed Dreams engine has not yet been built for Android; the dependency set, app entry point, packaging, playable runtime and APK are still outstanding. See [Android build status](docs/ANDROID_BUILD_STATUS.md).
