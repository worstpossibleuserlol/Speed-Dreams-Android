# Engine source for custom shader work

Pinned Speed Dreams engine code: https://github.com/Sparky-OS/speed-dreams-code.git at `9a702d031fb09f946865fdcf077e9c2c4886647e` (GPLv2-or-later per source README). This gives access to the renderer and material handling for shader research. The original Speed Dreams game-data submodule is not initialized.

Initialize only with `git submodule update --init engine/speed-dreams-code`. Do not recursively initialize nested submodules. Shader language/profile must match the actual renderer and Android GL context; do not drop in shaders written for Godot/Unity/modern desktop GL without porting and tests. This is a source pointer, not a completed shader integration.
