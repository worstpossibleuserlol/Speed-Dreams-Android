# Imported asset source

**Branch:** `materials/asphalt-roads`

A pinned Git submodule makes the full heavy asset repository available without duplicating hundreds of megabytes into this project's Git history.

- Source: https://github.com/zuujis-cc0/ambientcg-materials-asphalt.git
- Pinned commit: `0b3aaed053f6d3e0f4cdd450841546e9e6c470a7`
- License reported by GitHub: **CC0-1.0**
- Repository size at pin time: about 795 MiB
- Contents: 23 asphalt PBR materials with 1K and 2K JPG map sets
- Local submodule path: `assets/vendor/ambientcg-asphalt`

## Checkout

```sh
git submodule update --init assets/vendor/ambientcg-asphalt
```

The source pack contains both 1K and 2K variants. Prefer the 2K maps for close road surfaces and 1K for distance surfaces after checking renderer format and texture budget. Use the NormalGL/NormalDX map that matches the renderer. Keep the source license and upstream manifest with the imported content.

This is a source import, not a claim that the material has already been integrated into the renderer or tested in-game.
