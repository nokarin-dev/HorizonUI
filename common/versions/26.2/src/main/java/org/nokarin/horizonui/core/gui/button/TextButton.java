/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.button;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.NotNull;

public class TextButton extends AbstractWidget {
    private final OnPress onClick;
    private final TextAlign alignment;
    private float externalOpacity = 1.0f;

    private String cachedTrimmedText = "";
    private int cachedTextX = 0;
    private int cachedTextY = 0;
    private Component lastMessage = null;
    private int lastX, lastY, lastWidth, lastHeight;

    public TextButton(int x, int y, int width, int height, Component message, OnPress onClick, TextAlign align) {
        super(x, y, width, height, message);
        this.onClick = onClick;
        this.alignment = align;
    }

    public interface OnPress {
        void onPress(TextButton button);
    }

    public enum TextAlign {
        LEFT, CENTER, RIGHT
    }

    private void updateLayoutCache(Font font) {
        this.lastMessage = this.getMessage();
        this.lastX = this.getX();
        this.lastY = this.getY();
        this.lastWidth = this.getWidth();
        this.lastHeight = this.getHeight();

        int maxTextWidth = this.lastWidth - 8;
        String rawText = this.lastMessage.getString();
        String trimmedText = font.plainSubstrByWidth(rawText, maxTextWidth);

        if (!trimmedText.equals(rawText) && trimmedText.length() > 3) {
            trimmedText = trimmedText.substring(0, trimmedText.length() - 3) + "...";
        }
        this.cachedTrimmedText = trimmedText;

        int textWidth = font.width(this.cachedTrimmedText);
        this.cachedTextX = switch (alignment) {
            case LEFT -> this.lastX + 4;
            case RIGHT -> this.lastX + this.lastWidth - textWidth - 4;
            case CENTER -> this.lastX + (this.lastWidth - textWidth) / 2;
        };

        this.cachedTextY = this.lastY + (this.lastHeight - 8) / 2;
    }

    @Override
    public void extractWidgetRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        var font = Minecraft.getInstance().font;

        if (this.lastMessage != this.getMessage() || this.lastX != this.getX() ||
                this.lastY != this.getY() || this.lastWidth != this.getWidth() || this.lastHeight != this.getHeight()) {
            updateLayoutCache(font);
        }

        int baseColor = this.active ? 0xFFFFFF : 0xA0A0A0;
        int alpha = Math.min(255, Math.max(0, (int)(externalOpacity * 255)));
        int textColor = (alpha << 24) | (baseColor & 0xFFFFFF);

        if (isHoveredOrFocused()) {
            graphics.fill(getX(), getY(), getX() + width, getY() + height, 0x80000000);
        }

        graphics.text(font, this.cachedTrimmedText, this.cachedTextX, this.cachedTextY, textColor);
    }

    @Override
  public void onClick(MouseButtonEvent event, boolean doubled) {
    double mouseX = event.x();
    double mouseY = event.y();

        this.onClick.onPress(this);
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput narrationOutput) {
        defaultButtonNarrationText(narrationOutput);
    }

    public void setExternalOpacity(float opacity) {
        this.externalOpacity = opacity;
    }
}
