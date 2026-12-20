#!/usr/bin/env python3
"""Build a license-filtered manifest and optionally download official game packs.

The importer accepts only explicitly recognized free licenses and validates
HTTPS, package names, byte sizes and SHA-256 hashes. It never extracts archives.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import sys
from datetime import datetime, timezone
from pathlib import Path
from urllib.parse import urlparse
from urllib.request import Request, urlopen

CATALOG_URL = "https://www.speed-dreams.net/assets.json"
MANIFEST_PATH = Path("assets/catalogs/official-content.json")
OUTPUT_PATH = Path("assets/downloaded-content")
MAX_CATALOG_BYTES = 32 * 1024 * 1024
CHUNK_SIZE = 1024 * 1024
SAFE_NAME = re.compile(r"^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$")
SHA256 = re.compile(r"^[0-9a-f]{64}$")

# Unknown / uncertain labels are deliberately excluded.
APPROVED_LICENSES = {
    "free art license",
    "gplv2",
    "gplv2-or-later",
    "gpl-2.0-or-later",
    "gpl-3.0-or-later",
    "gnu general public license v2",
    "gnu general public license v3",
    "creative commons cc0 1.0 universal",
    "cc0-1.0",
    "cc0 1.0 universal",
    "creative commons attribution 4.0 international",
    "cc by 4.0",
    "creative commons attribution-sharealike 4.0 international",
    "cc by-sa 4.0",
}


class ImportErrorSafe(ValueError):
    """Raised for invalid catalog data or unsafe asset metadata."""


def license_tokens(value: object) -> list[str]:
    if isinstance(value, list):
        values = [str(item) for item in value]
    elif isinstance(value, str):
        values = re.split(r"[;,]", value)
    else:
        return []
    return [item.strip().casefold() for item in values if item.strip()]


def license_is_approved(value: object) -> bool:
    tokens = license_tokens(value)
    return bool(tokens) and all(token in APPROVED_LICENSES for token in tokens)


def _https_url(value: object, label: str) -> str:
    if not isinstance(value, str):
        raise ImportErrorSafe(f"{label}: missing URL")
    parsed = urlparse(value)
    if parsed.scheme != "https" or not parsed.hostname:
        raise ImportErrorSafe(f"{label}: URL must use HTTPS")
    return value


def validate_asset(kind: str, item: object, max_bytes: int) -> dict:
    if kind not in {"cars", "tracks"}:
        raise ImportErrorSafe(f"unsupported content kind: {kind}")
    if not isinstance(item, dict):
        raise ImportErrorSafe("catalog entry must be an object")

    name = item.get("name")
    if not isinstance(name, str) or not name.strip():
        raise ImportErrorSafe("asset name is missing")

    directory = item.get("directory")
    if not isinstance(directory, str) or not SAFE_NAME.fullmatch(directory):
        raise ImportErrorSafe(f"unsafe package directory: {directory!r}")

    url = _https_url(item.get("url"), directory)
    hash_type = str(item.get("hashtype", "")).casefold()
    digest = str(item.get("hash", "")).casefold()
    if hash_type != "sha256" or not SHA256.fullmatch(digest):
        raise ImportErrorSafe(f"{directory}: valid SHA-256 metadata is required")

    try:
        size = int(item.get("size"))
    except (TypeError, ValueError) as exc:
        raise ImportErrorSafe(f"{directory}: invalid package size") from exc
    if size <= 0 or size > max_bytes:
        raise ImportErrorSafe(f"{directory}: package size is outside the configured limit")

    license_value = item.get("license")
    if not license_is_approved(license_value):
        raise ImportErrorSafe(f"{directory}: unapproved or ambiguous license {license_value!r}")

    return {
        "kind": kind,
        "name": name.strip(),
        "category": str(item.get("category", "")),
        "directory": directory,
        "author": str(item.get("author", "")),
        "license": license_value,
        "revision": str(item.get("revision", "")),
        "url": url,
        "sha256": digest,
        "size_bytes": size,
    }


def select_assets(catalog: object, kind: str, max_bytes: int) -> tuple[list[dict], list[dict]]:
    if not isinstance(catalog, dict):
        raise ImportErrorSafe("catalog root must be a JSON object")
    kinds = ("cars", "tracks") if kind == "all" else (kind,)
    selected: list[dict] = []
    skipped: list[dict] = []

    for asset_kind in kinds:
        records = catalog.get(asset_kind)
        if not isinstance(records, list):
            raise ImportErrorSafe(f"catalog section {asset_kind!r} must be an array")
        for index, item in enumerate(records):
            license_value = item.get("license") if isinstance(item, dict) else None
            if not license_is_approved(license_value):
                skipped.append({
                    "kind": asset_kind,
                    "index": index,
                    "name": item.get("name", "") if isinstance(item, dict) else "",
                    "reason": f"unapproved or missing license: {license_value!r}",
                })
                continue
            try:
                selected.append(validate_asset(asset_kind, item, max_bytes))
            except ImportErrorSafe as exc:
                skipped.append({
                    "kind": asset_kind,
                    "index": index,
                    "name": item.get("name", "") if isinstance(item, dict) else "",
                    "reason": str(exc),
                })
    return selected, skipped


def fetch_json(url: str) -> dict:
    _https_url(url, "catalog")
    request = Request(url, headers={"User-Agent": "SpeedDreamsAndroid-AssetImporter/1.0"})
    with urlopen(request, timeout=60) as response:
        final_url = urlparse(response.geturl())
        if final_url.scheme != "https":
            raise ImportErrorSafe("catalog redirected away from HTTPS")
        payload = response.read(MAX_CATALOG_BYTES + 1)
    if len(payload) > MAX_CATALOG_BYTES:
        raise ImportErrorSafe("catalog exceeds the 32 MiB safety limit")
    try:
        result = json.loads(payload.decode("utf-8"))
    except (UnicodeDecodeError, json.JSONDecodeError) as exc:
        raise ImportErrorSafe(f"catalog is not valid UTF-8 JSON: {exc}") from exc
    if not isinstance(result, dict):
        raise ImportErrorSafe("catalog root must be an object")
    return result


def download_and_verify(asset: dict, output_dir: Path) -> str:
    folder = output_dir / asset["kind"]
    folder.mkdir(parents=True, exist_ok=True)
    target = folder / f'{asset["directory"]}-{asset["sha256"][:12]}.archive'
    if target.is_file():
        digest = hashlib.sha256()
        with target.open("rb") as stream:
            for chunk in iter(lambda: stream.read(CHUNK_SIZE), b""):
                digest.update(chunk)
        if target.stat().st_size == asset["size_bytes"] and digest.hexdigest() == asset["sha256"]:
            return str(target)

    temporary = target.with_suffix(target.suffix + ".part")
    request = Request(asset["url"], headers={"User-Agent": "SpeedDreamsAndroid-AssetImporter/1.0"})
    digest = hashlib.sha256()
    received = 0
    try:
        with urlopen(request, timeout=120) as response, temporary.open("wb") as stream:
            if urlparse(response.geturl()).scheme != "https":
                raise ImportErrorSafe("asset redirected away from HTTPS")
            while True:
                chunk = response.read(CHUNK_SIZE)
                if not chunk:
                    break
                received += len(chunk)
                if received > asset["size_bytes"]:
                    raise ImportErrorSafe(f'{asset["directory"]}: download exceeds declared size')
                digest.update(chunk)
                stream.write(chunk)

        if received != asset["size_bytes"]:
            raise ImportErrorSafe(
                f'{asset["directory"]}: expected {asset["size_bytes"]} bytes, received {received}'
            )
        if digest.hexdigest() != asset["sha256"]:
            raise ImportErrorSafe(f'{asset["directory"]}: SHA-256 verification failed')
        os.replace(temporary, target)
    except Exception:
        temporary.unlink(missing_ok=True)
        raise
    return str(target)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--kind", choices=("cars", "tracks", "all"), default="all")
    parser.add_argument("--catalog-url", default=CATALOG_URL)
    parser.add_argument("--manifest", type=Path, default=MANIFEST_PATH)
    parser.add_argument("--output-dir", type=Path, default=OUTPUT_PATH)
    parser.add_argument("--download", action="store_true")
    parser.add_argument("--limit", type=int, default=0)
    parser.add_argument("--max-asset-size-mb", type=int, default=2048)
    args = parser.parse_args(argv)

    if args.limit < 0 or args.max_asset_size_mb <= 0:
        parser.error("--limit must be non-negative and --max-asset-size-mb must be positive")

    try:
        catalog = fetch_json(args.catalog_url)
        assets, skipped = select_assets(
            catalog, args.kind, args.max_asset_size_mb * 1024 * 1024
        )
        if args.limit:
            assets = assets[:args.limit]

        if args.download:
            for index, asset in enumerate(assets, start=1):
                asset["local_archive"] = download_and_verify(asset, args.output_dir)
                print(f"[{index}/{len(assets)}] verified {asset['kind']}: {asset['name']}")

        manifest = {
            "schema_version": 1,
            "source_catalog": args.catalog_url,
            "generated_at_utc": datetime.now(timezone.utc).isoformat(),
            "kind_filter": args.kind,
            "approved_licenses": sorted(APPROVED_LICENSES),
            "included_count": len(assets),
            "skipped_count": len(skipped),
            "assets": assets,
            "skipped": skipped,
        }
        args.manifest.parent.mkdir(parents=True, exist_ok=True)
        args.manifest.write_text(
            json.dumps(manifest, indent=2, ensure_ascii=False) + "\n",
            encoding="utf-8",
        )
        print(
            f"manifest: {args.manifest} | included: {len(assets)} | "
            f"skipped: {len(skipped)}"
        )
        if not args.download:
            print("manifest-only mode; use --download to fetch and verify archives")
        return 0
    except (ImportErrorSafe, OSError, TimeoutError) as exc:
        print(f"content import failed: {exc}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())
