# Android app shell

SDL 2.32.10 Android activity and an ARM64-only Gradle application shell.
The engine entry point is exported as `SDL_main` in `libmain.so`; SDL2
is statically linked into that library, so the activity loads only `main`.

After a successful native build, stage its shared libraries with
`android/prepare-apk-libs.sh`, then open `android/` in Android Studio or run
`gradle :app:assembleDebug` with Android SDK 35, NDK 27.2.12479018 and
Gradle 8.9.

This shell is not yet a playable APK. Base-game data deployment, runtime
module discovery/loading, writable user-data paths, touch controls, startup
flow, APK inspection and device launch testing remain acceptance gates.
