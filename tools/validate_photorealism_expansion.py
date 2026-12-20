#!/usr/bin/env python3
"""Validate the numbered 1,000-item photorealism expansion specification."""
from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

ITEM_RE = re.compile(r"^(\d{4})\. \[([ x])\] (.+?)\s*$")


def validate(path: Path) -> list[str]:
    errors: list[str] = []
    try:
        lines = path.read_text(encoding="utf-8").splitlines()
    except OSError as exc:
        return [f"cannot read {path}: {exc}"]

    entries: list[tuple[int, str]] = []
    for line_number, line in enumerate(lines, start=1):
        match = ITEM_RE.match(line)
        if match:
            entries.append((int(match.group(1)), match.group(3)))

    expected = list(range(1, 1001))
    actual = [number for number, _ in entries]
    if actual != expected:
        errors.append(
            f"expected task numbers 0001..1000 in order; found {len(actual)} entries"
        )
        if actual != sorted(actual):
            errors.append("task numbers are not in ascending order")
        missing = sorted(set(expected) - set(actual))
        duplicates = sorted({n for n in actual if actual.count(n) > 1})
        if missing:
            errors.append(f"missing task numbers: {missing[:20]}")
        if duplicates:
            errors.append(f"duplicate task numbers: {duplicates[:20]}")

    descriptions = [description.casefold() for _, description in entries]
    if len(descriptions) != 1000:
        errors.append(f"expected 1000 descriptions; found {len(descriptions)}")
    if len(set(descriptions)) != len(descriptions):
        errors.append("task descriptions must be unique")

    groups = [line for line in lines if re.match(r"^### \d{2}\. ", line)]
    if len(groups) != 20:
        errors.append(f"expected 20 subsystem groups; found {len(groups)}")

    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "catalog",
        nargs="?",
        type=Path,
        default=Path("docs/PHOTOREALISM_EXPANSION_1000.md"),
    )
    args = parser.parse_args()
    errors = validate(args.catalog)
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print("Validated 1,000 unique, sequential expansion tasks across 20 groups.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
