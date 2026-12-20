/* SPDX-License-Identifier: GPL-2.0-or-later */

#!/usr/bin/env python3
"""Safely install verified Speed Dreams car and track archives into game data."""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import tarfile
import zipfile
from pathlib import Path, PurePosixPath
from typing import BinaryIO


MAX_FILES_PER_ARCHIVE = 100_000
MAX_UNPACKED_BYTES_PER_ARCHIVE = 8 * 1024 * 1024 * 1024
MAX_FILE_BYTES = 1024 * 1024 * 1024
CHUNK_SIZE = 1024 * 1024
SAFE_PACKAGE_NAME = re.compile(r"^[A-Za-z0-9][A-Za-z0-9._-]{0,127}$")


class InstallError(ValueError):
    pass


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(CHUNK_SIZE), b""):
            digest.update(chunk)
    return digest.hexdigest()


def safe_parts(raw_name: str, kind: str, directory: str) -> tuple[str, ...] | None:
    if not raw_name or "\\" in raw_name or "\x00" in raw_name:
        raise InstallError(f"unsafe archive path: {raw_name!r}")
    path = PurePosixPath(raw_name)
    if path.is_absolute() or any(part in ("", ".", "..") for part in path.parts):
        raise InstallError(f"unsafe archive path: {raw_name!r}")
    parts = list(path.parts)
    if not parts:
        raise InstallError(f"empty archive path: {raw_name!r}")
    if any(":" in part for part in parts):
        raise InstallError(f"drive-qualified archive path: {raw_name!r}")

    # Archives may contain data/cars/<package>/..., cars/<package>/...,
    # or simply <package>/... . Normalize all three to the package root.
    prefix = ("data", kind, directory)
    if tuple(parts[:3]) == prefix:
        parts = parts[3:]
    elif tuple(parts[:2]) == (kind, directory):
        parts = parts[2:]
    elif parts[0] == directory:
        parts = parts[1:]
    else:
        for index in range(len(parts) - 1):
            if parts[index:index + 2] == [kind, directory]:
                parts = parts[index + 2:]
                break
    return tuple(parts) if parts else None


def copy_stream(source: BinaryIO, destination: Path, expected_size: int) -> None:
    destination.parent.mkdir(parents=True, exist_ok=True)
    digest = hashlib.sha256()
    written = 0
    temporary = destination.with_name(destination.name + ".install-part")
    temporary.unlink(missing_ok=True)
    try:
        with temporary.open("xb") as output:
            while True:
                chunk = source.read(CHUNK_SIZE)
                if not chunk:
                    break
                written += len(chunk)
                if written > expected_size or written > MAX_FILE_BYTES:
                    raise InstallError(f"archive member exceeds declared size: {destination}")
                digest.update(chunk)
                output.write(chunk)
        if written != expected_size:
            raise InstallError(f"archive member size mismatch: {destination}")
        if destination.exists():
            if destination.is_file() and sha256_file(destination) == digest.hexdigest():
                temporary.unlink()
                return
            raise InstallError(f"content conflicts with existing game data: {destination}")
        os.replace(temporary, destination)
    except Exception:
        temporary.unlink(missing_ok=True)
        raise


def install_zip(archive: Path, root: Path, kind: str, directory: str) -> tuple[int, int]:
    files = total = 0
    seen: set[Path] = set()
    with zipfile.ZipFile(archive) as bundle:
        for item in bundle.infolist():
            if item.is_dir():
                continue
            mode = (item.external_attr >> 16) & 0o170000
            if mode == 0o120000:
                raise InstallError(f"symlink is not allowed in archive: {item.filename}")
            parts = safe_parts(item.filename, kind, directory)
            if parts is None:
                continue
            if item.file_size < 0 or item.file_size > MAX_FILE_BYTES:
                raise InstallError(f"archive member is too large: {item.filename}")
            total += item.file_size
            files += 1
            if files > MAX_FILES_PER_ARCHIVE or total > MAX_UNPACKED_BYTES_PER_ARCHIVE:
                raise InstallError(f"archive exceeds extraction limits: {archive.name}")
            destination = root / kind / directory
            for part in parts:
                destination = destination / part
            resolved = destination.resolve()
            package_root = (root / kind / directory).resolve()
            try:
                resolved.relative_to(package_root)
            except ValueError as error:
                raise InstallError(f"archive path escaped package root: {item.filename}") from error
            if resolved in seen:
                raise InstallError(f"duplicate archive path: {item.filename}")
            seen.add(resolved)
            with bundle.open(item, "r") as source:
                copy_stream(source, resolved, item.file_size)
    return files, total


def install_tar(archive: Path, root: Path, kind: str, directory: str) -> tuple[int, int]:
    files = total = 0
    seen: set[Path] = set()
    with tarfile.open(archive, mode="r:*") as bundle:
        for item in bundle:
            if item.isdir():
                continue
            if not item.isfile():
                raise InstallError(f"links and special files are not allowed: {item.name}")
            parts = safe_parts(item.name, kind, directory)
            if parts is None:
                continue
            if item.size < 0 or item.size > MAX_FILE_BYTES:
                raise InstallError(f"archive member is too large: {item.name}")
            total += item.size
            files += 1
            if files > MAX_FILES_PER_ARCHIVE or total > MAX_UNPACKED_BYTES_PER_ARCHIVE:
                raise InstallError(f"archive exceeds extraction limits: {archive.name}")
            destination = root / kind / directory
            for part in parts:
                destination = destination / part
            resolved = destination.resolve()
            package_root = (root / kind / directory).resolve()
            try:
                resolved.relative_to(package_root)
            except ValueError as error:
                raise InstallError(f"archive path escaped package root: {item.name}") from error
            if resolved in seen:
                raise InstallError(f"duplicate archive path: {item.name}")
            seen.add(resolved)
            source = bundle.extractfile(item)
            if source is None:
                raise InstallError(f"cannot read archive member: {item.name}")
            with source:
                copy_stream(source, resolved, item.size)
    return files, total


def install_manifest(manifest_path: Path, data_root: Path) -> dict:
    manifest_path = manifest_path.resolve()
    manifest_root = manifest_path.parent
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    assets = manifest.get("assets")
    if not isinstance(assets, list):
        raise InstallError("manifest has no assets list")

    installed = []
    for asset in assets:
        kind = asset.get("kind")
        directory = asset.get("directory")
        archive_value = asset.get("local_archive")
        if (kind not in ("cars", "tracks") or not isinstance(directory, str)
                or not SAFE_PACKAGE_NAME.fullmatch(directory)):
            raise InstallError("invalid content kind or unsafe package directory")
        if not isinstance(archive_value, str):
            raise InstallError(f"missing verified local archive for {directory}")
        archive = Path(archive_value).resolve()
        try:
            archive.relative_to(manifest_root)
        except ValueError as error:
            raise InstallError(f"archive is outside the manifest workspace: {archive}") from error
        if not archive.is_file():
            raise InstallError(f"verified archive is missing: {archive}")
        if archive.stat().st_size != int(asset["size_bytes"]):
            raise InstallError(f"archive size changed after verification: {archive.name}")
        if sha256_file(archive) != asset["sha256"]:
            raise InstallError(f"archive hash changed after verification: {archive.name}")

        if zipfile.is_zipfile(archive):
            files, size = install_zip(archive, data_root, kind, directory)
        elif tarfile.is_tarfile(archive):
            files, size = install_tar(archive, data_root, kind, directory)
        else:
            raise InstallError(f"unsupported archive format: {archive.name}")
        if files == 0:
            raise InstallError(f"package archive contains no installable files: {archive.name}")

        license_record = {
            "kind": kind,
            "directory": directory,
            "name": asset.get("name", ""),
            "author": asset.get("author", ""),
            "license": asset.get("license"),
            "source_url": asset.get("url"),
            "archive_sha256": asset["sha256"],
            "installed_files": files,
            "unpacked_bytes": size,
        }
        license_dir = data_root / "licenses" / "official-content" / kind
        license_dir.mkdir(parents=True, exist_ok=True)
        (license_dir / f"{directory}.json").write_text(
            json.dumps(license_record, indent=2, ensure_ascii=False) + "\n",
            encoding="utf-8",
        )
        installed.append(license_record)
        print(f"installed {kind}/{directory}: {files} files, {size} bytes")

    report = {
        "schema_version": 1,
        "installed_count": len(installed),
        "installed_files": sum(item["installed_files"] for item in installed),
        "unpacked_bytes": sum(item["unpacked_bytes"] for item in installed),
        "packages": installed,
    }
    report_path = data_root / "licenses" / "official-content-manifest.json"
    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(
        json.dumps(report, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )
    return report


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--manifest", type=Path, required=True)
    parser.add_argument("--data-root", type=Path, required=True)
    args = parser.parse_args()
    try:
        report = install_manifest(args.manifest, args.data_root.resolve())
    except (OSError, KeyError, TypeError, ValueError, zipfile.BadZipFile, tarfile.TarError) as error:
        print(f"official content install failed: {error}", file=__import__("sys").stderr)
        return 2
    print(
        f"installed {report['installed_count']} packages and "
        f"{report['installed_files']} files ({report['unpacked_bytes']} bytes)"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
