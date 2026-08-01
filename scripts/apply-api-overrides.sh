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

INPUT_FILES=(
    core/config/screen/ConfigScreen.java
    core/gui/screens/AgreementPopupScreen.java
    core/gui/widget/AnimatedWidget.java
    core/gui/widget/ImageWidget.java
    core/gui/widget/VersionInfoWidget.java
    core/gui/button/TextButton.java
    core/gui/button/TextIconButton.java
)

for ver in 1.21.10 1.21.11; do
    for rel in "${INPUT_FILES[@]}"; do
        src="$ROOT/common/src/main/java/org/nokarin/horizonui/$rel"
        if [ "$ver" = "1.21.11" ]; then
            ident_src="$ROOT/common/versions/1.21.11/src/main/java/org/nokarin/horizonui/$rel"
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

# 1.21.11: Util moved to net.minecraft.util; AbstractButton uses renderContents
VER=1.21.11
for rel in core/gui/screens/TitleScreen.java core/gui/screens/AgreementPopupScreen.java; do
    dest="$ROOT/common/versions/${VER}/src/main/java/org/nokarin/horizonui/$rel"
    [ -f "$dest" ] || continue
    sed -i 's/import net\.minecraft\.Util;/import net.minecraft.util.Util;/g' "$dest"
    echo "  → common/$VER $rel (Util)"
done
img_btn="$ROOT/common/versions/${VER}/src/main/java/org/nokarin/horizonui/core/gui/button/ImageButton.java"
if [ -f "$img_btn" ]; then
    sed -i 's/protected void renderWidget(/protected void renderContents(/g' "$img_btn"
    echo "  → common/$VER core/gui/button/ImageButton.java (renderContents)"
fi

FORGE_EB7="$ROOT/forge/versions/1.21.11/src/main/java/org/nokarin/horizonui/forge/HorizonUIForge.java"
for ver in 1.21.6 1.21.10; do
    dest="$ROOT/forge/versions/${ver}/src/main/java/org/nokarin/horizonui/forge/HorizonUIForge.java"
    mkdir -p "$(dirname "$dest")"
    cp -f "$FORGE_EB7" "$dest"
    echo "  → forge/$ver HorizonUIForge (EventBus 7)"
done

NEOFORGE_DIST="$ROOT/neoforge/versions/1.21.11/src/main/java/org/nokarin/horizonui/neoforge/HorizonUINeoForge.java"
for ver in 1.21.10; do
    dest="$ROOT/neoforge/versions/${ver}/src/main/java/org/nokarin/horizonui/neoforge/HorizonUINeoForge.java"
    mkdir -p "$(dirname "$dest")"
    cp -f "$NEOFORGE_DIST" "$dest"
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
