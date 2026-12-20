# Android ARM64 port foundation

This branch is the first **code-bearing Android port step**, not a finished APK.

## Graphics compatibility route

The engine currently uses desktop OpenGL compatibility calls in its SDL menu and legacy SSG renderer. Directly switching those call sites to OpenGL ES 3 would break functions such as immediate-mode drawing and the fixed-function matrix/texture state.

This branch pins [GL4ES](https://github.com/ptitSeb/gl4es) at `afa2a3466a91b6e84c284e95e7586107c4cbd869` (MIT). GL4ES translates the legacy OpenGL 1.x/2.1 API to GLES on Android. The intended initial path is:

1. SDL creates an Android GLES 2.0 context.
2. GL4ES is initialized against that SDL-created context.
3. Existing Speed Dreams OpenGL calls route through GL4ES.
4. The legacy SSG renderer is the initial renderer; the OSG renderer remains a later integration target.

This avoids pretending that an OpenGL ES context alone makes the existing desktop renderer compatible.

## Source pins

- Engine: `Sparky-OS/speed-dreams-code` at `9a702d031fb09f946865fdcf077e9c2c4886647e` (GPL-2.0-or-later, per engine source README).
- GL4ES: `ptitSeb/gl4es` at `afa2a3466a91b6e84c284e95e7586107c4cbd869` (MIT).
- Existing four CC0 PBR asset submodules are retained on this branch.
- The original `speed-dreams-data` submodule is still intentionally excluded.

## What this change adds

- Pinned engine and GL4ES submodules in the project.
- An Android NDK CMake entry point for `arm64-v8a`.
- An Android-aware OpenGL CMake finder backed by GL4ES.
- A small GLU compatibility implementation for the verified `gluOrtho2D` GUI call.
- An idempotent source patcher that only patches the exact pinned engine revision.
- An NDK build script that applies the patch before CMake configuration.

## Current limits — not yet a playable Android build

The engine's Android dependency set is not yet vendored/built here. SDL2, SDL2_mixer, PLIB, OpenAL, Ogg/Vorbis, ENet, PNG/JPEG, zlib and CURL still need Android-compatible builds or package configs. The initial CMake profile keeps OSG off until its OpenSceneGraph dependency is ported. Game data is also not bundled, so `SD_ASSUME_DATADIR` permits compilation configuration but does not make the game runnable.

No APK, native library build, device launch, touch-control test or renderer benchmark has been produced by this commit. Those are explicit next validation gates.


## Enhanced texture integration

The Android SSG track loader now consumes the shared `android/texture-materials.txt`
manifest. It contains **100 verified CC0 2K diffuse maps** from the four pinned
asset submodules:

- 23 asphalt materials
- 18 painted-metal materials
- 30 tile and concrete materials
- 29 ground and terrain materials

CMake validates every manifest entry and stages exactly these 100 maps in the
build tree under `data/textures/sd-enhanced`, then installs them into the
engine's standard texture directory. The selected diffuse payload is approximately
377.8 MiB. The loader classifies source texture filenames and uses a stable
FNV-1a hash to choose a repeatable material variant within the matching group.
This spreads the collection across road, barrier, pavement and terrain surfaces
without changing source asset files or physics values.

Markings, lines, arrows, logos, signs, decals, vegetation, driver and vehicle
textures are left untouched. Unrecognized names retain their original texture.
The mapping is still filename-based and must be checked against the actual
track-data inventory before release.

**Renderer boundary:** the legacy SSG fixed-function path currently samples the
base-colour/diffuse map only. Normal, roughness, ambient-occlusion and
displacement maps remain available in the pinned source submodules but are not
staged or sampled by this runtime path yet. A normal-mapping/PBR shader is still
a separate renderer task.

The pinned `speed-dreams-data` submodule is now built and installed with the
engine. It provides the game's base data and default configuration for the
built-in Downloads menu. That menu reads the official Speed Dreams asset
database at `https://www.speed-dreams.net/assets.json`. At the time this
integration was checked, the feed listed **74 track packages and 92 car
packages** (about **3.2 GiB** in total). Those optional archives are fetched by
the game when selected; they are not copied into this Git repository or forced
into an APK.

The 100 diffuse maps are staged in the build tree under
`data/textures/sd-enhanced` and installed at
`${CMAKE_INSTALL_DATADIR}/games/speed-dreams-2/textures/sd-enhanced`, matching
the engine's data directory. It integrates
the 100 selected surface-texture maps into the existing track loader. No APK,
native build, on-device render or visual/performance test has been produced.
