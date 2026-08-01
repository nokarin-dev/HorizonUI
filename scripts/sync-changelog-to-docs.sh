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

m = re.search(
    r"## HorizonUI 1\.0\.0-BETA\.9[^\n]*\n(.*?)(?=\n## HorizonUI |\Z)",
    changes,
    re.S | re.I,
)
if not m:
    raise SystemExit("beta.9 section not found in Changes.md")

body = m.group(1).strip()
sections = {"Added": [], "Changed": [], "Fixed": []}
current = None
for line in body.splitlines():
    if line.startswith("### "):
        title = line[4:].strip().lower()
        if title.startswith("add"):
            current = "Added"
        elif title.startswith("chang"):
            current = "Changed"
        elif title.startswith("fix"):
            current = "Fixed"
        else:
            current = None
        continue
    if current and line.strip().startswith("- "):
        sections[current].append(line.strip()[2:])

lines = ["CHANGELOG - HORIZONUI 1.0.0-BETA.9 | HIGH", ""]
for key in ("Added", "Changed", "Fixed"):
    if sections[key]:
        lines.append(f"[ {key.upper()} ]")
        lines.append("")
        for item in sections[key]:
            lines.append(f"- {item}")
        lines.append("")

lines.append("==================================================================")
lines.append("")

rest = out.read_text(encoding="utf-8") if out.exists() else ""
if rest.startswith("CHANGELOG - HORIZONUI 1.0.0-BETA.9"):
    rest = re.sub(
        r"^CHANGELOG - HORIZONUI 1\.0\.0-BETA\.9.*?(?=\n={5,}|\Z)",
        "",
        rest,
        count=1,
        flags=re.S,
    ).lstrip("\n")

out.write_text("\n".join(lines) + rest, encoding="utf-8")
PY

echo "Synced changelog → $DOCS/update/"
echo "  changelog.md"
echo "  changelog.txt (beta.9 block prepended)"
echo "  update.json"
