#!/usr/bin/env bash
# Sync Stonecutter per-version gradle.properties from mc/* git branches.
# Source code is unified in */src — only MC/loader dependency pins differ per version.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

declare -A BRANCH_FOR=(
  [1.20.1]=mc/1.20.1
  [1.20.2]=mc/1.20.2
  [1.20.4]=mc/1.20.4
  [1.20.6]=mc/1.20.6
  [1.21.3]=mc/1.21.2
  [1.21.4]=mc/1.21.4
  [1.21.5]=mc/1.21.5
  [1.21.6]=mc/1.21.6
  [1.21.10]=mc/1.21.10
  [1.21.11]=mc/1.21.11
)

PROP_KEYS=(
  minecraft_version minecraft_supported_version
  fabric_loader_version_range fabric_game_version_range fabric_api_version fabric_loader_version
  fml_version_range forge_version forge_game_version_range forge_loader_version_range
  neofml_version_range neoforge_version neoforge_game_version_range neoforge_loader_version_range
  quilt_loader_version quilt_api_version quilt_fabric_api_version quilt_game_version_range quilt_loader_version_range
  mod_menu enabled_platforms
)

extract_version_props() {
  local branch="$1" dest="$2"
  mkdir -p "$(dirname "$dest")"
  local tmp
  tmp="$(git show "$branch:gradle.properties")"
  : >"$dest"
  for key in "${PROP_KEYS[@]}"; do
    echo "$tmp" | grep "^${key}=" >>"$dest" || true
  done
}

echo "Syncing Stonecutter version properties from git branches..."
for ver in "${!BRANCH_FOR[@]}"; do
  branch="origin/${BRANCH_FOR[$ver]}"
  echo "  → MC $ver ($branch)"

  extract_version_props "$branch" "$ROOT/versions/${ver}/gradle.properties"

  for module in common fabric forge neoforge; do
    if ! git cat-file -e "$branch:${module}/build.gradle" 2>/dev/null; then
      continue
    fi
    extract_version_props "$branch" "$ROOT/${module}/versions/${ver}/gradle.properties"
  done
done

echo "Applying API 1.21.2+ McCompat overrides..."
"$ROOT/scripts/apply-api-1.21.2-overrides.sh"

echo "Done. (Source overrides are not synced — use common/src with McCompat shims.)"
