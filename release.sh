#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
WORKTREE_BASE="/tmp/horizonui-release"
DRY_RUN=false
LIST_ONLY=false
TARGETS=()

# Parse args
for arg in "$@"; do
    case "$arg" in
        --dry-run) DRY_RUN=true ;;
        --list)    LIST_ONLY=true ;;
        *)         TARGETS+=("$arg") ;;
    esac
done

# Load .env
if [ -f "$SCRIPT_DIR/.env" ]; then
    set -o allexport; source "$SCRIPT_DIR/.env"; set +o allexport
fi

# Helpers
get_mc_branches() {
    git -C "$SCRIPT_DIR" branch -r \
        | grep "origin/mc/" \
        | sed 's|.*origin/mc/||' \
        | sort -V
}

# Read properties from gradle.properties on a specific branch without checking out
read_prop() {
    local branch="$1" key="$2"
    git -C "$SCRIPT_DIR" show "origin/mc/${branch}:gradle.properties" 2>/dev/null \
        | grep "^${key}=" | cut -d= -f2
}

check_tokens() {
    local missing=()
    [ -z "${MODRINTH_TOKEN:-}" ]  && missing+=("MODRINTH_TOKEN")
    [ -z "${CURSE_API_KEY:-}" ]   && missing+=("CURSE_API_KEY")
    [ -z "${GITHUB_TOKEN:-}" ]    && missing+=("GITHUB_TOKEN")
    if [ ${#missing[@]} -gt 0 ] && [ "$DRY_RUN" = false ]; then
        echo "[!] Tokens not set: ${missing[*]}"
        exit 1
    fi
}

# Build and publish a single branch
publish_branch() {
    local branch="$1"
    local worktree_path="${WORKTREE_BASE}/${branch//\//_}"

    # Read the information from this gradle.properties branch — without checking it out
    local mc_ver version_id version_label supported
    mc_ver=$(read_prop "$branch" "minecraft_version")
    supported=$(read_prop "$branch" "minecraft_supported_version")
    version_id=$(read_prop "$branch" "version_id")
    version_label=$(read_prop "$branch" "version_label")

    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    printf "  Branch  : mc/%s\n" "$branch"
    printf "  Version : %s-%s\n" "$version_id" "$version_label"
    printf "  MC      : %s\n" "${supported:-$mc_ver}"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

    if [ "$DRY_RUN" = true ]; then
        echo "  [dry-run] skip"
        return 0
    fi

    # Check out the branch into a temporary worktree — the main working directory remains unchanged
    rm -rf "$worktree_path"
    git -C "$SCRIPT_DIR" worktree add "$worktree_path" "origin/mc/${branch}" --detach -q

    cd "$worktree_path"

    echo "  → Building..."
    ./gradlew build --no-daemon -q \
        || { echo "  [!] Build failed for mc/${branch}"; cd "$SCRIPT_DIR"; return 1; }

    echo "  → Publishing..."
    MODRINTH_TOKEN="${MODRINTH_TOKEN:-}" \
    CURSE_API_KEY="${CURSE_API_KEY:-}" \
    GITHUB_TOKEN="${GITHUB_TOKEN:-}" \
    ./gradlew publish --no-daemon \
        || { echo "  [!] Failed to publish to mc/${branch}"; cd "$SCRIPT_DIR"; return 1; }

    echo "  ✓ Done"
    cd "$SCRIPT_DIR"

    # Delete the worktree when finished
    git -C "$SCRIPT_DIR" worktree remove "$worktree_path" --force 2>/dev/null || true
}

# Main
main() {
    local remote_url
    remote_url=$(git -C "$SCRIPT_DIR" remote get-url origin 2>/dev/null || echo "")

    if [[ "$remote_url" == https://github.com/* ]]; then
        local ssh_url
        ssh_url=$(echo "$remote_url" | sed 's|https://github.com/|git@github.com:|')
        echo "Switching to SSH: $ssh_url"
        git -C "$SCRIPT_DIR" remote set-url origin "$ssh_url"
        trap "git -C '$SCRIPT_DIR' remote set-url origin '$remote_url'" EXIT
    fi

    echo "Fetching remote..."
    git -C "$SCRIPT_DIR" fetch origin -q

    # Collect the list of branches
    local branches=()
    if [ ${#TARGETS[@]} -gt 0 ]; then
        branches=("${TARGETS[@]}")
    else
        while IFS= read -r b; do branches+=("$b"); done < <(get_mc_branches)
    fi

    if [ ${#branches[@]} -eq 0 ]; then
        echo "[!] No mc/* branch on the remote."
        exit 1
    fi

    # display information for each branch and then exit
    if [ "$LIST_ONLY" = true ]; then
        echo ""
        echo "Available mc/* branches:"
        for b in "${branches[@]}"; do
            local supported version_id
            supported=$(read_prop "$b" "minecraft_supported_version" 2>/dev/null || echo "?")
            version_id=$(read_prop "$b" "version_id" 2>/dev/null || echo "?")
            printf "  mc/%-12s  MC: %-20s  mod: %s\n" "$b" "$supported" "$version_id"
        done
        return 0
    fi

    check_tokens
    mkdir -p "$WORKTREE_BASE"

    echo ""
    echo "Will publish the ${#branches[@]} branch:"
    for b in "${branches[@]}"; do
        local supported
        supported=$(read_prop "$b" "minecraft_supported_version" 2>/dev/null || echo "?")
        printf "  mc/%-12s  (MC %s)\n" "$b" "$supported"
    done
    [ "$DRY_RUN" = true ] && echo "  (dry-run - nothing published)"

    local failed=()
    for b in "${branches[@]}"; do
        if ! git -C "$SCRIPT_DIR" show-ref --verify --quiet "refs/remotes/origin/mc/${b}"; then
            echo ""
            echo "  [!] The branch mc/${b} does not exist on the remote, skipping."
            continue
        fi
        publish_branch "$b" || failed+=("$b")
    done

    rm -rf "$WORKTREE_BASE"
    git -C "$SCRIPT_DIR" worktree prune -q 2>/dev/null || true

    echo ""
    if [ ${#failed[@]} -eq 0 ]; then
        echo "All branches were successfully published."
    else
        echo "[!] Failed branches: ${failed[*]}"
        exit 1
    fi
}

main