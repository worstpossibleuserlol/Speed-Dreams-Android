#!/usr/bin/env python3
"""Stage pinned, openly licensed humanoid assets into the Android APK assets tree.

The source models are Quaternius Universal Base Characters (CC0-1.0). Three.js
r128 is included under its MIT license for the local, offline WebView preview.
Every downloaded file is verified against its pinned Git object SHA-1 before use.
"""
from __future__ import annotations

import argparse
import copy
import hashlib
import json
import pathlib
import urllib.request


ROOT = pathlib.Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "android/app/src/main/assets"
CHARACTER_COMMIT = "e56c521f6e2d27908ec33b7175ea04215fe3a03c"
THREE_COMMIT = "d4aa9e00ea29808534a3e082f602c544e5f2419c"

CHARACTER_BASE = (
    "https://raw.githubusercontent.com/olccamy/CanvasPro/"
    + CHARACTER_COMMIT
    + "/assets/characters/quaternius/universal-base/"
)
THREE_BASE = (
    "https://raw.githubusercontent.com/mrdoob/three.js/"
    + THREE_COMMIT
    + "/"
)

# Git blob SHA-1, not a raw-file checksum. This makes the pin verifiable using
# the same content-addressing scheme as the source repositories.
MODELS = {
    "male": {
        "gltf": ("Superhero_Male_FullBody.gltf", "7e4b5b57dca66cced9127b25a6f111a0919da00a"),
        "bin": ("Superhero_Male_FullBody.bin", "54309de6c6ccad823a8ced11056f4013b197b1c6"),
        "textures": [
            ("T_Hair_1_BaseColor.png", "c398ca7d10a12d0a1c3fb19d459280bde868594b"),
            ("T_Eye_Brown.png", "0d037febc2789c86fdb40d7ccd4c0a1d0591cfbe"),
            ("T_Superhero_Male_Dark.png", "6391f45275f6c904edbde5daa500bab26b103366"),
        ],
    },
    "female": {
        "gltf": ("Superhero_Female_FullBody.gltf", "804aa3d3bbbd1977d31ec25c7dbf9a00705be49d"),
        "bin": ("Superhero_Female_FullBody.bin", "6e6507c85a4993e97d31f187b4d0715af300400d"),
        "textures": [
            ("T_Hair_2_BaseColor.png", "bda8d959b61fc57184bfc287ce2e62143c6faff6"),
            ("T_Eye_Brown.png", "0d037febc2789c86fdb40d7ccd4c0a1d0591cfbe"),
            ("T_Superhero_Female_Dark_BaseColor.png", "06d49a50a69873d30f687f59e74e94d34e69ad9a"),
        ],
    },
}

THREE_FILES = {
    "js/three.min.js": (
        "build/three.min.js",
        "b14f47c0908bab15e890b468d53bb07db0be3a18",
    ),
    "js/GLTFLoader.js": (
        "examples/js/loaders/GLTFLoader.js",
        "cfa518ede1b0893f1da14347d78fcd19355f3686",
    ),
    "js/SkeletonUtils.js": (
        "examples/js/utils/SkeletonUtils.js",
        "dc877292a2f11a760c9ec0c6b8cd7bcf86ef08d7",
    ),
    "js/THREE-LICENSE.txt": (
        "LICENSE",
        "5303437e406ed22d8cb0b4c12398870792a25878",
    ),
}


def git_blob_sha1(data: bytes) -> str:
    header = b"blob " + str(len(data)).encode("ascii") + b"\0"
    return hashlib.sha1(header + data).hexdigest()


def fetch_pinned(url: str, expected_sha: str) -> bytes:
    request = urllib.request.Request(
        url,
        headers={"User-Agent": "Speed-Dreams-Android/character-assets"},
    )
    with urllib.request.urlopen(request, timeout=90) as response:
        data = response.read()
    actual_sha = git_blob_sha1(data)
    if actual_sha != expected_sha:
        raise RuntimeError(
            f"Pinned asset hash mismatch for {url}: expected {expected_sha}, got {actual_sha}"
        )
    return data


def sanitize_character_gltf(source: bytes, gender: str) -> bytes:
    """Drop unused normal/roughness maps while retaining mesh, rig and albedo UVs."""
    model = json.loads(source.decode("utf-8"))
    if model.get("asset", {}).get("version") != "2.0":
        raise ValueError(f"{gender} character is not glTF 2.0")

    images = model.get("images", [])
    textures = model.get("textures", [])
    materials = model.get("materials", [])
    used_texture_indices = []
    for material in materials:
        material.pop("normalTexture", None)
        material.pop("occlusionTexture", None)
        material.pop("emissiveTexture", None)
        pbr = material.get("pbrMetallicRoughness", {})
        pbr.pop("metallicRoughnessTexture", None)
        base = pbr.get("baseColorTexture")
        if base:
            old_index = int(base["index"])
            if old_index not in used_texture_indices:
                used_texture_indices.append(old_index)

    if not used_texture_indices:
        raise ValueError(f"{gender} character has no base-colour textures")

    used_image_indices = []
    for old_texture_index in used_texture_indices:
        source_index = int(textures[old_texture_index]["source"])
        if source_index not in used_image_indices:
            used_image_indices.append(source_index)

    image_remap = {old: new for new, old in enumerate(used_image_indices)}
    texture_remap = {
        old: new for new, old in enumerate(used_texture_indices)
    }

    model["images"] = [copy.deepcopy(images[index]) for index in used_image_indices]
    model["textures"] = []
    for old_index in used_texture_indices:
        texture = copy.deepcopy(textures[old_index])
        texture["source"] = image_remap[int(texture["source"])]
        model["textures"].append(texture)

    for material in materials:
        base = material.get("pbrMetallicRoughness", {}).get("baseColorTexture")
        if base:
            base["index"] = texture_remap[int(base["index"])]

    model.setdefault("asset", {}).setdefault("extras", {}).update({
        "originalAuthor": "Quaternius",
        "originalPack": "Universal Base Characters",
        "license": "CC0-1.0",
        "source": "https://quaternius.com/packs/universalbasecharacters.html",
    })
    return (json.dumps(model, separators=(",", ":")) + "\n").encode("utf-8")


def stage_character_assets(output_dir: pathlib.Path, fetcher=fetch_pinned) -> list[pathlib.Path]:
    output_dir = output_dir.resolve()
    written = []

    def fetch_character(filename: str, expected_sha: str) -> bytes:
        return fetcher(CHARACTER_BASE + filename, expected_sha)

    for gender, spec in MODELS.items():
        target = output_dir / "characters" / gender
        target.mkdir(parents=True, exist_ok=True)

        gltf_name, gltf_sha = spec["gltf"]
        original_gltf = fetch_character(gltf_name, gltf_sha)
        for filename, expected_sha in [spec["bin"], *spec["textures"]]:
            data = fetch_character(filename, expected_sha)
            destination = target / filename
            destination.write_bytes(data)
            written.append(destination)

        gltf_destination = target / gltf_name
        gltf_destination.write_bytes(sanitize_character_gltf(original_gltf, gender))
        written.append(gltf_destination)

    js_dir = output_dir / "js"
    js_dir.mkdir(parents=True, exist_ok=True)
    for destination_relative, (source_relative, expected_sha) in THREE_FILES.items():
        destination = output_dir / destination_relative
        destination.parent.mkdir(parents=True, exist_ok=True)
        data = fetcher(THREE_BASE + source_relative, expected_sha)
        destination.write_bytes(data)
        written.append(destination)

    credits = output_dir / "characters" / "ASSET_CREDITS.md"
    credits.parent.mkdir(parents=True, exist_ok=True)
    credits.write_text(
        "# Third-party character and preview assets\n\n"
        "## Quaternius Universal Base Characters\n"
        "- Author: Quaternius\n"
        "- Source: https://quaternius.com/packs/universalbasecharacters.html\n"
        "- License: CC0 1.0 Universal (public-domain dedication).\n"
        "- Included: male and female rigged glTF base models, geometry buffers and base-colour textures.\n"
        "- The source glTF material lists are reduced to the base-colour maps used by this preview; "
        "the geometry, UV coordinates and skeleton are retained.\n\n"
        "## Three.js\n"
        "- Source: https://github.com/mrdoob/three.js/tree/r128\n"
        "- License: MIT. See ../js/THREE-LICENSE.txt.\n",
        encoding="utf-8",
    )
    written.append(credits)
    return written


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output-dir", type=pathlib.Path, default=OUTPUT)
    args = parser.parse_args()
    written = stage_character_assets(args.output_dir)
    total = sum(path.stat().st_size for path in written if path.is_file())
    print(f"Staged {len(written)} character-preview assets ({total:,} bytes).")


if __name__ == "__main__":
    main()
