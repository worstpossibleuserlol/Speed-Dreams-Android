#!/usr/bin/env python3
"""Download the pinned 2K CC0 material maps used by the Android build."""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
import subprocess
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path, PurePosixPath
from typing import Any

SOURCES = {
    "ambientcg-asphalt": ("zuujis-cc0/ambientcg-materials-asphalt", "0b3aaed053f6d3e0f4cdd450841546e9e6c470a7"),
    "polyhaven-ground-terrain": ("zuujis-cc0/polyhaven-textures-ground-and-terrain-4", "3adff909ed25335d6e8eaa455e9221ff6519a91e"),
    "ambientcg-painted-metal": ("zuujis-cc0/ambientcg-materials-painted-metal", "ad9485911accd969cb11a7dbc67251cdef08aab5"),
    "ambientcg-tiles": ("zuujis-cc0/ambientcg-materials-tiles", "8ac423b0bf6f54b3388a7314d86f29fbf42346ea"),
    "polyhaven-stone": ("zuujis-cc0/polyhaven-textures-stone-4", "76baa16421e3102fbd8a4c0009d9a569205a81f9"),
    "ambientcg-concrete": ("zuujis-cc0/ambientcg-materials-concrete", "d1ceaaa85373c38fa812616db114e285edd8365a"),
    "ambientcg-plastic": ("zuujis-cc0/ambientcg-materials-plastic", "8ac6c87f154ba9428b1d4deaa81bd7354a197ad5"),
    "ambientcg-fabric": ("zuujis-cc0/ambientcg-materials-fabric", "e4c532a86293402c73d0af8a5152fa03bba8c745"),
    "ambientcg-wood": ("zuujis-cc0/ambientcg-materials-wood", "570ac46375400284215a535b863f34044aa6acde"),
}
EXPECTED = {
    "asphalt": 23,
    "metal": 18,
    "tiles": 30,
    "terrain": 29,
    "stone": 20,
    "concrete": 20,
    "plastic": 20,
    "fabric": 20,
    "wood": 20,
}
MAX_BYTES = 25 * 1024 * 1024
USER_AGENT = "SpeedDreamsAndroidAssetBuilder/1.0"


def load_manifest(path: Path) -> list[dict[str, Any]]:
    rows: list[dict[str, Any]] = []
    counts = {key: 0 for key in EXPECTED}
    seen: set[str] = set()
    for number, raw in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        line = raw.strip()
        if not line or line.startswith("#"):
            continue
        fields = [field.strip() for field in line.split("|")]
        if len(fields) != 4:
            raise ValueError(f"{path}:{number}: expected four fields")
        category, vendor, material, map_path = fields
        if category not in EXPECTED or vendor not in SOURCES:
            raise ValueError(f"{path}:{number}: unknown category or source")
        parts = [material, *PurePosixPath(map_path).parts]
        if any(part in ("", ".", "..") for part in parts) or PurePosixPath(map_path).is_absolute():
            raise ValueError(f"{path}:{number}: unsafe material path")
        if not map_path.lower().endswith(".jpg"):
            raise ValueError(f"{path}:{number}: expected a JPEG diffuse map")
        target = f"sd-enhanced/{vendor}/{material}/{map_path}"
        if target in seen:
            raise ValueError(f"{path}:{number}: duplicate target {target}")
        seen.add(target)
        counts[category] += 1
        repository, revision = SOURCES[vendor]
        rows.append({
            "category": category,
            "vendor": vendor,
            "material": material,
            "map_path": map_path,
            "target": target,
            "repository": repository,
            "revision": revision,
        })
    if counts != EXPECTED or len(rows) != 200:
        raise ValueError(f"material count mismatch: {counts}; expected {EXPECTED} and 200 total")
    return rows


def discover_companion_maps(rows: list[dict[str, Any]], source_root: Path) -> None:
    """Resolve PBR maps from the exact pinned local submodule checkouts.

    This intentionally avoids GitHub's unauthenticated tree API: CI runners
    can exhaust its shared rate limit even though the pinned source checkouts
    are already available as Git submodules.
    """
    source_root = source_root.resolve()
    if not source_root.is_dir():
        raise RuntimeError(f"Material source root is missing: {source_root}")

    checked_revisions: dict[str, Path] = {}
    for vendor, (repository, revision) in SOURCES.items():
        source_dir = source_root / vendor
        if not source_dir.is_dir():
            raise RuntimeError(
                f"Pinned material submodule is missing: {source_dir}. "
                "Initialize the assets/vendor material submodules before building."
            )
        try:
            actual = subprocess.check_output(
                ["git", "-C", str(source_dir), "rev-parse", "HEAD"],
                text=True,
                stderr=subprocess.STDOUT,
            ).strip()
        except (OSError, subprocess.CalledProcessError) as error:
            raise RuntimeError(f"Cannot verify pinned source repository {repository}: {error}") from error
        if actual != revision:
            raise RuntimeError(
                f"Wrong {vendor} revision: {actual}; expected pinned commit {revision}"
            )
        checked_revisions[vendor] = source_dir.resolve()

    for row in rows:
        vendor = str(row["vendor"])
        material = str(row["material"])
        source_dir = checked_revisions[vendor]
        diffuse_path = f"{material}/{row['map_path']}"
        diffuse_file = (source_dir / diffuse_path).resolve()
        if source_dir not in diffuse_file.parents or not diffuse_file.is_file():
            raise RuntimeError(f"pinned diffuse map is missing: {vendor}/{diffuse_path}")

        candidates: dict[str, str] = {"diffuse": diffuse_path}
        if vendor.startswith("ambientcg-"):
            base = diffuse_path.removesuffix("_Color.jpg")
            candidates.update({
                "normal": base + "_NormalGL.jpg",
                "roughness": base + "_Roughness.jpg",
                "ambient_occlusion": base + "_AmbientOcclusion.jpg",
                "metalness": base + "_Metalness.jpg",
            })
        else:
            base = diffuse_path.removesuffix("_diff_2k.jpg")
            candidates.update({
                "normal": base + "_nor_gl_2k.jpg",
                "roughness": base + "_rough_2k.jpg",
                "ambient_occlusion": base + "_ao_2k.jpg",
                "packed_arm": base + "_arm_2k.jpg",
            })

        row["maps"] = {
            channel: path
            for channel, path in candidates.items()
            if (source_dir / path).is_file()
        }
        if "normal" not in row["maps"]:
            raise RuntimeError(
                f"selected 2K material has no GL normal map: {vendor}/{material}"
            )


def download_map(
    row: dict[str, Any],
    channel: str,
    source_path: str,
    source_root: Path,
    output: Path,
) -> dict[str, Any]:
    source_dir = (source_root / str(row["vendor"])).resolve()
    source_file = (source_dir / source_path).resolve()
    if source_dir not in source_file.parents or not source_file.is_file():
        raise RuntimeError(f"material source file is missing or unsafe: {source_file}")

    relative_path = PurePosixPath(source_path)
    destination = output.joinpath(
        "sd-enhanced",
        str(row["vendor"]),
        str(row["material"]),
        *relative_path.parts,
    )
    destination.parent.mkdir(parents=True, exist_ok=True)

    data = source_file.read_bytes()
    if len(data) > MAX_BYTES:
        raise ValueError(f"map exceeds {MAX_BYTES} bytes: {source_file}")
    if len(data) < 1024 or not data.startswith(b"\xff\xd8\xff"):
        raise ValueError(f"source is not a valid JPEG map: {source_file}")

    digest = hashlib.sha256(data).hexdigest()
    temporary = destination.with_suffix(destination.suffix + ".part")
    temporary.write_bytes(data)
    temporary.replace(destination)
    url = (
        f"https://raw.githubusercontent.com/{row['repository']}/"
        f"{row['revision']}/{source_path}"
    )
    return {
        "channel": channel,
        "source_path": source_path,
        "target": destination.relative_to(output).as_posix(),
        "url": url,
        "bytes": len(data),
        "sha256": digest,
    }


def fetch_one(row: dict[str, Any], source_root: Path, output: Path) -> dict[str, Any]:
    downloaded: dict[str, dict[str, Any]] = {}
    for channel, source_path in row["maps"].items():
        downloaded[channel] = download_map(
            row, channel, source_path, source_root, output
        )
    result = dict(row)
    result["downloaded_maps"] = downloaded
    result["bytes"] = sum(int(item["bytes"]) for item in downloaded.values())
    result["sha256"] = downloaded["diffuse"]["sha256"]
    return result


def verify_staged_maps(results: list[dict[str, Any]], output: Path) -> tuple[int, int]:
    """Verify every staged map is at its manifest path and matches its SHA-256."""
    output_root = output.resolve()
    checked_maps = 0
    checked_bytes = 0

    for material in results:
        downloaded = material.get("downloaded_maps", {})
        diffuse = downloaded.get("diffuse")
        if not diffuse:
            raise RuntimeError(f"material has no staged diffuse map: {material.get('material')}")

        if str(material.get("target")) != str(diffuse.get("target")):
            raise RuntimeError(
                f"diffuse target mismatch for {material.get('material')}: "
                f"{material.get('target')} != {diffuse.get('target')}"
            )

        if "normal" not in downloaded:
            raise RuntimeError(f"material has no staged GL normal map: {material.get('material')}")

        for channel, detail in downloaded.items():
            relative = PurePosixPath(str(detail["target"]))
            staged_file = output_root.joinpath(*relative.parts).resolve()
            if output_root not in staged_file.parents or not staged_file.is_file():
                raise RuntimeError(
                    f"staged {channel} map is missing or outside the output root: {detail['target']}"
                )

            data = staged_file.read_bytes()
            digest = hashlib.sha256(data).hexdigest()
            if len(data) != int(detail["bytes"]) or digest != str(detail["sha256"]):
                raise RuntimeError(
                    f"staged {channel} map failed size/SHA-256 verification: {detail['target']}"
                )
            checked_maps += 1
            checked_bytes += len(data)

    return checked_maps, checked_bytes


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--manifest", type=Path, default=Path(__file__).with_name("texture-materials.txt"))
    parser.add_argument("--output", type=Path)
    parser.add_argument("--validate-only", action="store_true")
    parser.add_argument("--validate-source-maps", action="store_true")
    parser.add_argument(
        "--source-root",
        type=Path,
        default=Path(__file__).resolve().parents[1] / "assets" / "vendor",
        help="Root containing the pinned material submodules (default: assets/vendor)",
    )
    args = parser.parse_args()

    rows = load_manifest(args.manifest)
    print(f"Validated exactly {len(rows)} pinned CC0 material entries.")
    if args.validate_only:
        return 0

    if args.validate_source_maps:
        discover_companion_maps(rows, args.source_root)
        channel_counts: dict[str, int] = {}
        total_maps = 0
        for row in rows:
            for channel in row["maps"]:
                channel_counts[channel] = channel_counts.get(channel, 0) + 1
                total_maps += 1
        print(f"Verified {total_maps} source map paths for {len(rows)} materials: {channel_counts}")
        return 0

    if args.output is None:
        parser.error("--output is required unless --validate-only or --validate-source-maps is used")

    print("Resolving and validating PBR channels from pinned local source repositories…")
    discover_companion_maps(rows, args.source_root)
    args.output.mkdir(parents=True, exist_ok=True)

    results: list[dict[str, Any]] = []
    failures: list[str] = []
    with ThreadPoolExecutor(max_workers=8) as pool:
        futures = {pool.submit(fetch_one, row, args.source_root, args.output): row for row in rows}
        for future in as_completed(futures):
            try:
                result = future.result()
                results.append(result)
                map_count = len(result["downloaded_maps"])
                print(f"downloaded {len(results)}/{len(rows)} materials ({map_count} maps): {result['material']}")
            except Exception as error:
                failures.append(str(error))
    if failures:
        for failure in failures:
            print(f"ERROR: {failure}", file=sys.stderr)
        return 1

    results.sort(key=lambda item: str(item["target"]))
    verified_maps, verified_bytes = verify_staged_maps(results, args.output)
    print(
        f"Verified {verified_maps} staged 2K maps "
        f"({verified_bytes / (1024 * 1024):.1f} MiB) at their manifest paths."
    )
    checksums = []
    total_maps = 0
    total_bytes = 0
    channel_counts: dict[str, int] = {}
    for item in results:
        for channel, detail in item["downloaded_maps"].items():
            checksums.append(f"{detail['sha256']}  {detail['target']}")
            total_maps += 1
            total_bytes += int(detail["bytes"])
            channel_counts[channel] = channel_counts.get(channel, 0) + 1

    enhanced_root = args.output / "sd-enhanced"
    enhanced_root.mkdir(parents=True, exist_ok=True)
    (enhanced_root / "SHA256SUMS").write_text(
        "\n".join(sorted(checksums)) + "\n",
        encoding="utf-8",
    )
    (enhanced_root / "MANIFEST.json").write_text(
        json.dumps({
            "schema_version": 2,
            "license": "CC0-1.0",
            "count": len(results),
            "map_count": total_maps,
            "total_bytes": total_bytes,
            "channel_counts": channel_counts,
            "materials": results,
        }, indent=2) + "\n",
        encoding="utf-8",
    )
    print(
        f"Downloaded {len(results)} CC0 materials and {total_maps} verified 2K maps "
        f"({total_bytes / (1024 * 1024):.1f} MiB)."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
