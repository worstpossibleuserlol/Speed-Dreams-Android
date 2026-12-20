# Engine source for suspension and chassis work

Pinned Speed Dreams engine-code repository: https://github.com/Sparky-OS/speed-dreams-code.git at `9a702d031fb09f946865fdcf077e9c2c4886647e` (GPLv2-or-later per source README; preserve individual notices). This provides the real baseline suspension/chassis implementation for inspection. It intentionally excludes the separate original game-data submodule.

Initialize only the code submodule with `git submodule update --init engine/speed-dreams-code`; do not initialize nested submodules recursively. Record spring/damper values, wheel travel, chassis response and tyre loads before editing. The submodule pointer is not a suspension upgrade by itself.
