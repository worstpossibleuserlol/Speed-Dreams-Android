# Imported assets and source repositories

This document records the external asset repositories actually pinned as Git submodules in feature branches. The source assets are fetched by Git when the submodules are initialized; the large binary archives are not duplicated in this repository's own Git object history.

## Core 100-material texture branch

Branch: [`resources/catalog-100`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/resources/catalog-100)

The branch pins four CC0 texture repositories:

| Material examples selected | Source | Approx. repository size |
|---:|---|---:|
| 23 asphalt materials | [ambientCG asphalt](https://github.com/zuujis-cc0/ambientcg-materials-asphalt) | 888 MB |
| 30 ground / terrain materials | [Poly Haven ground & terrain](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4) | 885 MB |
| 18 painted-metal materials | [ambientCG painted metal](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal) | 728 MB |
| 29 paving / tile materials | [ambientCG tiles](https://github.com/zuujis-cc0/ambientcg-materials-tiles) | 878 MB |
| **100 material folders selected** | | **about 3.4 GB** |

Each library supplies actual 1K and 2K PBR image maps (colour, normal, roughness and other maps where provided). The upstream tile repository has 40 material folders; the catalog selects 29 of them. The total download is large by design.

### Get the 100 material sources

```sh
git clone --branch resources/catalog-100 --recurse-submodules https://github.com/worstpossibleuserlol/Speed-Dreams-Android.git
cd Speed-Dreams-Android
```

The four submodules are pinned to specific upstream commits. Their own `LICENSE` and `MANIFEST.tsv` files are retained in the source repositories.

## Additional texture and environment packs

These are pinned in the feature branches where they belong:

| Branch | Imported source(s) | Approximate contents |
|---|---|---|
| [`materials/stone-cliffs`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/materials/stone-cliffs) | [Poly Haven stone textures](https://github.com/zuujis-cc0/polyhaven-textures-stone-4) | 37 more stone, rock, slate and wall materials; CC0 |
| [`materials/concrete-tiles`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/materials/concrete-tiles) | [ambientCG tiles](https://github.com/zuujis-cc0/ambientcg-materials-tiles) + [ambientCG concrete](https://github.com/zuujis-cc0/ambientcg-materials-concrete) | paving, tiles and concrete PBR material libraries; CC0 |
| [`vehicles/cockpit-interiors`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/vehicles/cockpit-interiors) | [ambientCG plastic](https://github.com/zuujis-cc0/ambientcg-materials-plastic) + [ambientCG fabric](https://github.com/zuujis-cc0/ambientcg-materials-fabric) | cockpit trim and upholstery PBR maps; CC0 |
| [`world/buildings-props`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/world/buildings-props) | [ambientCG wood](https://github.com/zuujis-cc0/ambientcg-materials-wood) | roadside structure and prop materials; CC0 |
| [`render/lighting-reflections`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/render/lighting-reflections) | [Poly Haven pure skies HDRIs](https://github.com/zuujis-cc0/polyhaven-hdris-pure-skies) + [studio HDRIs](https://github.com/zuujis-cc0/polyhaven-hdris-studio) | outdoor environment maps and car-material look-development; CC0 |
| [`weather/fog-clouds`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/weather/fog-clouds) | [Poly Haven fields & countryside HDRIs](https://github.com/zuujis-cc0/polyhaven-hdris-fields-and-countryside) | outdoor environment maps; CC0 |

The source libraries across all current texture/material/HDRI branches total roughly 8 GiB by GitHub repository-size metadata. You do not need to download all branches to use the core 100-material pack.

### Get one feature branch's asset pack

For example:

```sh
git clone --branch materials/asphalt-roads https://github.com/worstpossibleuserlol/Speed-Dreams-Android.git
cd Speed-Dreams-Android
git submodule update --init
```

Switching to another feature branch changes its `.gitmodules` file and asset pointers; run `git submodule sync` followed by `git submodule update --init` after switching.

## Vehicle model

Branch: [`vehicles/car-library`](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/tree/vehicles/car-library)

Pinned source: [Spectral GT RS](https://github.com/JaronKBragg7337/spectral-gt-rs), commit `34499c501908818a2b08e589a7aecf963343cee7`. The pinned repository contains a game-ready GLB (about 4.7 MB), editable Blender source (about 1.2 MB), and vehicle detail. Its root `LICENSE` is CC0-1.0. This is one additional sports-car source, not a full roster; the GLB still needs conversion/import and physical calibration for Speed Dreams.

Get it with:

```sh
git clone --branch vehicles/car-library https://github.com/worstpossibleuserlol/Speed-Dreams-Android.git
cd Speed-Dreams-Android
git submodule update --init assets/vendor/spectral-gt-rs
```

## Physics and rendering code

The physics branches now pin the Speed Dreams engine-code source at commit `9a702d031fb09f946865fdcf077e9c2c4886647e`. The actual simulation source is under:

- [`src/modules/simu/simuv5/`](https://github.com/Sparky-OS/speed-dreams-code/tree/stereo3d/src/modules/simu/simuv5) — vehicle, wheel, axle, braking, engine, transmission, differential, suspension, aerodynamics and atmosphere implementation.
- [`src/interfaces/iphysicsengine.h`](https://github.com/Sparky-OS/speed-dreams-code/blob/stereo3d/src/interfaces/iphysicsengine.h) — physics-engine interface.
- [`src/modules/graphic/osggraph/`](https://github.com/Sparky-OS/speed-dreams-code/tree/stereo3d/src/modules/graphic/osggraph) — OpenSceneGraph graphics implementation.

Code license: GPLv2-or-later according to the source README. This is a GitHub copy of the Speed Dreams engine-code project with renderer changes; it must be compared with official upstream before production adoption.

Initialize the engine code **without recursively initializing nested submodules**:

```sh
git clone --branch physics/tire-model https://github.com/worstpossibleuserlol/Speed-Dreams-Android.git
cd Speed-Dreams-Android
git submodule update --init engine/speed-dreams-code
```

Do not use `--recursive` for this engine pointer. The nested `speed-dreams-data` submodule contains separate original game data/visual assets and remains intentionally excluded. The `freesolid` dependency also remains uninitialized until the build plan resolves it.

## Integration status

The assets and engine code are pinned source dependencies, not completed game features. The Android application, NDK build, renderer integration, material assignments, physics changes, weather behavior and vehicle import/calibration still need implementation and testing. No APK or playable build is claimed.
