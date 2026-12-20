# Engine source for wet-weather systems

Pinned Speed Dreams code: https://github.com/Sparky-OS/speed-dreams-code.git at `9a702d031fb09f946865fdcf077e9c2c4886647e` (GPLv2-or-later according to its README). This makes the simulation and rendering baseline available for reviewing rain, surface response, spray and weather hooks. The original game-data submodule is intentionally excluded.

Initialize only with `git submodule update --init engine/speed-dreams-code`; do not recursively initialize nested submodules. Wet-weather visuals and physics still require implementation and repeatable dry/wet tests; this source pointer does not add rain behavior by itself.
