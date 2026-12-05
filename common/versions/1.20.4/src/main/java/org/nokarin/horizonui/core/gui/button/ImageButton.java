/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.button;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.systems.RenderSystem;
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
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, externalOpacity);

            graphics.blit(this.texture, this.getX(), this.getY(), 0, 0, this.width, this.height, this.iconWidth, this.iconHeight);

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();

            if (this.isHoveredOrFocused() && tooltip != null && !tooltip.isEmpty()) {
                graphics.renderComponentTooltip(Minecraft.getInstance().font, tooltip, mouseX, mouseY);
            }
        }
    }

    public void setExternalOpacity(float opacity) {
        this.externalOpacity = opacity;
    }
}