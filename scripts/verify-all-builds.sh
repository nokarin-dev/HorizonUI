#!/usr/bin/env bash
# Build all MC versions in ONE Gradle session (fast), then report pass/fail per version.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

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

VERSIONS=(1.20.1 1.20.2 1.20.4 1.20.6 1.21.1 1.21.3 1.21.4 1.21.5 1.21.6 1.21.10 1.21.11 26.1 26.2 26.3)

MOD_VER="$(grep '^version_id=' gradle.properties | cut -d= -f2)"
MOD_STATE="$(grep '^version_label=' gradle.properties | cut -d= -f2)"

echo "=== HorizonUI build verification (per MC version) ==="
echo "Tip: first run downloads MC/Forge/NeoForge — can take 30–60 min total."
echo "     Forge configure on a new version shows little output for 10–20 min — normal."
echo "     Loom remap temp files use: $ROOT/build/tmp (not /tmp)."
echo ""

export TMPDIR="${ROOT}/build/tmp"
export HORIZONUI_BUILD_TMP="${ROOT}/build/tmp"
mkdir -p "$TMPDIR"
rm -f "$TMPDIR"/loom-remapJar-* /tmp/loom-remapJar-* 2>/dev/null || true

"$ROOT/scripts/apply-api-overrides.sh"

# Build everything; keep going if one version fails
"$ROOT/release.sh" --continue || true

echo ""
echo "=== Per-version results ==="
PASSED=()
FAILED=()

for ver in "${VERSIONS[@]}"; do
    loaders="${VERSION_LOADERS[$ver]}"
    missing=()
    for loader in $loaders; do
        jar="$ROOT/build/release/horizonui-${loader}-${MOD_VER}-${MOD_STATE}+${ver}.jar"
        if [ ! -f "$jar" ]; then
            missing+=("$loader")
        fi
    done
    if [ ${#missing[@]} -eq 0 ]; then
        printf "MC %-7s OK   (%s)\n" "$ver" "$loaders"
        PASSED+=("$ver")
    else
        printf "MC %-7s FAIL missing: %s\n" "$ver" "${missing[*]}"
        FAILED+=("$ver")
    fi
done

echo ""
echo "Passed (${#PASSED[@]}): ${PASSED[*]:-none}"
echo "Failed (${#FAILED[@]}): ${FAILED[*]:-none}"
[ ${#FAILED[@]} -eq 0 ]
