#!/usr/bin/env python3
"""Patch GUI render API for MC 26.x."""
from __future__ import annotations

import re
import sys
from pathlib import Path


def patch(text: str) -> str:
    text = text.replace(
        "import net.minecraft.client.gui.GuiGraphics;",
        "import net.minecraft.client.gui.GuiGraphicsExtractor;",
    )
    text = re.sub(r"\bGuiGraphics\b", "GuiGraphicsExtractor", text)

    text = re.sub(r"\brenderWidget\b", "extractWidgetRenderState", text)
    text = re.sub(r"\brenderContents\b", "extractWidgetRenderState", text)

    text = re.sub(
        r"(\s+)(public|protected)\s+void\s+renderBackground\s*\(",
        r"\1\2 void extractBackground(",
        text,
    )
    text = re.sub(
        r"(\s+)(public|protected)\s+void\s+render\s*\(",
        r"\1\2 void extractRenderState(",
        text,
    )

    text = text.replace("super.renderBackground(", "super.extractBackground(")
    text = text.replace("super.render(", "super.extractRenderState(")
    text = text.replace("this.renderBackground(", "this.extractBackground(")

    text = re.sub(r"\binner\.render\s*\(", "inner.extractRenderState(", text)

    text = text.replace('method = "renderMenuBackground"', 'method = "extractMenuBackground"')
    text = text.replace('method = "renderBackground"', 'method = "extractBackground"')
    text = text.replace('method = "render"', 'method = "extractRenderState"')

    text = re.sub(r"\.drawCenteredString\s*\(", ".centeredText(", text)
    text = re.sub(r"\.drawString\s*\(", ".text(", text)

    text = text.replace(
        "new OptionsScreen(this, this.minecraft.options)",
        "new OptionsScreen(this, this.minecraft.options, false)",
    )

    text = text.replace("displayClientMessage(text, true)", "sendOverlayMessage(text)")
    text = text.replace("displayClientMessage(message, true)", "sendOverlayMessage(message)")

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
