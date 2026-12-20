# Optional Poly Haven high-resolution pack

This source pack is separate from the Android APK. It preserves native-resolution
CC0 material and environment sources for authoring, conversion and future
renderer integration. Android must not load the complete 8K/16K source pack
into memory at startup.

## Pinned selection

The selection is in `highres-selection.json`. It contains four native 16K
surface sets, several native 8K road/gravel/concrete sets and one 16K HDRI
master. The importer queries the official Poly Haven metadata API before each
build, rejects any resolution that is not actually published for the asset,
and never upscales a smaller source to satisfy a requested tier.

Material channels are downloaded as JPG where the source publishes them:
diffuse, OpenGL normal, roughness, AO, packed ARM and displacement. Missing
optional channels are recorded; diffuse, normal and roughness (or rough+AO)
are required for every selected texture. HDRIs are kept as HDR/EXR source
masters.

## Integrity and download safety

- Only `https://api.polyhaven.com` metadata and `https://dl.polyhaven.org`
  files are accepted.
- API-declared byte sizes and MD5 digests are verified during download.
- The build computes SHA-256 for every output file.
- Interrupted downloads resume with HTTP Range where supported, then must
  pass the complete provider digest before being atomically renamed.
- The entire selection is limited to 9.5 GiB.
- Generated manifest records asset id, title, category, authors, native max
  resolution, physical dimensions, file sizes, provider MD5 and local SHA-256.
- All source assets are CC0-1.0. The build and source manifest retain a
  `Powered by Poly Haven` credit and point to the provider's API terms.

## Build the pack

GitHub Actions workflow: **Build optional Poly Haven high-resolution asset
pack**.

A regular push validates Python tests and resolves current provider metadata.
The expansion-branch workflow also builds and uploads the source pack. Run it
manually with `download=true` to request a fresh bundle. The result is a
Zstandard-compressed archive plus a SHA-256 sidecar and per-file manifest.

## Runtime status

These are real high-resolution source assets, not claims of a finished
16K real-time renderer. Current SSG material selection uses diffuse textures;
the rest of the PBR channels are preserved for a future shader/material pass.
The Android runtime keeps its regular texture set and memory budget. A
projected-screen-size streamer, GPU compression, mip residency and per-device
resolution selection are still required before these large masters should be
used interactively.
