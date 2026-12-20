# CMake + Android NDK build chain

**Branch:** `android/cmake-build`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Establish a reproducible ARM64 build for the C++ engine and its dependencies, then package it in a real Android app.

## Work items
1. Audit upstream CMake targets, compiler flags, optional components and dependency discovery before changing the build.
2. Create an Android toolchain preset for arm64-v8a and pin supported NDK/CMake versions in the build documentation.
3. Resolve or port SDL, OpenSceneGraph, OpenAL, ENet, libpng/jpeg, zlib, expat, minizip and other actually-required dependencies; do not assume desktop packages are Android-ready.
4. Separate host tools from target libraries; disable desktop-only tools only when they are not needed at runtime.
5. Create reproducible debug/release packaging and CI steps once an Android project exists.

## Validation gates
- Clean configure/build from a fresh checkout with a recorded toolchain.
- Inspect APK contents and ABI; verify native libraries load.
- Run a smoke test that initializes and shuts down the engine on device.

## Dependencies
- `engine/speed-dreams-code`
- `android/arm64-port`

## Source material
- https://github.com/Sparky-OS/speed-dreams-code/blob/stereo3d/CMakeLists.txt
- https://github.com/Sparky-OS/speed-dreams-code/blob/stereo3d/README.md

## Definition of done
The branch must contain actual engine-compatible code or imported assets with license/provenance manifests, pass the validation gates, and include a measured device result. This plan alone is not a completed feature.
