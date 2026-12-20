# Expanded car library

**Branch:** `vehicles/car-library`  
**Status:** design/workstream plan; no runtime implementation exists yet.

## Objective
Add a broader, coherent vehicle roster using properly licensed new models while preserving each car's distinct handling.

## Work items
1. Build a roster plan covering road sports cars, GT, touring, rally, muscle-inspired, off-road and performance SUV classes.
2. Use the CC0 model catalog as a discovery source; the repository advertises over 8,500 CC0 models, but inspect each selected model's preview, topology, scale and individual metadata.
3. Use the Kenney open-wheel racer, futuristic track car and luxury SUV examples only as early import-pipeline test assets; their simple geometry is not the intended final realism level.
4. Do not import models from sources with unclear or conflicting licensing. The Spectral GT project has a CC0 claim in its description but GitHub reports no SPDX license; hold it until the asset-specific license evidence is reviewed.
5. Keep vehicle names, badges, liveries and manufacturer marks original or separately licensed; avoid copying Forza vehicles or logos.

## Validation gates
- Every chosen car has a complete license/provenance record and passes model lint.
- Each car has correct dimensions, wheelbase, mass, power curve, drivetrain and tyre data.
- Check visual consistency across the roster without forcing identical handling.

## Dependencies
- `vehicles/model-ingestion`
- `physics/powertrain-drivetrain`
- `physics/tire-model`

## Source material
- https://github.com/mintdotgg/free-3d-models
- https://github.com/Papyszoo/CC0-Public-Domain-Models
- https://github.com/JaronKBragg7337/spectral-gt-rs

## Definition of done
The branch must contain implemented engine-compatible code or imported licensed assets, pass all validation gates, and include measurements/captures from the target-class device. This plan alone is not a completed feature.
