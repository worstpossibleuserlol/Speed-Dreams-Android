# Actual texture source imports

This branch now contains four pinned Git submodules supplying the 100 selected CC0 material examples in `ASSET_CATALOG_100.md`. The source repositories contain the heavy image maps (not just previews); this project records stable commit pins so checkouts are repeatable.

| Group | Material examples in catalog | Upstream repository | License | Approx. repository size |
|---|---:|---|---|---:|
| ambientcg-asphalt | 23 | [zuujis-cc0/ambientcg-materials-asphalt](https://github.com/zuujis-cc0/ambientcg-materials-asphalt) | CC0-1.0 | about 888 MB |
| polyhaven-ground-terrain | 30 | [zuujis-cc0/polyhaven-textures-ground-and-terrain-4](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4) | CC0-1.0 | about 885 MB |
| ambientcg-painted-metal | 18 | [zuujis-cc0/ambientcg-materials-painted-metal](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal) | CC0-1.0 | about 728 MB |
| ambientcg-tiles | 29 | [zuujis-cc0/ambientcg-materials-tiles](https://github.com/zuujis-cc0/ambientcg-materials-tiles) | CC0-1.0 | about 878 MB (the upstream repository contains 40 material sets) |

**Total selected material examples: 100.** The tile source repository has 40 folders; this catalog selects 29 and leaves 11 additional candidates available in the same upstream source.

## Pinned revisions

- `assets/vendor/ambientcg-asphalt` → `0b3aaed053f6d3e0f4cdd450841546e9e6c470a7`
- `assets/vendor/polyhaven-ground-terrain` → `3adff909ed25335d6e8eaa455e9221ff6519a91e`
- `assets/vendor/ambientcg-painted-metal` → `ad9485911accd969cb11a7dbc67251cdef08aab5`
- `assets/vendor/ambientcg-tiles` → `8ac423b0bf6f54b3388a7314d86f29fbf42346ea`

## Retrieve the heavy source files

After cloning this branch, initialize the four exact source packs:

```sh
git submodule update --init assets/vendor/ambientcg-asphalt \\
  assets/vendor/polyhaven-ground-terrain \\
  assets/vendor/ambientcg-painted-metal \\
  assets/vendor/ambientcg-tiles
```

Each source pack contains 1K and 2K JPG PBR material map sets. Expect a multi-gigabyte download. Keep source license and manifest files intact; do not commit modified upstream binaries back to the source repositories.

## Asset-use notes

- Select the correct OpenGL or DirectX normal map for the renderer.
- Treat base colour as sRGB and data maps (normal, roughness, AO, displacement) as linear.
- Use mipmaps and sensible texture residency; do not load every map at full resolution into memory simultaneously.
- Map visual surfaces to explicit physics surface IDs for grip; a texture name must not drive physical behavior.
- The source packs are now attached, but material import, renderer shaders and in-game tests are not yet implemented.
