#!/usr/bin/env bash
# Full-sync legacy mc/* branch sources into Stonecutter 1.20.x overrides (horizonui rebrand).
# 1.20.x uses branch-specific code; 1.21.x uses unified common/src + McCompat.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

declare -A BRANCH_FOR=(
  [1.20.1]=mc/1.20.1
  [1.20.2]=mc/1.20.2
  [1.20.4]=mc/1.20.4
  [1.20.6]=mc/1.20.6
)

rename_horizonui_content() {
  sed \
    -e 's/org\.nokarin\.nekoui/org.nokarin.horizonui/g' \
    -e 's/NekoUICommand/HorizonUICommand/g' \
    -e 's/NekoUIForge/HorizonUIForge/g' \
    -e 's/NekoUIFabric/HorizonUIFabric/g' \
    -e 's/NekoUINeoForge/HorizonUINeoForge/g' \
    -e 's/NekoUI/HorizonUI/g' \
    -e 's/nekoui\.mixins\.json/horizonui.mixins.json/g' \
    -e 's/assets\/nekoui/assets\/horizonui/g' \
    -e 's/"nekoui"/"horizonui"/g' \
    -e 's/=nekoui/=horizonui/g'
}

rename_horizonui_path() {
  local p="$1"
  p="${p//\/nekoui\//\/horizonui\/}"
  p="${p//nekoui\./horizonui.}"
  p="${p//NekoUICommand/HorizonUICommand}"
  p="${p//NekoUIForge/HorizonUIForge}"
  p="${p//NekoUIFabric/HorizonUIFabric}"
  p="${p//NekoUINeoForge/HorizonUINeoForge}"
  p="${p//NekoUI/HorizonUI}"
  p="${p//nekoui/horizonui}"
  echo "$p"
}

sync_module_all_sources() {
  local branch="$1" ver="$2" module="$3"
  local ref="origin/${branch}"

  git ls-tree -r --name-only "$ref" -- "${module}/src" 2>/dev/null | while read -r f; do
    [[ -z "$f" ]] && continue
    local rel="${f#${module}/src/}"
    rel="$(rename_horizonui_path "$rel")"
    local out="$ROOT/${module}/versions/${ver}/src/${rel}"
    mkdir -p "$(dirname "$out")"
    git show "$ref:$f" | rename_horizonui_content >"$out"
  done

  # Discord RPC disabled on 1.20.x (DiscordRpc excluded from base; legacy gamesdk not ported)
  rm -f "$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/core/rpc/DiscordRpc.java"
  rm -f "$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/core/rpc/intergrations/IPCListeners.java"

  for f in HorizonUI.java mixin/common/client/MinecraftCloseMixin.java; do
    local path="$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/$f"
    [ -f "$path" ] || continue
    sed -i 's/^[[:space:]]*DiscordRpc\.init();//' "$path"
    sed -i 's/^[[:space:]]*DiscordRpc\.shutdown();//' "$path"
    sed -i '/import org\.nokarin\.horizonui\.core\.rpc\.DiscordRpc;/d' "$path"
    sed -i '/import org\.nokarin\.horizonui\.core\.rpc\.intergrations\.IPCListeners;/d' "$path"
    sed -i '/public static final DiscordRpc DISCORD_RPC/d' "$path"
    sed -i 's/^[[:space:]]*DISCORD_RPC\.init(.*);//' "$path"
    sed -i 's/^[[:space:]]*DISCORD_RPC\.tick();//' "$path"
    sed -i 's/^[[:space:]]*DISCORD_RPC\.shutDown();//' "$path"
  done
}

echo "Full-syncing legacy sources (nekoui → horizonui)..."
for ver in "${!BRANCH_FOR[@]}"; do
  branch="${BRANCH_FOR[$ver]}"
  echo "  → MC $ver ($branch)"
  rm -rf "$ROOT/common/versions/${ver}/src" \
         "$ROOT/fabric/versions/${ver}/src" \
         "$ROOT/forge/versions/${ver}/src" \
         "$ROOT/neoforge/versions/${ver}/src"
  for module in common fabric forge neoforge; do
    if ! git cat-file -e "origin/${branch}:${module}/build.gradle" 2>/dev/null; then
      continue
    fi
    sync_module_all_sources "$branch" "$ver" "$module"
  done
done

echo "Done."
