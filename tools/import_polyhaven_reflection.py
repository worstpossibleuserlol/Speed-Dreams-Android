#!/usr/bin/env python3
"""Fetch the pinned Poly Haven tone-mapped CC0 environment reflection fallback."""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import sys
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.parse import urlparse
from urllib.request import Request, urlopen

USER_AGENT = (
    "SpeedDreamsAndroid-ReflectionAssetBuilder/1.0 "
    "(https://github.com/worstpossibleuserlol/Speed-Dreams-Android)"
)
API_HOST = "api.polyhaven.com"
CDN_HOST = "dl.polyhaven.org"
CHUNK_SIZE = 1024 * 1024
MAX_BYTES = 100 * 1024 * 1024


class ImportErrorSafe(ValueError):
    pass


def require_https_host(url: str, host: str) -> None:
    parsed = urlparse(url)
    if (
        parsed.scheme != "https"
        or parsed.hostname != host
        or parsed.username
        or parsed.password
        or parsed.port
    ):
        raise ImportErrorSafe(f"unapproved HTTPS URL: {url!r}")


def get_json(url: str) -> dict:
    require_https_host(url, API_HOST)
    request = Request(
        url,
        headers={"User-Agent": USER_AGENT, "Accept": "application/json"},
    )
    try:
        with urlopen(request, timeout=45) as response:
            require_https_host(response.geturl(), API_HOST)
            payload = response.read(8 * 1024 * 1024 + 1)
    except (HTTPError, URLError, TimeoutError) as exc:
        raise ImportErrorSafe(f"metadata fetch failed: {exc}") from exc
    if len(payload) > 8 * 1024 * 1024:
        raise ImportErrorSafe("Poly Haven metadata response exceeded 8 MiB")
    try:
        result = json.loads(payload.decode("utf-8"))
    except (UnicodeDecodeError, json.JSONDecodeError) as exc:
        raise ImportErrorSafe(f"invalid metadata JSON: {exc}") from exc
    if not isinstance(result, dict):
        raise ImportErrorSafe("Poly Haven metadata must be a JSON object")
    return result


def resolve_tonemapped(selection: dict) -> dict:
    asset_id = selection.get("asset_id")
    if not isinstance(asset_id, str) or not re.fullmatch(r"[a-z0-9][a-z0-9_]{0,63}", asset_id):
        raise ImportErrorSafe("invalid Poly Haven asset id")
    info = get_json(f"https://api.polyhaven.com/info/{asset_id}")
    files = get_json(f"https://api.polyhaven.com/files/{asset_id}")
    if info.get("license") != "CC0":
        raise ImportErrorSafe(f"{asset_id} is not explicitly marked CC0 by the API")
    meta = files.get("tonemapped")
    if not isinstance(meta, dict):
        raise ImportErrorSafe("asset has no tone-mapped preview")
    url = meta.get("url")
    require_https_host(url, CDN_HOST)
    expected = {
        "url": selection["download_url"],
        "size": int(selection["size_bytes"]),
        "md5": str(selection["md5"]).lower(),
    }
    actual = {
        "url": url,
        "size": int(meta.get("size", 0)),
        "md5": str(meta.get("md5", "")).lower(),
    }
    if actual != expected:
        raise ImportErrorSafe(
            "Poly Haven source metadata changed from the pinned manifest; "
            f"expected {expected}, got {actual}"
        )
    if actual["size"] <= 0 or actual["size"] > MAX_BYTES:
        raise ImportErrorSafe("reflection preview exceeds the 100 MiB limit")
    return actual


def file_hashes(path: Path) -> tuple[str, str, int]:
    md5 = hashlib.md5()
    sha = hashlib.sha256()
    size = 0
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(CHUNK_SIZE), b""):
            md5.update(chunk)
            sha.update(chunk)
            size += len(chunk)
    return md5.hexdigest(), sha.hexdigest(), size


def download(meta: dict, target: Path) -> dict:
    target.parent.mkdir(parents=True, exist_ok=True)
    if target.exists():
        md5, sha, size = file_hashes(target)
        if size == meta["size"] and md5 == meta["md5"]:
            return {"path": str(target), "size_bytes": size, "md5": md5, "sha256": sha, "cached": True}
        target.unlink()

    part = target.with_suffix(target.suffix + ".part")
    offset = part.stat().st_size if part.exists() else 0
    if offset >= meta["size"]:
        part.unlink()
        offset = 0
    headers = {"User-Agent": USER_AGENT}
    if offset:
        headers["Range"] = f"bytes={offset}-"
    request = Request(meta["url"], headers=headers)
    try:
        with urlopen(request, timeout=180) as response:
            require_https_host(response.geturl(), CDN_HOST)
            status = getattr(response, "status", response.getcode())
            append = offset > 0 and status == 206
            if offset and not append:
                offset = 0
            with part.open("ab" if append else "wb") as stream:
                count = offset
                while True:
                    chunk = response.read(CHUNK_SIZE)
                    if not chunk:
                        break
                    count += len(chunk)
                    if count > meta["size"]:
                        raise ImportErrorSafe("download exceeded declared provider size")
                    stream.write(chunk)
                stream.flush()
                os.fsync(stream.fileno())
    except (HTTPError, URLError, TimeoutError) as exc:
        raise ImportErrorSafe(f"reflection download failed: {exc}") from exc

    if not part.exists() or part.stat().st_size != meta["size"]:
        raise ImportErrorSafe(
            f"reflection size mismatch: expected {meta['size']}, "
            f"got {part.stat().st_size if part.exists() else 0}"
        )
    md5, sha, size = file_hashes(part)
    if md5 != meta["md5"]:
        part.unlink(missing_ok=True)
        raise ImportErrorSafe("provider MD5 verification failed")
    with part.open("rb") as stream:
        signature = stream.read(3)
    if signature != b"\\xff\\xd8\\xff":
        part.unlink(missing_ok=True)
        raise ImportErrorSafe("provider file is not a JPEG")
    os.replace(part, target)
    return {"path": str(target), "size_bytes": size, "md5": md5, "sha256": sha, "cached": False}


def main(argv=None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--manifest", type=Path, default=Path("assets/polyhaven-reflections/default-environment.json"))
    parser.add_argument("--output", type=Path, default=Path("build/polyhaven-reflection/env-polyhaven.jpg"))
    parser.add_argument("--manifest-output", type=Path, default=Path("build/polyhaven-reflection/reflection-manifest.json"))
    args = parser.parse_args(argv)
    try:
        selection = json.loads(args.manifest.read_text(encoding="utf-8"))
        if not isinstance(selection, dict) or selection.get("license") != "CC0-1.0":
            raise ImportErrorSafe("selection manifest must declare CC0-1.0")
        metadata = resolve_tonemapped(selection)
        result = download(metadata, args.output)
        record = {
            "schema_version": 1,
            "provider": "Poly Haven",
            "license": "CC0-1.0",
            "attribution": "Environment source: Joburg Central Sunset — Poly Haven",
            "asset_id": selection["asset_id"],
            "source": selection["source"],
            "channel": "tonemapped",
            "native_source_max_resolution": [24576, 12288],
            "runtime_role": "fallback_environment_reflection",
            **result,
        }
        args.manifest_output.parent.mkdir(parents=True, exist_ok=True)
        args.manifest_output.write_text(
            json.dumps(record, indent=2, sort_keys=True) + "\n",
            encoding="utf-8",
        )
        print(
            f"Verified Poly Haven reflection fallback: {result['size_bytes']:,} bytes, "
            f"SHA-256 {result['sha256']}"
        )
        return 0
    except (ImportErrorSafe, OSError, KeyError, TypeError, ValueError) as exc:
        print(f"Poly Haven reflection importer failed: {exc}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    raise SystemExit(main())
