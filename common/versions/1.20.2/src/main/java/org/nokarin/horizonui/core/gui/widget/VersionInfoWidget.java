/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.widget;

import com.mojang.blaze3d.systems.RenderSystem;
import org.nokarin.horizonui.core.Constants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.NotNull;

public class VersionInfoWidget extends AbstractWidget {
    private final ResourceLocation texture;
    private final float scale;
    private float externalOpacity = 1.0f;

    public VersionInfoWidget(int x, int y, int width, int height, ResourceLocation texture, float scale) {
        super(x, y, width, height, Component.empty());
        this.texture = texture;
        this.scale = scale;
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        Minecraft mc = Minecraft.getInstance();
        int baseColor = this.active ? 0xFFFFFF : 0xA0A0A0;
        int alpha = Math.min(255, Math.max(0, (int)(externalOpacity * 255)));
        int textColor = (alpha << 24) | (baseColor & 0xFFFFFF);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, externalOpacity);

        graphics.blit(texture, this.getX(), this.getY(), 0, 0, this.getWidth(), this.getHeight(), this.getWidth(), this.getHeight());

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();

        graphics.pose().pushPose();
        graphics.pose().translate(this.getX(), this.getY(), 0);
        graphics.pose().scale(scale, scale, 0);

        String nekouiT = "HorizonUI: Java Edition";
        String versionT = "HorizonUI " + Constants.VERSION_ID;

        int nekouiX = (int) ((this.getWidth() / 2.0f - mc.font.width(nekouiT) / 2.0f) / scale);
        int nekouiY = (int) ((this.getHeight() / 2.0f - mc.font.lineHeight / 2.0f) / scale);

        int versionX = (int) ((this.getWidth() / 2.0f - mc.font.width(versionT) / 2.0f) / scale);
        int versionY = (int) ((this.getHeight() / 2.0f - mc.font.lineHeight / 2.0f) / scale);

        graphics.drawString(mc.font, nekouiT, nekouiX - 8, nekouiY + 2, textColor);
        graphics.drawString(mc.font, versionT, versionX - 29, versionY + 16, textColor);
        graphics.pose().popPose();
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput narrationElementOutput) { }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return false;
    }

    @Override
    public void playDownSound(@NotNull SoundManager soundManager) { }

    public void setExternalOpacity(float opacity) {
        this.externalOpacity = opacity;
    }
}