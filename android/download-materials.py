#!/usr/bin/env python3
"""Download the exact pinned 2K CC0 diffuse maps listed in texture-materials.txt."""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
import time
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path, PurePosixPath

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


def load_manifest(path: Path) -> list[dict[str, str]]:
    rows: list[dict[str, str]] = []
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
        repo, revision = SOURCES[vendor]
        rows.append({
            "category": category,
            "vendor": vendor,
            "material": material,
            "map_path": map_path,
            "target": target,
            "repository": repo,
            "revision": revision,
        })
    if counts != EXPECTED or len(rows) != 200:
        raise ValueError(f"material count mismatch: {counts}; expected {EXPECTED} and 200 total")
    return rows


def fetch_one(row: dict[str, str], output: Path) -> dict[str, object]:
    url = (
        f"https://raw.githubusercontent.com/{row['repository']}/"
        f"{row['revision']}/{row['material']}/{row['map_path']}"
    )
    destination = output.joinpath(*PurePosixPath(row["target"]).parts)
    destination.parent.mkdir(parents=True, exist_ok=True)
    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    last_error: Exception | None = None
    for attempt in range(4):
        try:
            with urllib.request.urlopen(request, timeout=60) as response:
                data = response.read(MAX_BYTES + 1)
            if len(data) > MAX_BYTES:
                raise ValueError(f"map exceeds {MAX_BYTES} bytes: {url}")
            if len(data) < 1024 or not data.startswith(b"\xff\xd8\xff"):
                raise ValueError(f"download is not a valid JPEG diffuse map: {url}")
            digest = hashlib.sha256(data).hexdigest()
            temporary = destination.with_suffix(destination.suffix + ".part")
            temporary.write_bytes(data)
            temporary.replace(destination)
            return {
                **row,
                "url": url,
                "bytes": len(data),
                "sha256": digest,
            }
        except (urllib.error.URLError, TimeoutError, OSError) as error:
            last_error = error
            if attempt == 3:
                break
            time.sleep(2 ** attempt)
    raise RuntimeError(f"failed to download {url}: {last_error}")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--manifest", type=Path, default=Path(__file__).with_name("texture-materials.txt"))
    parser.add_argument("--output", type=Path)
    parser.add_argument("--validate-only", action="store_true")
    args = parser.parse_args()

    rows = load_manifest(args.manifest)
    print(f"Validated exactly {len(rows)} pinned CC0 material entries.")
    if args.validate_only:
        return 0
    if args.output is None:
        parser.error("--output is required unless --validate-only is used")

    args.output.mkdir(parents=True, exist_ok=True)
    results: list[dict[str, object]] = []
    failures: list[str] = []
    with ThreadPoolExecutor(max_workers=8) as pool:
        futures = {pool.submit(fetch_one, row, args.output): row for row in rows}
        for future in as_completed(futures):
            try:
                result = future.result()
                results.append(result)
                print(f"downloaded {len(results)}/{len(rows)}: {result['target']}")
            except Exception as error:
                failures.append(str(error))
    if failures:
        for failure in failures:
            print(f"ERROR: {failure}", file=sys.stderr)
        return 1

    results.sort(key=lambda item: str(item["target"]))
    checksums = [
        f"{item['sha256']}  {item['target']}"
        for item in results
    ]
    (args.output / "sd-enhanced" / "SHA256SUMS").write_text(
        "\n".join(checksums) + "\n", encoding="utf-8"
    )
    (args.output / "sd-enhanced" / "MANIFEST.json").write_text(
        json.dumps({
            "license": "CC0-1.0",
            "count": len(results),
            "materials": results,
        }, indent=2) + "\n",
        encoding="utf-8",
    )
    print(f"Downloaded and SHA-256 verified {len(results)} CC0 2K diffuse maps.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
