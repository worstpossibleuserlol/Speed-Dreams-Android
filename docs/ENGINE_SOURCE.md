# Engine source for surface-grip work

Pinned Speed Dreams engine code: https://github.com/Sparky-OS/speed-dreams-code.git at `9a702d031fb09f946865fdcf077e9c2c4886647e` (GPLv2-or-later per its README). This provides the current surface and tyre interaction code for review. The original game-data submodule remains excluded.

Initialize only with `git submodule update --init engine/speed-dreams-code`; do not use recursive submodule initialization. Keep render-material IDs separate from physics surface IDs and build explicit mappings. Baseline grip, rolling resistance, slip and stopping distance on each surface before implementing changes. The source pointer alone does not change grip behavior.
