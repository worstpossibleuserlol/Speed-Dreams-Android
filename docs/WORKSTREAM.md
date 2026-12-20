# Android ARM64 application port

**Branch:** `android/arm64-port`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Create the native Android host around the Speed Dreams engine without changing its simulation semantics until the existing engine builds.

## Work items
1. Choose and document the Android UI/Activity host and native entry point after inspecting the engine startup path.
2. Create a JNI boundary for engine lifecycle, frame scheduling, input events, pause/resume, surface recreation and shutdown.
3. Map touch controls and external-controller input to existing steering/throttle/brake interfaces; keep remapping configurable.
4. Use app-private storage for settings, profiles, cache and user-created content; request Android permissions only when a feature needs them.
5. Handle rotation, display cutouts, audio focus, backgrounding, low-memory callbacks and device suspend/resume.

## Validation gates
- Install and launch on ARM64 Android; launch/exit repeatedly without leaked native threads.
- Background/resume and recreate the GL surface without losing the session.
- Verify steering, throttle, brake, camera and menu input with touch and a controller.

## Dependencies
- `engine/speed-dreams-code`
- `android/cmake-build`

## Source material
- https://github.com/Sparky-OS/speed-dreams-code

## Definition of done
The branch must contain actual engine-compatible code or imported assets with license/provenance manifests, pass the validation gates, and include a measured device result. This plan alone is not a completed feature.
