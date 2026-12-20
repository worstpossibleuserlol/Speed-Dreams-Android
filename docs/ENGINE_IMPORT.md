# Speed Dreams engine source pointer

This branch pins the Speed Dreams **engine-code repository only** as a Git submodule.

- Repository: https://github.com/Sparky-OS/speed-dreams-code
- Pinned branch: `stereo3d`
- Pinned commit: `9a702d031fb09f946865fdcf077e9c2c4886647e`
- Source README: https://github.com/Sparky-OS/speed-dreams-code/blob/stereo3d/README.md
- Declared code license: GPLv2-or-later in the README; check per-directory/per-file notices before redistribution.

## Important provenance

The GitHub repository describes itself as a copy of `forge.a-lec.org/speed-dreams/speed-dreams-code` with stereo-buffer detection changes for its OpenSceneGraph renderer. It is **not represented here as the untouched official upstream**. The official Speed Dreams website currently advertises release 2.4.2; before production integration, compare this pinned code against the official 2.4.2 upstream source and record the exact baseline.

## Original game graphics intentionally excluded

The engine repository has a separate `speed-dreams-data` submodule. This branch does **not** add that submodule to the Android repository. The separate engine repository also references a `freesolid` code dependency. Do not initialize nested submodules recursively, because doing so would fetch the separate upstream game-data repository and its original visual assets.

Safe source checkout from this project:

```sh
git clone --no-recurse-submodules https://github.com/worstpossibleuserlol/Speed-Dreams-Android.git
cd Speed-Dreams-Android
git checkout engine/speed-dreams-code
git -c submodule.recurse=false submodule update --init engine/speed-dreams-code
```

Do **not** use `--recursive` for this provisional import.

## What this does and does not mean

The source pointer is added, but this does not yet make the engine build for Android. This repository still needs an Android application, NDK toolchain, dependency ports, a custom data package, renderer integration and on-device tests. Do not claim a playable APK from this commit.

## Next steps

1. Compare the mirror with official Speed Dreams 2.4.2 upstream and choose a canonical source commit.
2. Build the engine natively first to validate dependencies and data interfaces.
3. Establish an Android ARM64 CMake/NDK build.
4. Replace the upstream data dependency with a project-owned data set using newly selected/licensed visuals.
5. Implement custom materials, lighting, weather and world assets on top of the engine.
