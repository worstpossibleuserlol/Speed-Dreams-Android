# Imported ground and terrain source

- Source: https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4.git
- Pinned commit: `3adff909ed25335d6e8eaa455e9221ff6519a91e`
- License: **CC0-1.0**
- Approximate source size: about 843 MiB
- Contents: 30 ground and terrain PBR materials: mud, dirt, sand, gravel and rock
- Local path: `assets/vendor/polyhaven-ground-terrain`

Initialize with:

```sh
git submodule update --init assets/vendor/polyhaven-ground-terrain
```

Select the 2K maps for close terrain and 1K for distant surfaces after profiling. Match `nor_gl` or `nor_dx` to the engine convention. Tie each visual surface to a stable physics material ID; texture filenames alone must not determine grip. This is a pinned source pack, not a claim of in-game integration.
