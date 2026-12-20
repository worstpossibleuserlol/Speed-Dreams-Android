# Imported vehicle asset source

- Source: https://github.com/JaronKBragg7337/spectral-gt-rs.git
- Pinned commit: `34499c501908818a2b08e589a7aecf963343cee7`
- License: **CC0-1.0**, verified in the pinned repository root `LICENSE` file and README
- Approximate repository size: about 26 MiB
- Contents: one detailed sports car with game-ready GLB, editable Blender source, cockpit/wheels/brakes/materials and renders
- Local path: `assets/vendor/spectral-gt-rs`

Initialize with `git submodule update --init assets/vendor/spectral-gt-rs`.

## License caution

The pinned repository root `LICENSE` file explicitly identifies CC0-1.0, and the README dedicates the original model, source script, renders and showcase code to the public domain. Preserve the license file when packaging. The model is a single-vehicle starting point, not a complete car roster.

## Integration

The source is a GLB/Blender model and is not yet in Speed Dreams' native vehicle format. Check scale (meters), forward axis (+X), wheel pivots, normals, materials, collision geometry and model importer before runtime use. Keep its source materials separate from the game's new PBR shader pipeline. Do not claim it is playable until a real engine import and physics calibration are complete.
