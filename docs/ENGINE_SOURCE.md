# Vendored Speed Dreams Engine Source

The engine source is stored in this repository at `engine/speed-dreams-code/` as ordinary tracked files, not as a submodule pointer.

## Upstream provenance

- Repository: https://github.com/Sparky-OS/speed-dreams-code
- Branch: `stereo3d`
- Pinned commit: `9a702d031fb09f946865fdcf077e9c2c4886647e`
- Imported layout: the upstream Git archive is unpacked without rewriting its source paths.

This is the Sparky-OS stereo3d source tree at the pinned revision, not a claim that it is an untouched official upstream release.

## Dependencies kept separate

The upstream commit records two Git submodules:

- `speed-dreams-data` — base game data, intentionally kept separate from this engine-source import.
- `freesolid` — an external engine dependency, also not copied into the engine source snapshot.

The upstream `.gitmodules` file is retained for provenance. Git archives do not materialize submodule contents. These dependencies must be supplied separately before attempting a full native build.

## Build status

This import places the engine source in `main`. It does not, by itself, port the engine to Android, integrate the separate graphics/texture branches, or produce a playable build/APK. No native Android build or device test is claimed by this source import.
