/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.button;

import org.nokarin.horizonui.utils.McCompat;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.nokarin.horizonui.utils.GfxBlit;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ImageButton extends Button {
    private final ResourceLocation texture;
    private final int iconWidth;
    private final int iconHeight;
    private final List<Component> tooltip;
    private float externalOpacity = 1.0f;

    public ImageButton(int x, int y, int width, int height, ResourceLocation texture, OnPress onClick, List<Component> tooltip) {
        super(x, y, width, height, Component.empty(), onClick, DEFAULT_NARRATION);
        this.texture = texture;
        this.iconWidth = width;
        this.iconHeight = height;
        this.tooltip = tooltip;
    }

    public ImageButton(int x, int y, int width, int height, ResourceLocation texture, OnPress onClick, Component tooltip) {
        this(x, y, width, height, texture, onClick, List.of(tooltip));
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if(this.visible) {
            McCompat.enableBlend();
            McCompat.defaultBlendFunc();
            McCompat.setShaderColor(1.0F, 1.0F, 1.0F, externalOpacity);

            GfxBlit.blitRegion(graphics, this.texture, this.getX(), this.getY(),
                    this.width, this.height, this.iconWidth, this.iconHeight);

            McCompat.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            McCompat.disableBlend();

            if (this.isHoveredOrFocused() && tooltip != null && !tooltip.isEmpty()) {
                McCompat.renderTooltip(graphics, Minecraft.getInstance().font, tooltip, mouseX, mouseY);
            }
        }
    }

    public void setExternalOpacity(float opacity) {
        this.externalOpacity = opacity;
    }
}