# Android full-engine ARM64 build

This profile moves beyond the GL4ES-only foundation and attempts to compile
the complete Speed Dreams native engine for Android `arm64-v8a`.

## Pinned dependency inputs

- Speed Dreams engine: `9a702d031fb09f946865fdcf077e9c2c4886647e`
- GL4ES: `afa2a3466a91b6e84c284e95e7586107c4cbd869`
- FreeSOLID: `2c0071923be6afb487ed4e3b84da501f0a2e7e2d`
- vcpkg registry baseline: `9818f30a97c7d9a6e00fc86708cd065773d16ec8`

The vcpkg manifest provides Android builds of PLIB, SDL2, SDL2_mixer,
OpenAL Soft, PNG/JPEG, cURL with OpenSSL, Expat, ENet, cJSON, minizip,
RHash, zlib, Ogg and Vorbis. An Android-specific PLIB finder maps the vcpkg
archive names to the variables expected by this older engine CMake.

## Engine profile

The first full-engine compile profile keeps the legacy SSG renderer and
official native modules. The desktop OSG renderer and Java TrackEditor are
disabled for this Android target. The 100-material texture selector remains
off unless the matching texture payload is actually packaged.

CMake uses `SD_ASSUME_DATADIR=ON` for this compile attempt. This allows the
native sources to compile without copying the separate base-game data
repository into the engine tree. It does **not** make the game launchable.

## Local prerequisites

- Linux host with CMake, Ninja, Python 3 and Git
- Android SDK and NDK 27.2.12479018
- The pinned vcpkg checkout at `.vcpkg/`
- The vcpkg manifest dependencies installed for `arm64-android`
- Pinned GL4ES at `third_party/gl4es/`
- Pinned FreeSOLID at `engine/speed-dreams-code/freesolid/`

After the pinned dependencies have been installed, run:

```sh
android/build-android-engine.sh
```

The GitHub Actions workflow `Build Speed Dreams engine for Android ARM64`
performs the dependency installation and native compile attempt.

## Not an APK yet

This milestone targets the native engine compile only. It does not add the
SDL Android Activity, manifest, application assets, Gradle packaging,
runtime shared-library loading, touch controls or device profiling. A
successful engine compile is a prerequisite for those later tasks, not a
playable build.
