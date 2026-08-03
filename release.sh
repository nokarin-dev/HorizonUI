#!/usr/bin/env bash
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
PUBLISH_ONLY=false
CONTINUE_ON_ERROR=false
TARGET_VERSION=""
CLI_PLATFORMS=""

for arg in "$@"; do
    case "$arg" in
        --dry-run)  DRY_RUN=true ;;
        --publish)  DO_PUBLISH=true ;;
        --publish-only)
            DO_PUBLISH=true
            PUBLISH_ONLY=true
            ;;
        --continue) CONTINUE_ON_ERROR=true ;;
        --build-only) DO_PUBLISH=false; PUBLISH_ONLY=false ;;
        --platforms=*) CLI_PLATFORMS="${arg#--platforms=}" ;;
        --platforms)
            echo "[!] --platforms requires a value (e.g. --platforms=modrinth,github)"
            exit 1
            ;;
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

PUBLISH_PLATFORMS="${CLI_PLATFORMS:-${PUBLISH_PLATFORMS:-all}}"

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
    [26.1]="fabric forge neoforge"
    [26.2]="fabric forge neoforge"
)

ALL_VERSIONS=(1.20.1 1.20.2 1.20.4 1.20.6 1.21.1 1.21.3 1.21.4 1.21.5 1.21.6 1.21.10 1.21.11 26.1 26.2)

artifact_task_for_version() {
    case "$1" in
        26.*) echo "shadowJar" ;;
        *) echo "remapJar" ;;
    esac
}

check_tokens() {
    if [ "$DO_PUBLISH" = false ] || [ "$DRY_RUN" = true ]; then
        return 0
    fi

    local -a platforms=()
    if [ "$PUBLISH_PLATFORMS" = "all" ]; then
        platforms=(modrinth curseforge github)
    else
        IFS=',' read -r -a platforms <<< "$PUBLISH_PLATFORMS"
    fi

    local missing=()
    for platform in "${platforms[@]}"; do
        platform="$(echo "$platform" | tr '[:upper:]' '[:lower:]' | xargs)"
        case "$platform" in
            modrinth)
                [ -z "${MODRINTH_TOKEN:-}" ] && missing+=("MODRINTH_TOKEN")
                ;;
            curseforge|curse)
                [ -z "${CURSE_API_KEY:-}" ] && missing+=("CURSE_API_KEY")
                ;;
            github|gh)
                [ -z "${GITHUB_TOKEN:-}" ] && missing+=("GITHUB_TOKEN")
                ;;
            all)
                [ -z "${MODRINTH_TOKEN:-}" ] && missing+=("MODRINTH_TOKEN")
                [ -z "${CURSE_API_KEY:-}" ]  && missing+=("CURSE_API_KEY")
                [ -z "${GITHUB_TOKEN:-}" ]   && missing+=("GITHUB_TOKEN")
                ;;
            *)
                echo "[!] Unknown publish platform: $platform"
                echo "    Valid values: modrinth, curseforge, github, all"
                exit 1
                ;;
        esac
    done

    if [ ${#missing[@]} -gt 0 ]; then
        # shellcheck disable=SC2207
        local unique_missing=($(printf '%s\n' "${missing[@]}" | sort -u))
        echo "[!] Tokens not set: ${unique_missing[*]}"
        exit 1
    fi
}

publish_task_for_platform() {
    case "$1" in
        modrinth) echo "publishModrinth" ;;
        curseforge|curse) echo "publishCurseforge" ;;
        github|gh) echo "publishGitHub" ;;
        all) echo "publishMod" ;;
        *)
            echo "[!] Unknown publish platform: $1" >&2
            exit 1
            ;;
    esac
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
            tasks+=(":${loader}:${ver}:$(artifact_task_for_version "$ver")")
        done
    done
    printf '%s\n' "${tasks[@]}"
}

publish_tasks() {
    local tasks=()
    local versions=("$@")
    local -a platforms=()

    if [ "$PUBLISH_PLATFORMS" = "all" ]; then
        platforms=(all)
    else
        IFS=',' read -r -a platforms <<< "$PUBLISH_PLATFORMS"
    fi

    for ver in "${versions[@]}"; do
        local loaders="${VERSION_LOADERS[$ver]:-}"
        for loader in $loaders; do
            for platform in "${platforms[@]}"; do
                platform="$(echo "$platform" | tr '[:upper:]' '[:lower:]' | xargs)"
                local publish_task
                publish_task="$(publish_task_for_platform "$platform")"
                tasks+=(":${loader}:${ver}:${publish_task}")
            done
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
    # shellcheck disable=SC1091
    source "$SCRIPT_DIR/scripts/ensure-java.sh"
    ensure_java_for_mc "$ver"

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
        local task
        task="$(artifact_task_for_version "$ver")"
        if ! run_gradle ":${loader}:${ver}:${task}"; then
            return 1
        fi
    done
}

# Publish one MC version with the correct JDK (26.x needs Java 25).
# Running all publish tasks in one Gradle session leaves JAVA_HOME on the last
# build JDK (often 21) and recompiles 26.x → "class file has wrong version 69.0".
publish_version() {
    local ver="$1"
    # shellcheck disable=SC1091
    source "$SCRIPT_DIR/scripts/ensure-java.sh"
    ensure_java_for_mc "$ver" || return 1

    local -a tasks=()
    mapfile -t tasks < <(publish_tasks "$ver")
    if [ ${#tasks[@]} -eq 0 ]; then
        echo "[!] No publish tasks for MC $ver"
        return 1
    fi
    echo ""
    echo "── Publish MC $ver (${#tasks[@]} task(s), platforms: $PUBLISH_PLATFORMS) ──"
    run_gradle "${tasks[@]}"
}

cd "$SCRIPT_DIR"
check_tokens

if [ -n "$TARGET_VERSION" ]; then
    VERSIONS=("$TARGET_VERSION")
else
    VERSIONS=("${ALL_VERSIONS[@]}")
fi

echo "=== HorizonUI release: ${VERSIONS[*]} ==="
echo "Publish: $DO_PUBLISH | Publish-only: $PUBLISH_ONLY | Dry-run: $DRY_RUN | Platforms: $PUBLISH_PLATFORMS"

if [ "$PUBLISH_ONLY" = false ]; then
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
else
    echo "Skipping build (--publish-only); reusing existing JARs from previous build."
fi

if [ "$DO_PUBLISH" = true ]; then
    echo "Publishing ${#VERSIONS[@]} MC version(s) (platforms: $PUBLISH_PLATFORMS)..."
    echo "    (One Gradle session per MC version so 26.x uses Java 25.)"
    for ver in "${VERSIONS[@]}"; do
        if ! publish_version "$ver"; then
            echo ""
            echo "[!] Publish MC $ver failed"
            if [ "$CONTINUE_ON_ERROR" = false ]; then
                exit 1
            fi
        fi
    done
fi

echo "Done. JAR format: horizonui-[loader]-[mod_version]+[mc].jar"
echo "Local test JARs: $COLLECT_DIR"
echo "Publish later with: ./release.sh --publish"
echo "Publish without rebuild: ./release.sh --publish-only --platforms=modrinth,github"
echo "Resume from 26.x: ./release.sh --publish-only 26.1 && ./release.sh --publish-only 26.2"
echo "Platform filter: ./release.sh --publish --platforms=modrinth,github"
