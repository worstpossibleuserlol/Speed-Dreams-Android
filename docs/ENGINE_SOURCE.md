# Renderer engine source

Pinned Speed Dreams engine code: https://github.com/Sparky-OS/speed-dreams-code.git at `9a702d031fb09f946865fdcf077e9c2c4886647e` (GPLv2-or-later per source README). The existing Pure Skies and Studio HDRI packs remain pinned as separate submodules. This source pointer exposes the renderer code; it does not implement PBR, reflections or shadow rendering by itself.

Initialize the engine only with `git submodule update --init engine/speed-dreams-code`. Do not initialize nested source-data submodules recursively; the upstream visual data is intentionally excluded.
