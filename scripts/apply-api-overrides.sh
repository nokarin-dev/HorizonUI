#!/usr/bin/env bash
# Apply version-specific McCompat shims for Stonecutter MC nodes.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

copy_template() {
    local template="$1"
    local ver="$2"
    local dest="$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/utils/McCompat.java"
    mkdir -p "$(dirname "$dest")"
    cp -f "$ROOT/common/versions/${template}/src/main/java/org/nokarin/horizonui/utils/McCompat.java" "$dest"
    echo "  → common/$ver McCompat ($template)"
}

patch_input_file() {
    local src="$1"
    local dest="$2"
    python3 "$ROOT/scripts/patch-input-api.py" "$src" "$dest"
}

echo "Applying McCompat overrides..."
for ver in 1.21.3 1.21.4; do copy_template "_template_1.21.2+" "$ver"; done
for ver in 1.21.5; do copy_template "_template_1.21.5+" "$ver"; done
for ver in 1.21.6; do copy_template "_template_1.21.6+" "$ver"; done
for ver in 1.21.10; do copy_template "_template_1.21.10+" "$ver"; done
for ver in 26.1 26.2 26.3; do copy_template "_template_26.1+" "$ver"; done

VER=1.21.11
TEMPLATE="_template_1.21.10+"
SRC="$ROOT/common/versions/${TEMPLATE}/src/main/java/org/nokarin/horizonui/utils/McCompat.java"
DEST="$ROOT/common/versions/${VER}/src/main/java/org/nokarin/horizonui/utils/McCompat.java"
mkdir -p "$(dirname "$DEST")"
sed -e 's/net\.minecraft\.resources\.ResourceLocation/net.minecraft.resources.Identifier/g' \
    -e 's/ResourceLocation/Identifier/g' "$SRC" >"$DEST"
echo "  → common/$VER McCompat (Identifier)"

IDENT_FILES=(
    core/gui/button/ImageButton.java
    core/gui/button/TextIconButton.java
    core/gui/widget/ImageWidget.java
    core/gui/widget/VersionInfoWidget.java
    core/gui/screens/TitleScreen.java
    core/config/screen/ConfigScreen.java
    core/config/screen/ConfigThumb.java
    core/background/BackgroundRenderer.java
    core/background/cache/BackgroundCache.java
    core/rpc/DiscordRpc.java
    utils/GfxBlit.java
)

for rel in "${IDENT_FILES[@]}"; do
    src="$ROOT/common/src/main/java/org/nokarin/horizonui/$rel"
    dest="$ROOT/common/versions/${VER}/src/main/java/org/nokarin/horizonui/$rel"
    [ -f "$src" ] || continue
    mkdir -p "$(dirname "$dest")"
    sed -e 's/import net\.minecraft\.resources\.ResourceLocation;/import net.minecraft.resources.Identifier;/g' \
        -e 's/ResourceLocation/Identifier/g' \
        -e 's/\.location()/.identifier()/g' "$src" >"$dest"
    echo "  → common/$VER $rel (Identifier)"
done

for VER in 26.1 26.2 26.3; do
    for rel in "${IDENT_FILES[@]}"; do
        src="$ROOT/common/src/main/java/org/nokarin/horizonui/$rel"
        dest="$ROOT/common/versions/${VER}/src/main/java/org/nokarin/horizonui/$rel"
        [ -f "$src" ] || continue
        mkdir -p "$(dirname "$dest")"
        sed -e 's/import net\.minecraft\.resources\.ResourceLocation;/import net.minecraft.resources.Identifier;/g' \
            -e 's/ResourceLocation/Identifier/g' \
            -e 's/\.location()/.identifier()/g' "$src" >"$dest"
        echo "  → common/$VER $rel (Identifier)"
    done
done

INPUT_FILES=(
    core/config/screen/ConfigScreen.java
    core/gui/screens/AgreementPopupScreen.java
    core/gui/widget/AnimatedWidget.java
    core/gui/widget/ImageWidget.java
    core/gui/widget/VersionInfoWidget.java
    core/gui/button/TextButton.java
    core/gui/button/TextIconButton.java
)

for ver in 1.21.10 1.21.11 26.1 26.2 26.3; do
    for rel in "${INPUT_FILES[@]}"; do
        src="$ROOT/common/src/main/java/org/nokarin/horizonui/$rel"
        if [ "$ver" = "1.21.11" ] || [ "$ver" = "26.1" ] || [ "$ver" = "26.2" ] || [ "$ver" = "26.3" ]; then
            ident_src="$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/$rel"
            for ident_rel in "${IDENT_FILES[@]}"; do
                if [ "$ident_rel" = "$rel" ] && [ -f "$ident_src" ]; then
                    src="$ident_src"
                    break
                fi
            done
        fi
        patch_input_file "$src" "$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/$rel"
        echo "  → common/$ver $rel (input API)"
    done
    src="$ROOT/common/src/main/java/org/nokarin/horizonui/utils/WindowTitleManager.java"
    dest="$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/utils/WindowTitleManager.java"
    mkdir -p "$(dirname "$dest")"
    sed -e 's/ || screen instanceof ReceivingLevelScreen//' "$src" >"$dest"
    echo "  → common/$ver WindowTitleManager"
done

# 1.21.11 / 26.x: Util moved to net.minecraft.util; AbstractButton uses renderContents
for VER in 1.21.11 26.1 26.2 26.3; do
for rel in core/gui/screens/TitleScreen.java core/gui/screens/AgreementPopupScreen.java; do
    dest="$ROOT/common/versions/${VER}/src/main/java/org/nokarin/horizonui/$rel"
    [ -f "$dest" ] || continue
    sed -i 's/import net\.minecraft\.Util;/import net.minecraft.util.Util;/g' "$dest"
    echo "  → common/$VER $rel (Util)"
done
img_btn="$ROOT/common/versions/${VER}/src/main/java/org/nokarin/horizonui/core/gui/button/ImageButton.java"
if [ "$VER" = "1.21.11" ] && [ -f "$img_btn" ]; then
    sed -i 's/protected void renderWidget(/protected void renderContents(/g' "$img_btn"
    echo "  → common/$VER core/gui/button/ImageButton.java (renderContents)"
fi
done

echo "Applying MC 26.x render API patches..."
MIXIN_FILES=(
    mixin/common/client/ScreenMixin.java
    mixin/common/client/TitleScreenMixin.java
    mixin/common/client/UIInterceptorMixin.java
)
for ver in 26.1 26.2 26.3; do
    while IFS= read -r -d '' file; do
        python3 "$ROOT/scripts/patch-26-render-api.py" "$file" "$file"
    done < <(find "$ROOT/common/versions/${ver}/src/main/java" -name '*.java' -print0)
    echo "  → common/$ver render API (sources)"

    src="$ROOT/common/src/main/java/org/nokarin/horizonui/core/background/BackgroundBuilder.java"
    dest="$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/core/background/BackgroundBuilder.java"
    mkdir -p "$(dirname "$dest")"
    python3 "$ROOT/scripts/patch-26-render-api.py" "$src" "$dest"
    sed -i 's/import net\.minecraft\.resources\.ResourceLocation;/import net.minecraft.resources.Identifier;/g' "$dest" 2>/dev/null || true
    sed -i 's/ResourceLocation/Identifier/g' "$dest"
  echo "  → common/$ver BackgroundBuilder"

    for rel in "${MIXIN_FILES[@]}"; do
        src="$ROOT/common/src/main/java/org/nokarin/horizonui/$rel"
        dest="$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/$rel"
        mkdir -p "$(dirname "$dest")"
        python3 "$ROOT/scripts/patch-26-render-api.py" "$src" "$dest"
        echo "  → common/$ver $rel (26.x mixin)"
    done

    EXTRA_26_SRC=(
        core/config/screen/ConfigUi.java
    )
    for rel in "${EXTRA_26_SRC[@]}"; do
        src="$ROOT/common/src/main/java/org/nokarin/horizonui/$rel"
        dest="$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/$rel"
        mkdir -p "$(dirname "$dest")"
        python3 "$ROOT/scripts/patch-26-render-api.py" "$src" "$dest"
        echo "  → common/$ver $rel (26.x extra)"
    done

    for rel in core/gui/button/ImageButton.java; do
        file="$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/$rel"
        [ -f "$file" ] || continue
        sed -i 's/extractWidgetRenderState/extractContents/g' "$file"
        echo "  → common/$ver $rel (extractContents)"
    done
done

echo "Applying MC 26.2 GUI API patches..."
EXTRA_26_2_GUI=(
    utils/GameUtils.java
    mixin/common/client/MinecraftSetScreenMixin.java
    mixin/common/client/MinecraftWindowTitleMixin.java
)
for ver in 26.2 26.3; do
while IFS= read -r -d '' file; do
    python3 "$ROOT/scripts/patch-26.2-gui-api.py" "$file" "$file"
done < <(find "$ROOT/common/versions/${ver}/src/main/java" -name '*.java' -print0 2>/dev/null || true)
echo "  → common/$ver GUI API (sources)"

for rel in "${EXTRA_26_2_GUI[@]}"; do
    src="$ROOT/common/src/main/java/org/nokarin/horizonui/$rel"
    dest="$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/$rel"
    [ -f "$src" ] || continue
    mkdir -p "$(dirname "$dest")"
    python3 "$ROOT/scripts/patch-26.2-gui-api.py" "$src" "$dest"
    echo "  → common/$ver $rel (26.2 GUI)"
done

fabric_gui_src="$ROOT/fabric/src/main/java/org/nokarin/horizonui/fabric/HorizonUIFabric.java"
fabric_gui_dest="$ROOT/fabric/versions/${ver}/src/main/java/org/nokarin/horizonui/fabric/HorizonUIFabric.java"
if [ -f "$fabric_gui_src" ]; then
    mkdir -p "$(dirname "$fabric_gui_dest")"
    python3 "$ROOT/scripts/patch-26.2-gui-api.py" "$fabric_gui_src" "$fabric_gui_dest"
    echo "  → fabric/$ver HorizonUIFabric (26.2 GUI)"
fi
done

FORGE_EB7="$ROOT/forge/versions/1.21.11/src/main/java/org/nokarin/horizonui/forge/HorizonUIForge.java"
for ver in 1.21.6 1.21.10 26.1 26.2 26.3; do
    dest="$ROOT/forge/versions/${ver}/src/main/java/org/nokarin/horizonui/forge/HorizonUIForge.java"
    mkdir -p "$(dirname "$dest")"
    cp -f "$FORGE_EB7" "$dest"
    if [[ "$ver" == 26.* ]]; then
        sed -i 's/ModList\.get()\.getMods()/ModList.getMods()/g' "$dest"
        sed -i 's/setObfuscationContext("searge")/setObfuscationContext("official")/g' "$dest"
    fi
    echo "  → forge/$ver HorizonUIForge (EventBus 7)"
done

NEOFORGE_DIST="$ROOT/neoforge/versions/1.21.11/src/main/java/org/nokarin/horizonui/neoforge/HorizonUINeoForge.java"
for ver in 1.21.10 26.1 26.2 26.3; do
    dest="$ROOT/neoforge/versions/${ver}/src/main/java/org/nokarin/horizonui/neoforge/HorizonUINeoForge.java"
    mkdir -p "$(dirname "$dest")"
    cp -f "$NEOFORGE_DIST" "$dest"
    if [[ "$ver" == 26.* ]]; then
        sed -i 's/setObfuscationContext("searge")/setObfuscationContext("official")/g' "$dest"
    fi
    echo "  → neoforge/$ver HorizonUINeoForge (FMLEnvironment.getDist)"
done

echo "Syncing JavaRuntime for legacy updaters (1.20.x)..."
JAVA_RUNTIME_SRC="$ROOT/common/src/main/java/org/nokarin/horizonui/utils/JavaRuntime.java"
for ver in 1.20.1 1.20.2 1.20.4 1.20.6; do
    dest="$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/utils/JavaRuntime.java"
    mkdir -p "$(dirname "$dest")"
    cp -f "$JAVA_RUNTIME_SRC" "$dest"
    downloader="$ROOT/common/versions/${ver}/src/main/java/org/nokarin/horizonui/updater/downloader/MavenJarDownloader.java"
    if [ -f "$downloader" ]; then
        if ! grep -q 'import org.nokarin.horizonui.utils.JavaRuntime;' "$downloader"; then
            sed -i 's/import org.nokarin.horizonui.core.Constants;/import org.nokarin.horizonui.core.Constants;\nimport org.nokarin.horizonui.utils.JavaRuntime;/' "$downloader"
        fi
        sed -i 's/"java", "-jar", jarFile.getAbsolutePath()/JavaRuntime.binary(), "-jar", jarFile.getAbsolutePath()/' "$downloader"
        echo "  → common/$ver MavenJarDownloader (JavaRuntime)"
    fi
done

chmod +x "$ROOT/scripts/apply-api-overrides.sh"
echo "Done."
