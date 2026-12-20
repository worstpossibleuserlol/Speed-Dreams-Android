# Engine source for powertrain and drivetrain work

Pinned Speed Dreams engine code: https://github.com/Sparky-OS/speed-dreams-code.git at `9a702d031fb09f946865fdcf077e9c2c4886647e` (GPLv2-or-later per upstream README; preserve all notices). The submodule gives direct access to existing engine torque curves, gears, clutch and drivetrain code. It excludes the separate original game-data repository.

Initialize only with `git submodule update --init engine/speed-dreams-code`, not recursive mode. Baseline RPM, torque, gear ratio, clutch, engine braking and wheel-speed telemetry before modifying any vehicle behavior. This branch contains the source pointer, not a completed drivetrain upgrade.
