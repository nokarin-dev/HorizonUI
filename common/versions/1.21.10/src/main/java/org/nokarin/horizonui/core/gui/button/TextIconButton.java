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

import org.nokarin.horizonui.utils.McCompat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.systems.RenderSystem;
import org.jetbrains.annotations.NotNull;
import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.utils.GfxBlit;

public class TextIconButton extends AbstractWidget {
    private static final String CACHED_MOD_COUNT = String.valueOf(Constants.getModCount());

    private final ResourceLocation icon;
    private final OnPress onClick;
    private final TextAlign alignment;
    private final int iconSize;
    private final float fontScale;
    private boolean isModButton;
    private float externalOpacity = 1.0f;

    private String cachedTrimmedText = "";
    private int cachedTextX = 0;
    private int cachedTextY = 0;
    private Component lastMessage = null;
    private int lastX, lastY, lastWidth, lastHeight;

    public TextIconButton(int x, int y, int width, int height, Component message, OnPress onClick, TextAlign alignment, ResourceLocation icon, float fontScale, int iconSize) {
        super(x, y, width, height, message);
        this.icon = icon;
        this.iconSize = iconSize;
        this.fontScale = fontScale;
        this.onClick = onClick;
        this.alignment = alignment;

        this.isModButton = message.getString().equalsIgnoreCase("MODS");
    }

    public interface OnPress {
        void onPress(TextIconButton button);
    }

    public enum TextAlign { LEFT, CENTER, RIGHT }

    private void updateLayoutCache(Font font) {
        this.lastMessage = this.getMessage();
        this.lastX = this.getX();
        this.lastY = this.getY();
        this.lastWidth = this.getWidth();
        this.lastHeight = this.getHeight();

        String rawText = this.lastMessage.getString();
        int maxTextWidth = (int) ((this.lastWidth - 16) / fontScale);
        String trimmedText = font.plainSubstrByWidth(rawText, maxTextWidth);

        if (!trimmedText.equals(rawText) && trimmedText.length() > 3) {
            trimmedText = trimmedText.substring(0, trimmedText.length() - 3) + "...";
        }
        this.cachedTrimmedText = trimmedText;

        int textWidth = (int) (font.width(this.cachedTrimmedText) * fontScale);
        int textHeight = (int) (8 * fontScale);

        this.cachedTextX = switch (alignment) {
            case LEFT -> this.lastX + iconSize + 12;
            case RIGHT -> this.lastX + this.lastWidth - textWidth - 4;
            case CENTER -> this.lastX + (this.lastWidth - textWidth) / 2;
        };
        this.cachedTextY = this.lastY + (this.lastHeight - textHeight) / 2;
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        var font = Minecraft.getInstance().font;

        if (this.lastMessage != this.getMessage() || this.lastX != this.getX() ||
                this.lastY != this.getY() || this.lastWidth != this.getWidth() || this.lastHeight != this.getHeight()) {
            updateLayoutCache(font);
        }

        int baseColor = this.active ? 0xFFFFFF : 0xA0A0A0;
        int alpha = 255;
        int textColor = (alpha << 24) | (baseColor & 0xFFFFFF);

        if (isHoveredOrFocused()) {
            graphics.fill(getX(), getY(), getX() + width, getY() + height, 0x80000000);
        }

        McCompat.enableBlend();
        McCompat.defaultBlendFunc();
        McCompat.setShaderColor(1.0F, 1.0F, 1.0F, externalOpacity);
        int iconY = this.getY() + (this.getHeight() - iconSize) / 2;
        GfxBlit.blitRegion(graphics, this.icon, this.getX() + 4, iconY, iconSize, iconSize, iconSize, iconSize);
        McCompat.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        if (this.isModButton) {
            int badgeX = getX() + 55;
            int badgeY = getY() + 4;
            graphics.drawString(font, CACHED_MOD_COUNT, badgeX + 8, badgeY + 2, textColor);
        }

        McCompat.posePush(graphics);
        McCompat.poseTranslate(graphics, this.cachedTextX, this.cachedTextY, 0);
        McCompat.poseScale(graphics, fontScale, fontScale, 1.0f);
        graphics.drawString(font, this.cachedTrimmedText, 0, 0, textColor);
        McCompat.posePop(graphics);
    }

    @Override
  public void onClick(MouseButtonEvent event, boolean doubled) {
    double mouseX = event.x();
    double mouseY = event.y();

        this.onClick.onPress(this);
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    public void setExternalOpacity(float opacity) {
        this.externalOpacity = opacity;
    }
}