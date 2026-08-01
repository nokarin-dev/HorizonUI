#!/usr/bin/env python3
"""Patch Screen/Widget input overrides for MC 1.21.10+ (MouseButtonEvent / KeyEvent)."""
from __future__ import annotations

import re
import sys
from pathlib import Path

IMPORTS = (
    "import net.minecraft.client.input.KeyEvent;\n"
    "import net.minecraft.client.input.MouseButtonEvent;\n"
)


def ensure_imports(text: str) -> str:
    if "MouseButtonEvent" in text:
        return text
    return re.sub(
        r"(package [^;]+;\n)",
        r"\1\n" + IMPORTS,
        text,
        count=1,
    )


def patch_mouse_clicked(text: str) -> str:
    pattern = re.compile(
        r"@Override\s+public boolean mouseClicked\(double (\w+), double (\w+), int (\w+)\)\s*\{",
        re.MULTILINE,
    )

    def repl(m: re.Match[str]) -> str:
        mx, my, btn = m.group(1), m.group(2), m.group(3)
        return (
            "@Override\n"
            f"  public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {{\n"
            f"    double {mx} = event.x();\n"
            f"    double {my} = event.y();\n"
            f"    int {btn} = event.button();\n"
        )

    return pattern.sub(repl, text)


def patch_mouse_released(text: str) -> str:
    pattern = re.compile(
        r"@Override\s+public boolean mouseReleased\(double (\w+), double (\w+), int (\w+)\)\s*\{",
        re.MULTILINE,
    )

    def repl(m: re.Match[str]) -> str:
        mx, my, btn = m.group(1), m.group(2), m.group(3)
        return (
            "@Override\n"
            f"  public boolean mouseReleased(MouseButtonEvent event) {{\n"
            f"    double {mx} = event.x();\n"
            f"    double {my} = event.y();\n"
            f"    int {btn} = event.button();\n"
        )

    return pattern.sub(repl, text)


def patch_mouse_dragged(text: str) -> str:
    pattern = re.compile(
        r"@Override\s+public boolean mouseDragged\(double (\w+), double (\w+), int (\w+), double (\w+), double (\w+)\)\s*\{",
        re.MULTILINE,
    )

    def repl(m: re.Match[str]) -> str:
        mx, my, btn, dx, dy = m.groups()
        return (
            "@Override\n"
            f"  public boolean mouseDragged(MouseButtonEvent event, double {dx}, double {dy}) {{\n"
            f"    double {mx} = event.x();\n"
            f"    double {my} = event.y();\n"
            f"    int {btn} = event.button();\n"
        )

    return pattern.sub(repl, text)


def patch_key_pressed(text: str) -> str:
    pattern = re.compile(
        r"@Override\s+public boolean keyPressed\(int (\w+), int (\w+), int (\w+)\)\s*\{",
        re.MULTILINE,
    )

    def repl(m: re.Match[str]) -> str:
        key, scan, mods = m.groups()
        return (
            "@Override\n"
            f"  public boolean keyPressed(KeyEvent event) {{\n"
            f"    int {key} = event.key();\n"
            f"    int {scan} = event.scancode();\n"
            f"    int {mods} = event.modifiers();\n"
        )

    return pattern.sub(repl, text)


def patch_super_calls(text: str) -> str:
    arg = r"[^,\n)]+"
    text = re.sub(
        rf"super\.mouseClicked\({arg}, {arg}, {arg}\)",
        "super.mouseClicked(event, doubled)",
        text,
    )
    text = re.sub(
        rf"super\.mouseReleased\({arg}, {arg}, {arg}\)",
        "super.mouseReleased(event)",
        text,
    )
    text = re.sub(
        rf"super\.mouseDragged\({arg}, {arg}, {arg}, {arg}, {arg}\)",
        "super.mouseDragged(event, dx, dy)",
        text,
    )
    text = re.sub(
        rf"super\.keyPressed\({arg}, {arg}, {arg}\)",
        "super.keyPressed(event)",
        text,
    )
    return text


def patch_on_click(text: str) -> str:
    return re.sub(
        r"@Override\s+public void onClick\(double (\w+), double (\w+)\)\s*\{",
        r"@Override\n"
        r"  public void onClick(MouseButtonEvent event, boolean doubled) {\n"
        r"    double \1 = event.x();\n"
        r"    double \2 = event.y();\n",
        text,
        flags=re.MULTILINE,
    )


def patch_file(src: Path, dest: Path) -> None:
    text = src.read_text(encoding="utf-8")
    text = ensure_imports(text)
    text = patch_mouse_clicked(text)
    text = patch_mouse_released(text)
    text = patch_mouse_dragged(text)
    text = patch_key_pressed(text)
    text = patch_on_click(text)
    text = patch_super_calls(text)
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(text, encoding="utf-8")


def main() -> int:
    if len(sys.argv) != 3:
        print(f"usage: {sys.argv[0]} <src.java> <dest.java>", file=sys.stderr)
        return 1
    patch_file(Path(sys.argv[1]), Path(sys.argv[2]))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
