/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.widget;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import org.nokarin.horizonui.utils.McCompat;

import org.nokarin.horizonui.core.Constants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.systems.RenderSystem;
import org.jetbrains.annotations.NotNull;
import org.nokarin.horizonui.utils.GfxBlit;

public class VersionInfoWidget extends AbstractWidget {
    private final Identifier texture;
    private final float scale;
    private float externalOpacity = 1.0f;

    public VersionInfoWidget(int x, int y, int width, int height, Identifier texture, float scale) {
        super(x, y, width, height, Component.empty());
        this.texture = texture;
        this.scale = scale;
    }

    @Override
    public void extractWidgetRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        int baseColor = this.active ? 0xFFFFFF : 0xA0A0A0;
        int alpha = Math.min(255, Math.max(0, (int)(externalOpacity * 255)));
        int textColor = (alpha << 24) | (baseColor & 0xFFFFFF);

        McCompat.enableBlend();
        McCompat.defaultBlendFunc();
        McCompat.setShaderColor(1.0F, 1.0F, 1.0F, externalOpacity);

        GfxBlit.blitRegion(graphics, texture, this.getX(), this.getY(),
                this.getWidth(), this.getHeight(), this.getWidth(), this.getHeight());

        McCompat.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        McCompat.disableBlend();

        McCompat.posePush(graphics);
        McCompat.poseTranslate(graphics, this.getX(), this.getY(), 0);
        McCompat.poseScale(graphics, scale, scale, 1.0f);

        String title = "HorizonUI: Java Edition";
        String version = "HorizonUI " + Constants.VERSION_ID;

        int titleX = (int) ((this.getWidth() / 2.0f - mc.font.width(title) / 2.0f) / scale);
        int titleY = (int) ((this.getHeight() / 2.0f - mc.font.lineHeight / 2.0f) / scale);

        int versionX = (int) ((this.getWidth() / 2.0f - mc.font.width(version) / 2.0f) / scale);
        int versionY = (int) ((this.getHeight() / 2.0f - mc.font.lineHeight / 2.0f) / scale);

        graphics.text(mc.font, title, titleX - 8, titleY + 2, textColor);
        graphics.text(mc.font, version, versionX - 29, versionY + 16, textColor);
        McCompat.posePop(graphics);
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput narrationElementOutput) { }

    @Override
  public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
    double d = event.x();
    double e = event.y();
    int i = event.button();

        return false;
    }

    @Override
    public void playDownSound(@NotNull SoundManager soundManager) { }

    public void setExternalOpacity(float opacity) {
        this.externalOpacity = opacity;
    }
}