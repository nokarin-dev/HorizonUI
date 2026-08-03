#!/usr/bin/env python3
"""Patch GUI screen API for MC 26.2."""
from __future__ import annotations

import re
import sys
from pathlib import Path


def patch(text: str) -> str:
    text = text.replace('method = "setScreen"', 'method = "setScreenAndShow"')

    for old, new in (
        ("Minecraft.getInstance().setScreen(", "Minecraft.getInstance().setScreenAndShow("),
        ("this.minecraft.setScreen(", "this.minecraft.setScreenAndShow("),
        ("client.setScreen(", "client.setScreenAndShow("),
        ("mc.setScreen(", "mc.setScreenAndShow("),
    ):
        text = text.replace(old, new)

    for var in ("mc", "client", "minecraft"):
        text = text.replace(f"{var}.getOverlay()", f"{var}.gui.overlay()")

    screen_field_patterns = (
        (r"\bthis\.minecraft\.screen\b(?!\s*\()", "this.minecraft.gui.screen()"),
        (r"\bmc\.screen\b(?!\s*\()", "mc.gui.screen()"),
        (r"(?<!\.)client\.screen\b(?!\s*\()", "client.gui.screen()"),
        (r"(?<!this\.)\bminecraft\.screen\b(?!\s*\()", "minecraft.gui.screen()"),
    )
    for pattern, replacement in screen_field_patterns:
        text = re.sub(pattern, replacement, text)

    return text


def patch_file(src: Path, dest: Path | None = None) -> None:
    target = dest or src
    target.write_text(patch(src.read_text(encoding="utf-8")), encoding="utf-8")


def main() -> int:
    if len(sys.argv) != 3:
        print(f"usage: {sys.argv[0]} <src.java> <dest.java>", file=sys.stderr)
        return 1
    patch_file(Path(sys.argv[1]), Path(sys.argv[2]))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
