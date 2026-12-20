# Photoreal content bundle

This branch combines pinned visual source libraries with a license-filtered importer for official Speed Dreams car and track packages.

## Pinned content sources

| Source | Purpose | License / pin |
|---|---|---|
| ambientCG asphalt | Road and pit-lane surfaces | CC0; pinned commit |
| Poly Haven ground and terrain | Dirt, gravel, grass and stone ground | CC0; pinned commit |
| ambientCG painted metal | Barriers, rails and vehicle trim | CC0; pinned commit |
| ambientCG tiles | Paving and trackside surfaces | CC0; pinned commit |
| Poly Haven stone | Rock faces, cliffs and retaining walls | CC0; pinned commit |
| ambientCG concrete | Pit, paddock and building surfaces | CC0; pinned commit |
| ambientCG plastic and fabric | Cockpit trim and upholstery | CC0; pinned commits |
| ambientCG wood | Paddock and roadside structures | CC0; pinned commit |
| Poly Haven HDRIs | Outdoor and studio lighting references | CC0; pinned commits |
| Spectral GT RS | One detailed showcase sports car model | CC0-1.0; pinned commit |
| Speed Dreams data | Engine-compatible baseline cars, tracks and data | Upstream project data; pinned separately |

The Android runtime catalogue selects exactly 200 CC0 material variants: 23 asphalt, 18 painted-metal, 30 tile, 29 terrain, 20 stone, 20 concrete, 20 plastic, 20 fabric and 20 wood. It stages the 2K diffuse maps plus source-available companion channels (200 normal, 199 roughness, 97 AO, 19 metalness and 49 packed ARM maps), with SHA-256 records. The live SSG track loader selects the 200 diffuse maps; the additional channels are packaged but not yet consumed by a PBR renderer. HDRIs remain look-development sources rather than active runtime lighting. See [ASSET_CATALOG_200.md](../docs/ASSET_CATALOG_200.md) for the audited inventory and limitations.

The visual source libraries collectively target a multi-gigabyte checkout. They are pinned as Git submodules rather than copied into the top-level Git history, so a normal clone remains small.

## Clone the full content branch

Clone with submodules to fetch the large image and model repositories:

    git clone --branch visuals/photoreal-expansion --recurse-submodules https://github.com/worstpossibleuserlol/Speed-Dreams-Android.git
    cd Speed-Dreams-Android

All submodule revisions are immutable gitlink pins. The checkout is reproducible at those revisions.

## Official car and track packages

The official Speed Dreams asset catalog contains separately licensed community packages. The importer in tools/import_speed_dreams_content.py reads that catalog and accepts only entries with an explicitly recognized free license, HTTPS download URL, declared size and SHA-256 digest.

Create a reviewed manifest without downloading archives:

    python3 tools/import_speed_dreams_content.py --kind all

Download and verify the selected archives:

    python3 tools/import_speed_dreams_content.py --kind all --download

Or select only cars or tracks:

    python3 tools/import_speed_dreams_content.py --kind cars --download
    python3 tools/import_speed_dreams_content.py --kind tracks --download

Archives are kept as verified downloads and are not extracted automatically. They are not committed into the repository automatically; this avoids creating an enormous binary Git history. The generated manifest records names, authors, licenses, SHA-256 hashes, sizes and download URLs. Ambiguous license labels are rejected.

## Asset integration status

The source content is now pinned and fetchable. It is not all assigned to game materials or converted to Speed Dreams formats yet.

The Spectral GT RS GLB needs a vehicle definition, calibrated mass / centre of gravity, wheel and suspension setup, collision data and an import test. The official car packs need per-car compatibility checks. Material maps need runtime conversion, UV/material assignments and renderer integration. HDRIs need an Android-compatible environment-lighting path.

Do not treat a downloaded car model as a complete drivable vehicle until its model, physics setup, collision and in-game rendering have been verified.
