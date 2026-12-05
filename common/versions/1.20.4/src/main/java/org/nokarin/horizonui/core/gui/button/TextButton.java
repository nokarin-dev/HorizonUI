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

import org.jetbrains.annotations.NotNull;

public class TextButton extends Button {
    private final TextAlign alignment;
    private float externalOpacity = 1.0f;

    public TextButton(int x, int y, int width, int height, Component message, OnPress onPress, TextAlign align) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.alignment = align;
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

        if (isHoveredOrFocused()) {
            graphics.fill(getX(), getY(), getX() + width, getY() + height, 0x80000000); // semi-transparent black
        }

        // Limit width: prevent overflow
        int maxTextWidth = this.getWidth() - 8;
        String rawText = this.getMessage().getString();
        String trimmedText = font.plainSubstrByWidth(rawText, maxTextWidth);
        int textWidth = font.width(trimmedText);

        int textX = switch (alignment) {
            case LEFT -> this.getX() + 4;
            case RIGHT -> this.getX() + this.getWidth() - textWidth - 4;
            case CENTER -> this.getX() + (this.getWidth() - textWidth) / 2;
        };

        int textY = this.getY() + (this.getHeight() - 8) / 2;

        if (!trimmedText.equals(rawText) && trimmedText.length() > 3) {
            trimmedText = trimmedText.substring(0, trimmedText.length() - 3) + "...";
        }

        graphics.drawString(font, trimmedText, textX, textY, textColor);
    }

    public void setExternalOpacity(float opacity) {
        this.externalOpacity = opacity;
    }
}
