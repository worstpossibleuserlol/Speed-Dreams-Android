# Android app shell

This is the SDL 2.32.10 Android application shell for the Speed Dreams native
port. It is ARM64-only and includes a first-run installer activity that copies
the pinned base data and native module tree into app-private storage before
launching SDL.

The APK build workflow fetches the pinned `speed-dreams-data` submodule,
preserves its license/notice files, downloads and SHA-256 records the 200
pinned CC0 2K diffuse maps, builds the native engine, stages the data and
modules, and then runs the Gradle packaging smoke test.

The app shell is not considered playable until the full engine build, APK
inspection, install/launch test and runtime module/data checks all pass.
