# Android build status

Updated: 20 December 2026

## Previously verified APK milestone

GitHub Actions run
[50630554464](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/actions/runs/50630554464)
successfully compiled the full Android ARM64 Speed Dreams engine, staged 27
native libraries, validated the 200-map material manifest, assembled the
debug APK, inspected its contents and passed APK ZIP plus 16 KB ELF alignment
checks.

Artifact:
[ speed-dreams-android-shell-arm64 ](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/actions/runs/50630554464/artifacts/17368093491)

## New photorealism expansion awaiting CI

- Per-wheel water film accumulates during rain and drains according to tyre
  speed, tread depth and tread-drain settings.
- Wet compound grip is blended using the accumulated film with the same load
  and tyre-condition factors as dry grip.
- A bounded high-speed aquaplaning penalty increases with water film and tread
  wear.
- First-person cockpit rain draws windshield droplets and an automatic wiper.
- The Android first-run installer has a polished branded layout.
- A standalone C++ weather model test covers accumulation, drying, bounds and
  aquaplaning relationships.
- A secure official-content installer now extracts the verified 73 car and
  74 track archives into the runtime cars/tracks roots and records license
  provenance. The Android workflow downloads and stages those packs.

The new changes are not build-verified until the latest PR workflow completes.
The earlier APK artifact predates these additions and does not contain the
new weather behavior or the newly integrated official content packages.

## Remaining validation

| Area | Status |
|---|---|
| Android ARM64 dependency and engine compile | Passed in earlier build; rerunning for new changes |
| Dynamic wet-surface unit tests | Pending new CI |
| Official car/track archive extraction and license manifest | Pending new CI |
| APK build with expanded official content | Pending new CI |
| Physical-device install and first launch | Not yet tested |
| In-game wet session and windshield/wiper visual check | Not yet tested |
| Mali frame-time, memory and thermal profiling | Not yet tested |
| PBR normal/roughness/AO/metalness renderer integration | Not implemented |
| Real-time environment reflections and advanced shadow integration | Not implemented |
| Deformable body panels and persistent crash damage | Not implemented |

## Material and resolution scope

The current APK milestone includes 200 selected CC0 2K diffuse materials and
available companion maps. The runtime SSG selector currently chooses diffuse
maps; companion PBR channels are not yet fully consumed by the renderer.

12K+ source textures are reserved for selected hero assets and close-up
surfaces. They require a streaming/mipmap/memory strategy and must not all be
resident at once. Upscaled lower-resolution files are not to be described as
native 12K assets.

## Hardware targets

- Minimum target: MediaTek Dimensity 6400.
- Recommended target: MediaTek Dimensity 7050.

These are design targets, not measured compatibility claims. The earlier APK
was build-verified but has not been installed or profiled on a physical device.


## Expansion archive packaging

The complete base data, imported cars/tracks and CC0 material maps are packaged
as a ZIP64 Android expansion archive instead of being embedded in the APK.
This avoids the Android APK ZIP32 4 GiB central-directory limit without
dropping content. The build artifact now contains:

- `app-debug.apk` — ARM64 application and native engine libraries.
- `main.1.org.speed_dreams.android.obb` — full game data and texture pack.
- `main.1.org.speed_dreams.android.obb.sha256` — archive checksum.

For a manual sideload, install the APK, create
`Android/obb/org.speed_dreams.android/` on shared storage, copy the OBB there,
then launch the app. The first-run installer validates ZIP entries and extracts
the data into app-private storage before launching SDL. The OBB and APK must be
kept together for a clean install.
