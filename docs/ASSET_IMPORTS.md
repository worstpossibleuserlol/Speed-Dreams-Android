# Imported concrete and paving source packs

This branch pins two external PBR source repositories as Git submodules. They are not copied into the main Git history.

## 1. ambientcg-tiles
- Source: https://github.com/zuujis-cc0/ambientcg-materials-tiles.git
- Pinned commit: `8ac423b0bf6f54b3388a7314d86f29fbf42346ea`
- License: **CC0-1.0**
- Approximate size: about 751 MiB
- Contents: 40 tile and paving material sets
- Local path: `assets/vendor/ambientcg-tiles`
- Checkout: `git submodule update --init assets/vendor/ambientcg-tiles`

## 2. ambientcg-concrete
- Source: https://github.com/zuujis-cc0/ambientcg-materials-concrete.git
- Pinned commit: `d1ceaaa85373c38fa812616db114e285edd8365a`
- License: **CC0-1.0**
- Approximate size: about 792 MiB
- Contents: concrete wall and structural surface materials
- Local path: `assets/vendor/ambientcg-concrete`
- Checkout: `git submodule update --init assets/vendor/ambientcg-concrete`

## Import guidance

Choose maps based on how close the camera gets. Preserve sRGB/base-colour handling, linear data maps, correct GL/DX normal convention, mipmaps and roughness/metalness semantics. Avoid using tiled floor materials on asphalt roads. This source commit does not claim runtime renderer integration.
