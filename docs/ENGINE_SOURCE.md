# Engine source for Android port work

Pinned source: https://github.com/Sparky-OS/speed-dreams-code.git at `9a702d031fb09f946865fdcf077e9c2c4886647e` (GPLv2-or-later according to the repository README). This is the engine code only. Its separate `speed-dreams-data` submodule is intentionally not initialized so the original Speed Dreams visual data is not imported.

Initialize only the engine code with `git submodule update --init engine/speed-dreams-code`. Do not use recursive submodule initialization. This branch remains an Android port work plan; the application/JNI layer, NDK build and Android runtime compatibility are not implemented yet.
