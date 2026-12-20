#!/usr/bin/env python3
"""Build a ZIP64 Android expansion archive for the full Speed Dreams data tree."""
from __future__ import annotations

import argparse
import hashlib
import os
import pathlib
import stat
import zipfile


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--data-dir", required=True, type=pathlib.Path)
    parser.add_argument("--output", required=True, type=pathlib.Path)
    args = parser.parse_args()
    root = args.data_dir.resolve(strict=True)
    if not root.is_dir():
        raise SystemExit("game-data source must be a directory")
    files = sorted(p for p in root.rglob("*") if p.is_file())
    if not files:
        raise SystemExit("refusing to create an empty expansion archive")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    digest = hashlib.sha256()
    with zipfile.ZipFile(args.output, "w", compression=zipfile.ZIP_STORED,
                         allowZip64=True) as archive:
        for path in files:
            info = path.lstat()
            if not stat.S_ISREG(info.st_mode):
                raise SystemExit(f"non-regular game data file: {path}")
            relative = path.relative_to(root).as_posix()
            if relative.startswith("/") or ".." in pathlib.PurePosixPath(relative).parts:
                raise SystemExit(f"unsafe archive path: {relative}")
            archive.write(path, arcname="speed-dreams-data/" + relative)
    with args.output.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    checksum = args.output.with_suffix(args.output.suffix + ".sha256")
    checksum.write_text(f"{digest.hexdigest()}  {args.output.name}\n", encoding="ascii")
    with zipfile.ZipFile(args.output) as archive:
        bad = archive.testzip()
        if bad is not None:
            raise SystemExit(f"archive CRC validation failed: {bad}")
        if len(archive.infolist()) != len(files):
            raise SystemExit("archive entry count mismatch")
    print(f"Created ZIP64 expansion archive: {args.output} ({len(files)} files, {args.output.stat().st_size} bytes)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
