#!/usr/bin/env bash
# Backport a commit to legacy mc/* branches (use while migrating to Stonecutter).
set -euo pipefail

if [ $# -lt 1 ]; then
    echo "Usage: $0 <commit-hash> [branch1 branch2 ...]"
    echo "  If no branches given, tries all origin/mc/* branches except current."
    exit 1
fi

COMMIT=$1
shift
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
WORKTREE_BASE="/tmp/horizonui-backport"

if [ $# -eq 0 ]; then
    mapfile -t BRANCHES < <(git -C "$SCRIPT_DIR" branch -r | grep 'origin/mc/' | sed 's|.*origin/||')
else
    BRANCHES=("$@")
fi

mkdir -p "$WORKTREE_BASE"
FAILED=()

for branch in "${BRANCHES[@]}"; do
    name="${branch#origin/}"
    path="${WORKTREE_BASE}/${name//\//_}"
    echo ""
    echo "━━━ Cherry-pick $COMMIT → $name ━━━"

    rm -rf "$path"
    if ! git -C "$SCRIPT_DIR" worktree add "$path" "origin/${name#origin/}" --detach -q 2>/dev/null; then
        git -C "$SCRIPT_DIR" worktree add "$path" "$name" --detach -q || {
            echo "  [!] Cannot checkout $name"
            FAILED+=("$name")
            continue
        }
    fi

    if (cd "$path" && git cherry-pick "$COMMIT"); then
        echo "  ✓ Applied (not pushed — review in $path)"
    else
        echo "  [!] Conflict on $name — resolve in $path"
        FAILED+=("$name")
    fi
done

git -C "$SCRIPT_DIR" worktree prune -q 2>/dev/null || true

echo ""
if [ ${#FAILED[@]} -eq 0 ]; then
    echo "All cherry-picks succeeded. Push manually from each worktree."
else
    echo "Failed/conflicted: ${FAILED[*]}"
    exit 1
fi
