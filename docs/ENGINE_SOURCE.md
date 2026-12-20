# Engine source for aerodynamics work

Pinned Speed Dreams engine code: https://github.com/Sparky-OS/speed-dreams-code.git at `9a702d031fb09f946865fdcf077e9c2c4886647e` (GPLv2-or-later according to the source README). This exposes the current simulation and vehicle parameter code for aerodynamic review. It excludes the separate original game-data repository.

Initialize only with `git submodule update --init engine/speed-dreams-code`; do not initialize recursively. Record current drag/lift/downforce, ride-height sensitivity and stability before changes. Any new aero model must be calibrated with reproducible acceleration/coast-down/cornering tests. The submodule pointer is not a completed physics improvement.
