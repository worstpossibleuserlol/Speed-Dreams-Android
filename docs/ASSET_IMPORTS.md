# Imported vehicle asset source

- Source: https://github.com/JaronKBragg7337/spectral-gt-rs.git
- Pinned commit: `34499c501908818a2b08e589a7aecf963343cee7`
- License: **CC0 1.0 as explicitly stated in the source README; GitHub API metadata is NOASSERTION**
- Approximate repository size: about 26 MiB
- Contents: one detailed sports car with game-ready GLB, editable Blender source, cockpit/wheels/brakes/materials and renders
- Local path: `assets/vendor/spectral-gt-rs`

Initialize with `git submodule update --init assets/vendor/spectral-gt-rs`.

## License caution

The repository README dedicates the original model, source script, renders and showcase code to CC0 1.0 Universal. GitHub's API does not identify an SPDX license for the repository (it reports NOASSERTION), so preserve the source README and review the exact source revision before redistributing a packaged game. The model is a single-vehicle starting point, not a complete car roster.

## Integration

The source is a GLB/Blender model and is not yet in Speed Dreams' native vehicle format. Check scale (meters), forward axis (+X), wheel pivots, normals, materials, collision geometry and model importer before runtime use. Keep its source materials separate from the game's new PBR shader pipeline. Do not claim it is playable until a real engine import and physics calibration are complete.
