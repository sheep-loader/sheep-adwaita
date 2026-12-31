#!/usr/bin/env python3
"""Validate repository metadata, dual licensing, and bilingual documentation."""
from __future__ import annotations

import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
REQUIRED = [
    "LICENSE",
    "LICENSE-CLOSED-SOURCE.md",
    "README.md",
    "README.en.md",
    "CONTRIBUTING.md",
    "CONTRIBUTING.en.md",
    "CODE_OF_CONDUCT.md",
    "CODE_OF_CONDUCT.en.md",
    "SECURITY.md",
    "SECURITY.en.md",
    "SUPPORT.md",
    "SUPPORT.en.md",
    "src/main/resources/mod.json",
]
BILINGUAL = [
    ("README.md", "README.en.md"),
    ("CONTRIBUTING.md", "CONTRIBUTING.en.md"),
    ("CODE_OF_CONDUCT.md", "CODE_OF_CONDUCT.en.md"),
    ("SECURITY.md", "SECURITY.en.md"),
    ("SUPPORT.md", "SUPPORT.en.md"),
    (".github/pull_request_template.md", ".github/pull_request_template.en.md"),
]
CJK = re.compile(r"[\u4e00-\u9fff]")
FORBIDDEN_DIRS = {".git", "target", "build", "dist", "release"}
FORBIDDEN_EXT = {".apk", ".dex", ".jar", ".zip", ".class"}


def fail(message: str) -> None:
    print(f"[verify-repo] ERROR: {message}", file=sys.stderr)
    raise SystemExit(1)


def main() -> None:
    for rel in REQUIRED:
        if not (ROOT / rel).is_file():
            fail(f"missing required file: {rel}")

    license_text = (ROOT / "LICENSE").read_text(encoding="utf-8")
    if "GNU GENERAL PUBLIC LICENSE" not in license_text or "Version 3" not in license_text:
        fail("LICENSE is not GPL-3.0 text")
    if "MIT License" in license_text:
        fail("LICENSE still contains MIT License")

    closed_text = (ROOT / "LICENSE-CLOSED-SOURCE.md").read_text(encoding="utf-8")
    if "Sheep Authorized Closed-Source License" not in closed_text:
        fail("LICENSE-CLOSED-SOURCE.md does not contain the closed-source license")

    for zh, en in BILINGUAL:
        zh_text = (ROOT / zh).read_text(encoding="utf-8")
        en_text = (ROOT / en).read_text(encoding="utf-8")
        expected = f"[中文]({pathlib.Path(zh).name}) | [English]({pathlib.Path(en).name})"
        if zh_text.splitlines()[0] != expected:
            fail(f"{zh} first line must be: {expected}")
        if en_text.splitlines()[0] != expected:
            fail(f"{en} first line must be: {expected}")
        en_body = "\n".join(en_text.splitlines()[1:])
        if CJK.search(en_body):
            fail(f"{en} contains CJK characters outside the language switch line")

    mod = json.loads((ROOT / "src/main/resources/mod.json").read_text(encoding="utf-8"))
    if mod.get("schemaVersion") != 3:
        fail("mod.json schemaVersion must be 3")
    if mod.get("id") != "sheep.theme.adwaita":
        fail("mod.json id must be sheep.theme.adwaita")
    if mod.get("environment") != "*":
        fail("mod.json environment must be *")
    license_value = str(mod.get("license", ""))
    if "GPL-3.0-or-later" not in license_value or "Sheep Authorized Closed-Source License" not in license_value:
        fail("mod.json license must reference both GPL-3.0-or-later and Sheep Authorized Closed-Source License")
    for forbidden in ("mixins", "jars", "scripts"):
        if forbidden in mod:
            fail(f"mod.json must not declare {forbidden} for shared PC/Android UI mod")

    for path in ROOT.rglob("*"):
        if any(part in FORBIDDEN_DIRS for part in path.parts):
            continue
        if path.is_file() and path.suffix.lower() in FORBIDDEN_EXT:
            fail(f"forbidden artifact in working tree: {path.relative_to(ROOT)}")

    print("[verify-repo] OK: dual license, bilingual docs, manifest and clean tree verified")


if __name__ == "__main__":
    main()
