# Engine source for Android CMake/NDK work

Pinned engine-code source: https://github.com/Sparky-OS/speed-dreams-code.git at `9a702d031fb09f946865fdcf077e9c2c4886647e` (GPLv2-or-later in the source README). The game-data submodule is intentionally excluded.

Initialize only with `git submodule update --init engine/speed-dreams-code`; do not recursively fetch nested submodules. The engine still requires a verified Android NDK/CMake dependency graph, ported native dependencies, an Android application host and ARM64 device validation. This pointer is the source baseline, not a successful Android build.
