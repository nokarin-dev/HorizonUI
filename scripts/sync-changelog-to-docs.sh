#!/usr/bin/env bash
# Sync public changelog/update metadata from HorizonUI → HorizonUI_Docs.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DOCS="${DOCS_DIR:-$(dirname "$ROOT")/HorizonUI_Docs}"

if [ ! -d "$DOCS" ]; then
    echo "[!] HorizonUI_Docs not found at: $DOCS"
    echo "    Set DOCS_DIR=/path/to/HorizonUI_Docs if needed."
    exit 1
fi

cp -f "$ROOT/Changes.md" "$DOCS/update/changelog.md"
cp -f "$ROOT/versions/update.json" "$DOCS/update/update.json"

python3 - "$ROOT/Changes.md" "$DOCS/update/changelog.txt" <<'PY'
import re
import sys
from pathlib import Path

changes = Path(sys.argv[1]).read_text(encoding="utf-8")
out = Path(sys.argv[2])

SEPARATOR = "=================================================================="


def normalize_version_key(raw: str) -> str:
    raw = raw.strip().lstrip("v")
    m = re.match(r"(\d+\.\d+\.\d+)-(.*)", raw, re.I)
    if not m:
        return raw.upper()
    base, suffix = m.group(1), m.group(2)
    if re.fullmatch(r"rc\.\d+", suffix, re.I):
        return f"{base}-RC.{suffix.split('.', 1)[1]}"
    if re.fullmatch(r"beta\.\d+", suffix, re.I):
        return f"{base}-BETA.{suffix.split('.', 1)[1]}"
    if re.fullmatch(r"beta", suffix, re.I):
        return f"{base}-BETA"
    return f"{base}-{suffix.upper()}"


def build_priority_map(text: str) -> dict[str, str]:
    priorities: dict[str, str] = {}
    for line in text.splitlines():
        m = re.match(
            r"^- \*\*v([^*]+)\*\*.*\[ (CRITICAL(?: HOTFIX)?|HIGH|MEDIUM|LOW) \]",
            line,
        )
        if m:
            version_part = m.group(1).strip().split()[0]
            priorities[normalize_version_key(version_part)] = m.group(2)
    return priorities


def parse_section_body(body: str) -> list[tuple[str, list[str]]]:
    sections: list[tuple[str, list[str]]] = []
    current_title: str | None = None
    current_items: list[str] = []

    for line in body.splitlines():
        if line.startswith("### "):
            if current_title and current_items:
                sections.append((current_title, current_items))
            current_title = line[4:].strip()
            current_items = []
            continue
        if current_title and line.strip().startswith("- "):
            current_items.append(line.strip()[2:])

    if current_title and current_items:
        sections.append((current_title, current_items))
    return sections


def resolve_priority(
    version_key: str, header_extra: str | None, priorities: dict[str, str]
) -> str:
    if header_extra:
        extra = header_extra.strip()
        if extra in ("CRITICAL HOTFIX", "CRITICAL", "HIGH", "MEDIUM", "LOW"):
            return extra
        if extra == "Initial Release":
            return priorities.get(version_key, "LOW")
    return priorities.get(version_key, "HIGH")


def format_release(
    version_key: str, priority: str, sections: list[tuple[str, list[str]]]
) -> str:
    lines = [f"CHANGELOG - HORIZONUI {version_key} | {priority}", ""]
    for title, items in sections:
        lines.append(f"[ {title.upper()} ]")
        lines.append("")
        for item in items:
            lines.append(f"- {item}")
        lines.append("")
    return "\n".join(lines).rstrip()


def parse_release_sections(text: str) -> list[tuple[str, str, list[tuple[str, list[str]]]]]:
    releases: list[tuple[str, str, list[tuple[str, list[str]]]]] = []
    pattern = re.compile(
        r"^## HorizonUI (.+?) - ([^\n]+)\n(.*?)(?=^## HorizonUI |\Z)",
        re.M | re.S,
    )
    for m in pattern.finditer(text):
        version_key = normalize_version_key(m.group(1).strip())
        header_rest = m.group(2).strip()
        header_extra = None
        if "|" in header_rest:
            header_extra = header_rest.split("|", 1)[1].strip()
        sections = parse_section_body(m.group(3))
        if sections:
            releases.append((version_key, header_extra or "", sections))
    return releases


priorities = build_priority_map(changes)
releases = parse_release_sections(changes)
if not releases:
    raise SystemExit("No ## HorizonUI release sections found in Changes.md")

blocks = []
for version_key, header_extra, sections in releases:
    priority = resolve_priority(version_key, header_extra, priorities)
    blocks.append(format_release(version_key, priority, sections))

out.write_text(f"\n\n{SEPARATOR}\n\n".join(blocks) + "\n", encoding="utf-8")
PY

echo "Synced changelog → $DOCS/update/"
echo "  changelog.md"
echo "  changelog.txt (from Changes.md release sections)"
echo "  update.json"
