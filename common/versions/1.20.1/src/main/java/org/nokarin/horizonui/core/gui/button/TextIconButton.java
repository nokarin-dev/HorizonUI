/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.button;

import com.mojang.blaze3d.systems.RenderSystem;
import org.nokarin.horizonui.core.Constants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.NotNull;

public class TextIconButton extends Button {
    private final ResourceLocation icon;
    private final TextAlign alignment;
    private final float fontScale;
    private final Component message;
    private final int iconSize;
    private float hoverAlpha = 0f;
    private float externalOpacity = 1.0f;

    public TextIconButton(int x, int y, int width, int height, Component message, OnPress onPress, TextAlign align, ResourceLocation icon, float fontScale, int iconSize) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.message = message;
        this.alignment = align;
        this.icon = icon;
        this.fontScale = fontScale;
        this.iconSize = iconSize;
    }

    public TextIconButton(int x, int y, int width, int height, Component message, OnPress onPress, TextAlign align, ResourceLocation icon) {
        this(x, y, width, height, message, onPress, align, icon, 1.0f, 12);
    }

    public enum TextAlign {
        LEFT, CENTER, RIGHT
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        var font = Minecraft.getInstance().font;
        int baseColor = this.active ? 0xFFFFFF : 0xA0A0A0;
        int alpha = Math.min(255, Math.max(0, (int)(externalOpacity * 255)));
        int textColor = (alpha << 24) | (baseColor & 0xFFFFFF);

        float targetAlpha = isHoveredOrFocused() ? 0.6f : 0f;
        hoverAlpha += (targetAlpha - hoverAlpha) * 0.1f;

        int alphaInt = (int)(hoverAlpha * 255);
        graphics.fill(getX(), getY(), getX() + width, getY() + height, (alphaInt << 24));

        int iconOffset = 0;
        if (icon != null) {
            iconOffset = iconSize + 8;
            int iconY = this.getY() + (this.getHeight() - iconSize) / 2;

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, externalOpacity);

            graphics.blit(icon, this.getX() + 4, iconY, 0, 0, iconSize, iconSize, iconSize, iconSize);

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
        }

        String rawText = this.getMessage().getString();
        int maxTextWidth = (int) ((this.getWidth() - 8 - iconOffset) / fontScale);
        String trimmedText = font.plainSubstrByWidth(rawText, maxTextWidth);
        int textWidth = (int) (font.width(trimmedText) * fontScale);
        int textHeight = (int) (8 * fontScale);

        int textX = switch (alignment) {
            case LEFT -> this.getX() + 4 + iconOffset;
            case RIGHT -> this.getX() + this.getWidth() - textWidth - 4;
            case CENTER -> this.getX() + (this.getWidth() - textWidth) / 2;
        };

        int textY = this.getY() + (this.getHeight() - textHeight) / 2;

        if (!trimmedText.equals(rawText) && trimmedText.length() > 3) {
            trimmedText = trimmedText.substring(0, trimmedText.length() - 3) + "...";
        }

        if (message.getString().equalsIgnoreCase("MODS")) {
            int badgeX = getX() + 55;
            int badgeY = getY() + 4;

            graphics.drawString(font, String.valueOf(Constants.getModCount()), badgeX + 8, badgeY + 2, textColor);
        }

        graphics.pose().pushPose();
        graphics.pose().translate(textX, textY, 0);
        graphics.pose().scale(fontScale, fontScale, 0);
        graphics.drawString(font, trimmedText, 0, 0, textColor);
        graphics.pose().popPose();
    }

    public void setExternalOpacity(float opacity) {
        this.externalOpacity = opacity;
    }
}