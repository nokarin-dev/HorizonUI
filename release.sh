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
CURSEFORGE_BUILD=false
TARGET_VERSION=""
FROM_VERSION=""
NO_CLEAN=false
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
        --curseforge-build) CURSEFORGE_BUILD=true ;;
        --build-only) DO_PUBLISH=false; PUBLISH_ONLY=false ;;
        --no-clean) NO_CLEAN=true ;;
        --from-version=*) FROM_VERSION="${arg#--from-version=}" ;;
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
    [26.3]="fabric forge neoforge"
)

ALL_VERSIONS=(1.20.1 1.20.2 1.20.4 1.20.6 1.21.1 1.21.3 1.21.4 1.21.5 1.21.6 1.21.10 1.21.11 26.1 26.2 26.3)

versions_from() {
    local start="$1"
    local -a result=()
    local found=false
    for ver in "${ALL_VERSIONS[@]}"; do
        if [ "$ver" = "$start" ] || [ "$found" = true ]; then
            found=true
            result+=("$ver")
        fi
    done
    if [ "$found" = false ]; then
        echo "[!] Unknown --from-version: $start" >&2
        exit 1
    fi
    printf '%s\n' "${result[@]}"
}

resolve_versions() {
    if [ -n "$FROM_VERSION" ] && [ -n "$TARGET_VERSION" ]; then
        echo "[!] Use either a single version argument or --from-version=VER, not both." >&2
        exit 1
    fi
    if [ -n "$FROM_VERSION" ]; then
        mapfile -t VERSIONS < <(versions_from "$FROM_VERSION")
    elif [ -n "$TARGET_VERSION" ]; then
        VERSIONS=("$TARGET_VERSION")
    else
        VERSIONS=("${ALL_VERSIONS[@]}")
    fi
}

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
    # Canonical release names only (horizonui-{loader}-{version}+{mc}.jar).
    find "$SCRIPT_DIR" -path '*/versions/*/build/libs/horizonui-*-*+*.jar' \
        ! -name '*-thin.jar' \
        ! -name '*-cf.jar' \
        -exec cp -f {} "$COLLECT_DIR/" \;
    echo "Collected JARs → $COLLECT_DIR"
    ls -1 "$COLLECT_DIR"/*.jar 2>/dev/null || true
}

needs_curseforge_build() {
    if [ "$CURSEFORGE_BUILD" = true ]; then
        return 0
    fi
    if [ "$DO_PUBLISH" = false ]; then
        return 1
    fi
    if [ "$PUBLISH_PLATFORMS" = "all" ]; then
        return 0
    fi
    local -a platforms=()
    IFS=',' read -r -a platforms <<< "$PUBLISH_PLATFORMS"
    for platform in "${platforms[@]}"; do
        platform="$(echo "$platform" | tr '[:upper:]' '[:lower:]' | xargs)"
        case "$platform" in
            curseforge|curse) return 0 ;;
        esac
    done
    return 1
}

log_curseforge_build_plan() {
    if needs_curseforge_build; then
        echo "CurseForge build: enabled for MC version(s): ${VERSIONS[*]}"
        if [ -n "$FROM_VERSION" ]; then
            echo "  (1.20.x *-cf.jar are not rebuilt; reuse existing JARs from the earlier full build.)"
        fi
        return 0
    fi
    if [ "$DO_PUBLISH" = false ]; then
        echo "CurseForge build: skipped (not publishing; add --publish or run --curseforge-build --build-only)"
    elif [ "$PUBLISH_PLATFORMS" != "all" ]; then
        echo "CurseForge build: skipped (PUBLISH_PLATFORMS=${PUBLISH_PLATFORMS} — no curseforge)"
        echo "  Use --platforms=all or include curseforge to build *-cf.jar"
    fi
}

clean_artifact_libs() {
    echo "Cleaning old release JARs (build/release + */versions/*/build/libs)..."
    rm -rf "$COLLECT_DIR"
    mkdir -p "$COLLECT_DIR"
    find "$SCRIPT_DIR" -path '*/versions/*/build/libs' -type d -print0 | while IFS= read -r -d '' libs_dir; do
        rm -f "$libs_dir"/*.jar 2>/dev/null || true
    done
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
    local distribution_channel="${GRADLE_DISTRIBUTION_CHANNEL:-}"

    if [ ${#tasks[@]} -eq 0 ]; then
        echo "[!] No tasks to run"
        exit 1
    fi

    if [ "$DRY_RUN" = true ]; then
        if [ -n "$distribution_channel" ]; then
            echo "[dry-run] ./gradlew -PdistributionChannel=${distribution_channel} ${tasks[*]}"
        else
            echo "[dry-run] ./gradlew ${tasks[*]}"
        fi
        return 0
    fi

    cd "$SCRIPT_DIR"
    mkdir -p "$JAVA_TMP"
    export TMPDIR="$JAVA_TMP"
    export HORIZONUI_BUILD_TMP="$JAVA_TMP"
    export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=${JAVA_TMP}"
    local -a gradle_args=(
        --no-daemon
        --configure-on-demand
        --console=plain
        --max-workers=1
        -I "$SCRIPT_DIR/gradle/loom-tmpdir.init.gradle"
        "-Djava.io.tmpdir=${JAVA_TMP}"
    )
    if [ -n "$distribution_channel" ]; then
        gradle_args+=("-PdistributionChannel=${distribution_channel}")
        # Channel changes sources and output name (*-cf.jar); avoid stale UP-TO-DATE skips.
        gradle_args+=(--rerun-tasks)
    fi
    if [ "$CONTINUE_ON_ERROR" = true ]; then
        gradle_args+=(--continue)
    fi
    ./gradlew "${gradle_args[@]}" "${tasks[@]}"
}

build_version_curseforge() {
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
    echo "── MC $ver (CurseForge / no-updater) ──"
    rm -f "$JAVA_TMP"/loom-remapJar-* 2>/dev/null || true
    local prev_channel="${GRADLE_DISTRIBUTION_CHANNEL:-}"
    GRADLE_DISTRIBUTION_CHANNEL=curseforge
    for loader in $loaders; do
        echo "  → $loader"
        local task
        task="$(artifact_task_for_version "$ver")"
        if ! run_gradle ":${loader}:${ver}:${task}"; then
            GRADLE_DISTRIBUTION_CHANNEL="$prev_channel"
            return 1
        fi
    done
    GRADLE_DISTRIBUTION_CHANNEL="$prev_channel"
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

resolve_versions

echo "=== HorizonUI release: ${VERSIONS[*]} ==="
echo "Publish: $DO_PUBLISH | Publish-only: $PUBLISH_ONLY | Dry-run: $DRY_RUN | Platforms: $PUBLISH_PLATFORMS | No-clean: $NO_CLEAN"
log_curseforge_build_plan

if [ "$PUBLISH_ONLY" = false ]; then
    if [ "$DRY_RUN" = false ]; then
        if [ "$NO_CLEAN" = true ]; then
            echo "Skipping clean (--no-clean); keeping existing JARs from earlier builds."
            mkdir -p "$COLLECT_DIR"
        else
            clean_artifact_libs
        fi
    else
        echo "[dry-run] Would clean $COLLECT_DIR and */versions/*/build/libs/*.jar"
    fi

    mapfile -t BUILD < <(build_tasks "${VERSIONS[@]}")
    if [ "$CURSEFORGE_BUILD" = false ]; then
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
        echo "Skipping default build (--curseforge-build); building CurseForge variants only."
    fi

    if needs_curseforge_build; then
        echo ""
        echo "Building CurseForge variants (updater stripped, *-cf.jar)..."
        if [ "$DRY_RUN" = true ]; then
            for ver in "${VERSIONS[@]}"; do
                build_version_curseforge "$ver"
            done
        elif [ ${#VERSIONS[@]} -eq 1 ]; then
            build_version_curseforge "${VERSIONS[0]}"
        else
            for ver in "${VERSIONS[@]}"; do
                if ! build_version_curseforge "$ver"; then
                    echo ""
                    echo "[!] CurseForge build MC $ver failed"
                    if [ "$CONTINUE_ON_ERROR" = false ]; then
                        exit 1
                    fi
                fi
            done
        fi
    else
        echo ""
        echo "Skipping CurseForge variant build (see plan above)."
    fi
else
    echo "Skipping build (--publish-only); reusing existing JARs from previous build."
fi

if [ "$DO_PUBLISH" = true ]; then
    local_publish_versions=("${VERSIONS[@]}")
    if [ "$PUBLISH_ONLY" = true ] && [ -z "$TARGET_VERSION" ] && [ -z "$FROM_VERSION" ]; then
        local_publish_versions=("${ALL_VERSIONS[@]}")
    fi
    echo "Publishing ${#local_publish_versions[@]} MC version(s) (platforms: $PUBLISH_PLATFORMS)..."
    echo "    (One Gradle session per MC version so 26.x uses Java 25.)"
    for ver in "${local_publish_versions[@]}"; do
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
echo "Resume build from 1.21.1 (keep 1.20.x JARs): ./release.sh --no-clean --from-version=1.21.1"
echo "Resume CF build from 1.21.1: ./release.sh --no-clean --from-version=1.21.1 --curseforge-build --build-only"
echo "Publish all after resume: ./release.sh --publish-only"
echo "CurseForge only: ./release.sh --curseforge-build --build-only 26.2"
echo "CurseForge publish: ./release.sh --publish --platforms=curseforge 26.2"
echo "Resume from 26.x: ./release.sh --publish-only 26.1 && ./release.sh --publish-only 26.2"
echo "Platform filter: ./release.sh --publish --platforms=modrinth,github"
