# Engine source for physics work

- Source: https://github.com/Sparky-OS/speed-dreams-code.git
- Pinned commit: `9a702d031fb09f946865fdcf077e9c2c4886647e`
- Code license: GPLv2-or-later as stated by the source README; inspect individual files for notices.
- Local path: `engine/speed-dreams-code`

This submodule supplies the existing Speed Dreams C++ vehicle simulation implementation for inspection and controlled changes. It is deliberately the engine-code repository only; the original `speed-dreams-data` submodule containing the game's base visual data is not initialized here.

Initialize only this path:

```sh
git submodule update --init engine/speed-dreams-code
```

Do not use recursive submodule initialization. Baseline current tyre force/slip/load behavior and telemetry before making changes. Any physics improvements must be validated with repeatable test cases and measured data; this pointer alone is not a modified tyre model.
