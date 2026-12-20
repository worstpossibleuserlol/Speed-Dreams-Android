# Integrated texture sources

This branch contains four pinned Git submodules and one shared manifest,
`android/texture-materials.txt`. The manifest selects exactly 100 existing
2K base-colour/diffuse maps from the source repositories. The GitHub tree and
pinned source paths have been checked; each selected map exists and each
upstream repository has a root CC0 1.0 Universal license.

| Group | Selected materials | Upstream repository | Pinned revision |
|---|---:|---|---|
| ambientcg-asphalt | 23 | [zuujis-cc0/ambientcg-materials-asphalt](https://github.com/zuujis-cc0/ambientcg-materials-asphalt) | `0b3aaed053f6d3e0f4cdd450841546e9e6c470a7` |
| ambientcg-painted-metal | 18 | [zuujis-cc0/ambientcg-materials-painted-metal](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal) | `ad9485911accd969cb11a7dbc67251cdef08aab5` |
| ambientcg-tiles | 30 | [zuujis-cc0/ambientcg-materials-tiles](https://github.com/zuujis-cc0/ambientcg-materials-tiles) | `8ac423b0bf6f54b3388a7314d86f29fbf42346ea` |
| polyhaven-ground-terrain | 29 | [zuujis-cc0/polyhaven-textures-ground-and-terrain-4](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4) | `3adff909ed25335d6e8eaa455e9221ff6519a91e` |
| **Total** | **100** | | |

The selected 100 2K diffuse maps total approximately **377.8 MiB**. The full
source submodules are much larger because they also contain 1K alternatives and
PBR companion maps. The Android CMake path stages only the 100 diffuse maps
that the current SSG renderer can sample.

## Pinned submodule paths

- `assets/vendor/ambientcg-asphalt`
- `assets/vendor/ambientcg-painted-metal`
- `assets/vendor/ambientcg-tiles`
- `assets/vendor/polyhaven-ground-terrain`

The manifest is the single source of truth for both CMake staging and the
generated SSG material-selection tables in `android/patch-engine.py`. The
patcher validates 23 asphalt, 18 metal, 30 tile and 29 terrain entries before
modifying the pinned engine checkout. CMake independently checks that every
file exists and that exactly 100 diffuse maps are staged.

## Asset use and limits

- All four source repositories include a root CC0 1.0 Universal license.
- The SSG renderer currently loads the diffuse map only.
- Normal, roughness, AO and displacement maps remain in the upstream
  submodules; they are not copied into the runtime material stage until the
  renderer has a shader path that consumes them.
- The current material choice is filename-based and deterministic. It does not
  modify vehicle physics, grip coefficients or surface friction.
- The pinned `speed-dreams-data` submodule is now built and installed by the
  Android CMake configuration. Its `data/config/downloadservers.xml` points
  the built-in Downloads menu at the official asset feed. As checked on
  2026-12-20, that feed listed 74 track packages and 92 car packages, about
  3.2 GiB total. The game fetches selected packages on demand; they are not
  bundled into this Git repository or APK.
- No Android build or in-game visual verification has been performed yet.

To populate the source directories after cloning, run:

```sh
git submodule update --init --recursive
```

This downloads the pinned engine, its nested base-data submodule, GL4ES and the full texture source repositories.
