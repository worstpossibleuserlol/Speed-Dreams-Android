#!/usr/bin/env python3
"""Download curated, native-resolution Poly Haven CC0 PBR assets.

The importer records the provider's file MD5 and computes a local SHA-256.
It never upscales sources, follows only HTTPS links from the official CDN, and
keeps 8K/16K masters outside the normal Android APK by default.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import sys
import time
from pathlib import Path, PurePosixPath
from urllib.error import HTTPError, URLError
from urllib.parse import urlparse
from urllib.request import Request, urlopen

API_BASE = "https://api.polyhaven.com"
API_HOST = "api.polyhaven.com"
CDN_HOST = "dl.polyhaven.org"
USER_AGENT = (
    "SpeedDreamsAndroid-HighResImporter/1.0 "
    "(https://github.com/worstpossibleuserlol/Speed-Dreams-Android; "
    "offline CC0 PBR asset builder)"
)
RESOLUTION_ORDER = ("24k", "16k", "8k", "4k", "2k", "1k")
RESOLUTION_PIXELS = {
    "1k": 1024,
    "2k": 2048,
    "4k": 4096,
    "8k": 8192,
    "16k": 16384,
    "24k": 24576,
}
MAX_METADATA_BYTES = 64 * 1024 * 1024
MAX_FILE_BYTES = 2 * 1024 * 1024 * 1024
CHUNK_SIZE = 1024 * 1024
MD5_RE = re.compile(r"^[0-9a-f]{32}$")
SAFE_ID = re.compile(r"^[a-z0-9][a-z0-9_-]{0,63}$")


class AssetImportError(ValueError):
    """Raised for invalid provider metadata or unsafe downloads."""


def safe_https_url(value: object, allowed_host: str, label: str) -> str:
    if not isinstance(value, str):
        raise AssetImportError(f"{label}: URL is missing")
    parsed = urlparse(value)
    if parsed.scheme != "https" or parsed.hostname != allowed_host:
        raise AssetImportError(
            f"{label}: expected HTTPS URL on {allowed_host}, got {value!r}"
        )
    if parsed.username or parsed.password or parsed.port:
        raise AssetImportError(f"{label}: URL contains unexpected authority data")
    return value


def read_json_url(url: str, allowed_host: str, timeout: int = 60) -> dict:
    safe_https_url(url, allowed_host, "metadata")
    request = Request(
        url,
        headers={
            "User-Agent": USER_AGENT,
            "Accept": "application/json",
        },
    )
    try:
        with urlopen(request, timeout=timeout) as response:
            final_url = urlparse(response.geturl())
            if final_url.scheme != "https" or final_url.hostname != allowed_host:
                raise AssetImportError("metadata redirected outside its approved host")
            payload = response.read(MAX_METADATA_BYTES + 1)
    except (HTTPError, URLError, TimeoutError) as exc:
        raise AssetImportError(f"metadata request failed: {exc}") from exc
    if len(payload) > MAX_METADATA_BYTES:
        raise AssetImportError("metadata response exceeds the 64 MiB limit")
    try:
        value = json.loads(payload.decode("utf-8"))
    except (UnicodeDecodeError, json.JSONDecodeError) as exc:
        raise AssetImportError(f"metadata response is not valid UTF-8 JSON: {exc}") from exc
    if not isinstance(value, dict):
        raise AssetImportError("metadata response must be a JSON object")
    return value


def _resolution_candidates(requested: str, max_resolution: object) -> list[str]:
    if requested not in RESOLUTION_PIXELS:
        raise AssetImportError(f"unsupported requested resolution: {requested}")
    if (
        not isinstance(max_resolution, list)
        or len(max_resolution) < 2
        or not all(isinstance(x, (int, float)) for x in max_resolution[:2])
    ):
        raise AssetImportError("asset is missing valid native max_resolution metadata")
    native_max = max(int(max_resolution[0]), int(max_resolution[1]))
    requested_index = RESOLUTION_ORDER.index(requested)
    candidates = []
    for tier in RESOLUTION_ORDER[requested_index:]:
        if RESOLUTION_PIXELS[tier] <= native_max:
            candidates.append(tier)
    if not candidates:
        raise AssetImportError(
            f"asset native maximum {native_max}px is below requested tier {requested}"
        )
    return candidates


def _file_variant(tree: dict, channel_names: tuple[str, ...], tiers: list[str],
                  format_names: tuple[str, ...]) -> tuple[str, dict] | None:
    for channel in channel_names:
        channel_tree = tree.get(channel)
        if not isinstance(channel_tree, dict):
            continue
        for tier in tiers:
            tier_tree = channel_tree.get(tier)
            if not isinstance(tier_tree, dict):
                continue
            for format_name in format_names:
                candidate = tier_tree.get(format_name)
                if isinstance(candidate, dict):
                    return f"{channel}/{tier}/{format_name}", candidate
    return None


def resolve_texture_files(info: dict, files: dict, requested: str) -> dict:
    tiers = _resolution_candidates(requested, info.get("max_resolution"))
    selected = {}
    channel_specs = {
        "diffuse": (("Diffuse", "diffuse"), ("jpg", "png")),
        "normal_gl": (("nor_gl", "NormalGL", "normal_gl"), ("jpg", "png")),
        "roughness": (("Rough", "rough"), ("jpg", "png")),
        "ambient_occlusion": (("AO", "ao"), ("jpg", "png")),
        "packed_arm": (("arm", "ARM"), ("jpg", "png")),
        "displacement": (("Displacement", "displacement"), ("jpg", "png")),
        "rough_ao": (("rough_ao", "RoughAO", "roughAO"), ("jpg", "png")),
    }
    for channel, (names, formats) in channel_specs.items():
        found = _file_variant(files, names, tiers, formats)
        if not found:
            continue
        file_key, metadata = found
        selected[channel] = _validate_file_metadata(
            metadata, f"{info.get('name', 'asset')}:{channel}"
        )
        selected[channel]["provider_channel"] = file_key.split("/")[0]
        selected[channel]["resolution"] = file_key.split("/")[1]
    if "diffuse" not in selected:
        raise AssetImportError(f"{info.get('name', 'asset')}: no native diffuse JPG/PNG")
    if "normal_gl" not in selected:
        raise AssetImportError(f"{info.get('name', 'asset')}: no OpenGL normal map")
    if "roughness" not in selected and "rough_ao" not in selected:
        raise AssetImportError(f"{info.get('name', 'asset')}: no roughness map")
    actual = selected["diffuse"]["resolution"]
    for channel in selected.values():
        if channel["resolution"] != actual:
            raise AssetImportError("PBR channels resolved to mismatched texture tiers")
    return selected


def resolve_hdri_files(files: dict, requested: str, info: dict) -> dict:
    tiers = _resolution_candidates(requested, info.get("max_resolution"))
    found = _file_variant(files, ("hdri", "HDRI"), tiers, ("hdr", "exr"))
    if not found:
        raise AssetImportError(f"{info.get('name', 'HDRI')}: no HDR/EXR environment map")
    key, metadata = found
    result = _validate_file_metadata(metadata, str(info.get("name", "HDRI")))
    result["resolution"] = key.split("/")[1]
    result["provider_channel"] = "hdri"
    result["format"] = key.split("/")[2]
    return {"environment": result}


def _validate_file_metadata(meta: object, label: str) -> dict:
    if not isinstance(meta, dict):
        raise AssetImportError(f"{label}: file metadata must be an object")
    url = safe_https_url(meta.get("url"), CDN_HOST, label)
    digest = str(meta.get("md5", "")).casefold()
    if not MD5_RE.fullmatch(digest):
        raise AssetImportError(f"{label}: provider MD5 is missing or invalid")
    try:
        size = int(meta.get("size"))
    except (TypeError, ValueError) as exc:
        raise AssetImportError(f"{label}: invalid file size") from exc
    if size <= 0 or size > MAX_FILE_BYTES:
        raise AssetImportError(f"{label}: file size is outside the 2 GiB safety limit")
    return {"url": url, "md5": digest, "size_bytes": size}


def resolve_asset(selection: dict, info: dict, files: dict) -> dict:
    asset_id = selection.get("id")
    if not isinstance(asset_id, str) or not SAFE_ID.fullmatch(asset_id):
        raise AssetImportError(f"unsafe asset id: {asset_id!r}")
    if not isinstance(info, dict) or not isinstance(files, dict):
        raise AssetImportError(f"{asset_id}: info/files response must be objects")
    if info.get("type") == 1 or selection.get("type") == "textures":
        channels = resolve_texture_files(
            info, files, str(selection.get("resolution", "8k"))
        )
        asset_type = "texture"
    elif info.get("type") == 0 or selection.get("type") == "hdris":
        channels = resolve_hdri_files(
            files, str(selection.get("resolution", "8k")), info
        )
        asset_type = "hdri"
    else:
        raise AssetImportError(f"{asset_id}: unsupported asset type")
    return {
        "id": asset_id,
        "name": str(info.get("name", asset_id)),
        "type": asset_type,
        "role": str(selection.get("role", "")),
        "license": "CC0-1.0",
        "source": f"https://polyhaven.com/a/{asset_id}",
        "metadata_url": f"{API_BASE}/info/{asset_id}",
        "files_url": f"{API_BASE}/files/{asset_id}",
        "files_hash": str(info.get("files_hash", "")),
        "max_resolution": info.get("max_resolution"),
        "dimensions_mm": info.get("dimensions"),
        "category": str(info.get("category", "")),
        "authors": info.get("authors", {}),
        "description": str(info.get("description", "")),
        "channels": channels,
    }


def download_one(meta: dict, target: Path, timeout: int = 180) -> dict:
    target.parent.mkdir(parents=True, exist_ok=True)
    expected_size = meta["size_bytes"]
    expected_md5 = meta["md5"]
    if target.is_file() and target.stat().st_size == expected_size:
        md5 = hashlib.md5()
        sha = hashlib.sha256()
        with target.open("rb") as stream:
            for chunk in iter(lambda: stream.read(CHUNK_SIZE), b""):
                md5.update(chunk)
                sha.update(chunk)
        if md5.hexdigest() == expected_md5:
            return {
                "path": target.as_posix(),
                "size_bytes": expected_size,
                "md5": expected_md5,
                "sha256": sha.hexdigest(),
                "resumed": False,
            }
        target.unlink()

    part = target.with_suffix(target.suffix + ".part")
    offset = part.stat().st_size if part.exists() else 0
    if offset >= expected_size:
        part.unlink()
        offset = 0

    headers = {"User-Agent": USER_AGENT}
    if offset:
        headers["Range"] = f"bytes={offset}-"
    request = Request(meta["url"], headers=headers)
    try:
        with urlopen(request, timeout=timeout) as response:
            final = urlparse(response.geturl())
            if final.scheme != "https" or final.hostname != CDN_HOST:
                raise AssetImportError("asset download redirected outside approved CDN")
            status = getattr(response, "status", response.getcode())
            append = offset > 0 and status == 206
            if offset > 0 and not append:
                offset = 0
            mode = "ab" if append else "wb"
            with part.open(mode) as stream:
                received = offset
                while True:
                    chunk = response.read(CHUNK_SIZE)
                    if not chunk:
                        break
                    received += len(chunk)
                    if received > expected_size:
                        raise AssetImportError("download exceeded provider-declared size")
                    stream.write(chunk)
                stream.flush()
                os.fsync(stream.fileno())
    except (HTTPError, URLError, TimeoutError) as exc:
        raise AssetImportError(f"download failed for {meta['url']}: {exc}") from exc

    if not part.is_file() or part.stat().st_size != expected_size:
        raise AssetImportError(
            f"download size mismatch: expected {expected_size}, "
            f"got {part.stat().st_size if part.exists() else 0}"
        )
    md5 = hashlib.md5()
    sha = hashlib.sha256()
    with part.open("rb") as stream:
        for chunk in iter(lambda: stream.read(CHUNK_SIZE), b""):
            md5.update(chunk)
            sha.update(chunk)
    if md5.hexdigest() != expected_md5:
        part.unlink(missing_ok=True)
        raise AssetImportError(f"provider MD5 verification failed for {target.name}")
    os.replace(part, target)
    return {
        "path": target.as_posix(),
        "size_bytes": expected_size,
        "md5": md5.hexdigest(),
        "sha256": sha.hexdigest(),
        "resumed": bool(offset),
    }


def build_manifest(selection_path: Path, output_dir: Path | None = None,
                   download: bool = False,
                   max_total_bytes: int = int(9.5 * 1024 * 1024 * 1024)) -> dict:
    try:
        selection = json.loads(selection_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise AssetImportError(f"cannot read selection manifest: {exc}") from exc
    if not isinstance(selection, dict) or not isinstance(selection.get("asset_selection"), list):
        raise AssetImportError("selection manifest needs an asset_selection array")

    results = []
    total_bytes = 0
    estimated_total_bytes = 0
    for entry in selection["asset_selection"]:
        if not isinstance(entry, dict):
            raise AssetImportError("asset selection entry must be an object")
        asset_id = entry.get("id")
        if not isinstance(asset_id, str) or not SAFE_ID.fullmatch(asset_id):
            raise AssetImportError(f"unsafe asset id: {asset_id!r}")
        info = read_json_url(f"{API_BASE}/info/{asset_id}", API_HOST)
        files = read_json_url(f"{API_BASE}/files/{asset_id}", API_HOST)
        asset = resolve_asset(entry, info, files)
        asset_bytes = sum(item["size_bytes"] for item in asset["channels"].values())
        estimated_total_bytes += asset_bytes
        if estimated_total_bytes > max_total_bytes:
            raise AssetImportError(
                f"selected source pack would exceed the {max_total_bytes:,}-byte safety limit"
            )
        asset["source_bytes"] = asset_bytes
        if download:
            if output_dir is None:
                raise AssetImportError("download mode requires an output directory")
            for channel, item in asset["channels"].items():
                extension = "hdr" if item.get("format") == "hdr" else (
                    "exr" if item.get("format") == "exr" else "jpg"
                )
                target = (
                    output_dir / asset["type"] / asset_id
                    / f"{channel}_{item['resolution']}.{extension}"
                )
                record = download_one(item, target)
                item.update(record)
                total_bytes += record["size_bytes"]
                print(
                    f"verified {asset_id}/{channel} "
                    f"{item['resolution']} ({record['size_bytes']:,} bytes)",
                    flush=True,
                )
        results.append(asset)
    return {
        "schema_version": 1,
        "provider": "Poly Haven",
        "license": "CC0-1.0",
        "source_api": API_BASE,
        "source_terms": "https://github.com/Poly-Haven/Public-API/blob/master/ToS.md",
        "powered_by_credit": "Powered by Poly Haven",
        "generated_at_utc": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime()),
        "assets": results,
        "estimated_source_bytes": estimated_total_bytes,
        "downloaded_bytes": total_bytes,
    }


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--selection",
        type=Path,
        default=Path("assets/polyhaven/highres-selection.json"),
    )
    parser.add_argument("--output-dir", type=Path, default=Path("build/polyhaven-highres"))
    parser.add_argument("--download", action="store_true")
    parser.add_argument("--max-total-gb", type=float, default=9.5)
    parser.add_argument("--manifest-output", type=Path, default=None)
    args = parser.parse_args(argv)
    if args.max_total_gb <= 0 or args.max_total_gb > 9.5:
        parser.error("--max-total-gb must be > 0 and no greater than 9.5")
    try:
        manifest = build_manifest(
            args.selection, args.output_dir, args.download,
            int(args.max_total_gb * 1024 * 1024 * 1024)
        )
        destination = args.manifest_output or (
            args.output_dir / "polyhaven-highres-manifest.json"
            if args.download else Path("build/polyhaven-highres-manifest.json")
        )
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_text(
            json.dumps(manifest, indent=2, sort_keys=True) + "\n",
            encoding="utf-8",
        )
        print(
            f"Resolved {len(manifest['assets'])} native-resolution CC0 assets; "
            f"downloaded {manifest['downloaded_bytes']:,} bytes."
        )
        return 0
    except (AssetImportError, OSError) as exc:
        print(f"Poly Haven importer failed: {exc}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())
