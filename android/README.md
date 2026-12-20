# Android mainline graphics foundation

This milestone integrates the Android graphics compatibility work with the
vendored engine layout in `main`. It is a native foundation check, **not a
playable game build or APK**.

## Pinned sources

- Speed Dreams engine: `Sparky-OS/speed-dreams-code`, commit
  `9a702d031fb09f946865fdcf077e9c2c4886647e`. The engine is ordinary tracked
  files under `engine/speed-dreams-code/`.
- GL4ES: `ptitSeb/gl4es`, commit
  `afa2a3466a91b6e84c284e95e7586107c4cbd869`, fetched by CMake at configure
  time rather than added as a nested Git submodule.

## What is integrated

- Android GLES 2.0 context setup in the existing SDL screen path.
- GL4ES initialization against the SDL-created context.
- Android guards that skip X11 and desktop-only XRandR setup.
- A small GLU compatibility implementation for the GUI's verified
  `gluOrtho2D` use.
- A mainline-aware patcher that validates the engine commit from
  `docs/ENGINE_SOURCE.md` when the engine has no nested Git checkout.
- Regression checks for patch application, initializer symbol casing,
  idempotence, whitespace, and an Android ARM64 compile of GL4ES + GLU.

## Texture behavior

The patcher includes the 100-entry CC0 diffuse-material selector, but its
runtime activation is gated by `SD_ENHANCED_TRACK_MATERIALS`. The 2K texture
submodules are not yet part of `main`, so the default foundation build does
not enable that path and cannot accidentally point the renderer at missing
files. The normal/roughness/AO/displacement maps are not wired to a PBR shader.

## Current build boundary

The CMake project in this directory builds **only GL4ES and the GLU shim**.
It does not invoke the full Speed Dreams engine build yet.

The full engine still needs an Android-verified dependency set, including
PLIB, SDL2, SDL2_mixer, PNG/JPEG, CURL, OpenAL, Ogg/Vorbis, ENet, and FreeSOLID.
The pinned `speed-dreams-data` base-game content is also separate from the
vendored engine source. Those dependencies and Android app packaging must be
integrated before a full native engine build or APK can be claimed.

## Run the foundation check

From a Linux environment with CMake, Python 3, Android SDK and Android NDK
installed:

```sh
export ANDROID_NDK_HOME="$ANDROID_HOME/ndk/27.2.12479018"
android/test-android-foundation.sh
```

The script applies the engine patch and builds the ARM64 graphics foundation.
