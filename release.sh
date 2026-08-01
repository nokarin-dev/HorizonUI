#!/usr/bin/env bash
# Build and optionally publish all Stonecutter MC versions × loaders.
#
# Usage:
#   ./release.sh                  # build all versions
#   ./release.sh --publish        # build + publishMod to Modrinth/CurseForge/GitHub
#   ./release.sh 1.21.1           # single MC version
#   ./release.sh 1.21.1 --publish # single version + publish
#   ./release.sh --dry-run          # print Gradle tasks only
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAVA_TMP="$(cd "$SCRIPT_DIR" && pwd)/build/tmp"
export TMPDIR="$JAVA_TMP"
export HORIZONUI_BUILD_TMP="$JAVA_TMP"
mkdir -p "$TMPDIR"
COLLECT_DIR="${SCRIPT_DIR}/build/release"

"$SCRIPT_DIR/scripts/apply-api-overrides.sh"

DRY_RUN=false
DO_PUBLISH=false
CONTINUE_ON_ERROR=false
TARGET_VERSION=""

for arg in "$@"; do
    case "$arg" in
        --dry-run)  DRY_RUN=true ;;
        --publish)  DO_PUBLISH=true ;;
        --continue) CONTINUE_ON_ERROR=true ;;
        --build-only) DO_PUBLISH=false ;;
        -*)         echo "Unknown flag: $arg"; exit 1 ;;
        *)          TARGET_VERSION="$arg" ;;
    esac
done

if [ -f "$SCRIPT_DIR/.env" ]; then
    set -o allexport
    # shellcheck disable=SC1091
    source "$SCRIPT_DIR/.env"
    set +o allexport
fi

# MC version → space-separated loaders (must match stonecutter-settings.json5)
declare -A VERSION_LOADERS=(
    [1.20.1]="fabric forge"
    [1.20.2]="fabric forge neoforge"
    [1.20.4]="fabric forge neoforge"
    [1.20.6]="fabric forge neoforge"
    [1.21.1]="fabric forge neoforge"
    [1.21.3]="fabric forge neoforge"
    [1.21.4]="fabric forge neoforge"
    [1.21.5]="fabric forge neoforge"
    [1.21.6]="fabric forge neoforge"
    [1.21.10]="fabric forge neoforge"
    [1.21.11]="fabric forge neoforge"
)

ALL_VERSIONS=(1.20.1 1.20.2 1.20.4 1.20.6 1.21.1 1.21.3 1.21.4 1.21.5 1.21.6 1.21.10 1.21.11)

check_tokens() {
    if [ "$DO_PUBLISH" = false ] || [ "$DRY_RUN" = true ]; then
        return 0
    fi
    local missing=()
    [ -z "${MODRINTH_TOKEN:-}" ] && missing+=("MODRINTH_TOKEN")
    [ -z "${CURSE_API_KEY:-}" ]  && missing+=("CURSE_API_KEY")
    [ -z "${GITHUB_TOKEN:-}" ]   && missing+=("GITHUB_TOKEN")
    if [ ${#missing[@]} -gt 0 ]; then
        echo "[!] Tokens not set: ${missing[*]}"
        exit 1
    fi
}

collect_jars() {
    mkdir -p "$COLLECT_DIR"
    find "$SCRIPT_DIR" -path '*/versions/*/build/libs/*.jar' \
        ! -name '*-dev-shadow*' ! -name '*-sources*' ! -name '*transform*' \
        -exec cp -f {} "$COLLECT_DIR/" \;
    echo "Collected JARs → $COLLECT_DIR"
    ls -1 "$COLLECT_DIR"/*.jar 2>/dev/null || true
}

build_tasks() {
    local tasks=()
    local versions=("$@")
    for ver in "${versions[@]}"; do
        local loaders="${VERSION_LOADERS[$ver]:-}"
        if [ -z "$loaders" ]; then
            echo "[!] Unknown MC version: $ver"
            exit 1
        fi
        for loader in $loaders; do
            tasks+=(":${loader}:${ver}:remapJar")
        done
    done
    printf '%s\n' "${tasks[@]}"
}

publish_tasks() {
    local tasks=()
    local versions=("$@")
    for ver in "${versions[@]}"; do
        local loaders="${VERSION_LOADERS[$ver]:-}"
        for loader in $loaders; do
            tasks+=(":${loader}:${ver}:publishMod")
        done
    done
    printf '%s\n' "${tasks[@]}"
}

run_gradle() {
    local -a tasks=("$@")

    if [ ${#tasks[@]} -eq 0 ]; then
        echo "[!] No tasks to run"
        exit 1
    fi

    if [ "$DRY_RUN" = true ]; then
        echo "[dry-run] ./gradlew ${tasks[*]}"
        return 0
    fi

    cd "$SCRIPT_DIR"
    mkdir -p "$JAVA_TMP"
    export TMPDIR="$JAVA_TMP"
    export HORIZONUI_BUILD_TMP="$JAVA_TMP"
    export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=${JAVA_TMP}${JAVA_TOOL_OPTIONS:+ $JAVA_TOOL_OPTIONS}"
    local -a gradle_args=(
        --no-daemon
        --configure-on-demand
        --console=plain
        --max-workers=1
        -I "$SCRIPT_DIR/gradle/loom-tmpdir.init.gradle"
        "-Djava.io.tmpdir=${JAVA_TMP}"
    )
    if [ "$CONTINUE_ON_ERROR" = true ]; then
        gradle_args+=(--continue)
    fi
    ./gradlew "${gradle_args[@]}" "${tasks[@]}"
}

build_version() {
    local ver="$1"
    local loaders="${VERSION_LOADERS[$ver]:-}"
    if [ -z "$loaders" ]; then
        echo "[!] Unknown MC version: $ver"
        return 1
    fi
    echo ""
    echo "── MC $ver ──"
    rm -f "$JAVA_TMP"/loom-remapJar-* 2>/dev/null || true
    for loader in $loaders; do
        echo "  → $loader"
        if ! run_gradle ":${loader}:${ver}:remapJar"; then
            return 1
        fi
    done
}

cd "$SCRIPT_DIR"
check_tokens

if [ -n "$TARGET_VERSION" ]; then
    VERSIONS=("$TARGET_VERSION")
else
    VERSIONS=("${ALL_VERSIONS[@]}")
fi

echo "=== HorizonUI release: ${VERSIONS[*]} ==="
echo "Publish: $DO_PUBLISH | Dry-run: $DRY_RUN"

mapfile -t BUILD < <(build_tasks "${VERSIONS[@]}")
echo "Building ${#BUILD[@]} artifacts across ${#VERSIONS[@]} MC version(s)..."

if [ "$DRY_RUN" = true ]; then
    for ver in "${VERSIONS[@]}"; do
        build_version "$ver"
    done
elif [ ${#VERSIONS[@]} -eq 1 ]; then
    build_version "${VERSIONS[0]}"
else
    echo ""
    echo "── ${#VERSIONS[@]} MC versions (one Gradle session per version; avoids Loom remap races) ──"
    echo "    (First forge/neoforge configure per MC can take 10–20 min with little output — normal.)"
    for ver in "${VERSIONS[@]}"; do
        if ! build_version "$ver"; then
            echo ""
            echo "[!] MC $ver failed"
            if [ "$CONTINUE_ON_ERROR" = false ]; then
                exit 1
            fi
        fi
    done
fi

if [ "$DRY_RUN" = false ]; then
    collect_jars
fi

if [ "$DO_PUBLISH" = true ]; then
    mapfile -t PUBLISH < <(publish_tasks "${VERSIONS[@]}")
    echo "Publishing ${#PUBLISH[@]} artifacts (publishMod)..."
    run_gradle "${PUBLISH[@]}"
fi

echo "Done. JAR format: horizonui-[mod_version]-[state]-[mc]-[loader].jar"
echo "Local test JARs: $COLLECT_DIR"
echo "Publish later with: ./release.sh --publish"
