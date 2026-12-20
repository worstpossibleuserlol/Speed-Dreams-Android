# Engine source for PBR renderer work

Pinned Speed Dreams engine code: https://github.com/Sparky-OS/speed-dreams-code.git at `9a702d031fb09f946865fdcf077e9c2c4886647e` (GPLv2-or-later in its README). This exposes the existing OpenSceneGraph renderer and material loading path for inspection. The separate original game-data submodule is excluded.

Initialize only with `git submodule update --init engine/speed-dreams-code`, not recursive initialization. Before adding PBR, identify the exact render path and material interfaces used by this engine revision. Keep this code work separate from the heavy CC0 texture sources in the material branches. No PBR renderer has been implemented by adding this pointer.
