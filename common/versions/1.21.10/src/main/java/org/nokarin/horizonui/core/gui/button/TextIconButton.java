/**
 * All Rights Reserved
 * <p>
 * Copyright © 2026 by nokarin. All Rights Reserved.
 * <p>
 * Note: This license is based on common principles of “All Rights Reserved” and designed to be clear and understandable for community modding use. While not written by a legal professional, it outlines specific usage terms intended to protect the integrity of the HorizonUI project.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the HorizonUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or entity using the Project under this License.
 *    - "Background Assets" refers to visual background files (static or animated) supported by the Project via external resource packs.
 * <p>
 * 2. Grant of License:
 *    You are granted a personal, non-exclusive, non-transferable, and revocable license to use the Project strictly for **non-commercial** and **personal** purposes only, subject to the terms of this License.
 * <p>
 * 3. Restrictions:
 *    You May NOT:
 *    a. Sell, license, rent, or otherwise commercialize the Project or any modifications of it;
 *    b. Modify, decompile, reverse engineer, adapt, or create derivative works based on the Project (excluding Background Assets);
 *    c. Remove or alter any copyright notices;
 *    d. Redistribute the Project in any form except through official links as stated in Section 13;
 *    e. Use monetized links (e.g., ad shorteners, paid mirrors) to distribute the Project;
 *    f. Use the Project in any way that is unlawful, misleading, or harmful to the community or the Author.
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is intended for free, non-commercial use. Monetization (such as ads, subscriptions, or paid access) that relies directly on the Project is not allowed unless explicitly permitted in writing.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    HorizonUI is an independent project and is not affiliated with, endorsed by, or associated with any third-party company, game, or brand. Any external background assets used or created by users remain their own responsibility.
 * <p>
 * 6. Ownership:
 *    All rights, title, and interest in the Project remain with the Author. This License grants usage rights only—it does not transfer ownership of the Project or any part thereof.
 * <p>
 * 7. Termination:
 *    This License remains valid only while You comply with its terms. If You violate any part of it (such as by redistributing or modifying the Project without permission), Your license will be considered **revoked immediately**. You must cease all use and delete all copies of the Project. Continued use or distribution after termination may result in takedown requests or legal action via platforms or applicable law. The Author may take appropriate action to enforce this.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" without warranty of any kind. The Author makes no guarantees of performance, stability, or fitness for any purpose.
 * <p>
 * 9. Limitation of Liability:
 *    The Author shall not be held liable for any damages (including data loss, system failure, or other consequences) resulting from the use of the Project.
 * <p>
 * 10. Governing Law:
 *    This Agreement is governed by the applicable laws of the Author's country (Indonesia) or the user’s local jurisdiction where appropriate.
 *    Legal disputes may be addressed through the terms of service of the hosting platform (e.g., Modrinth, CurseForge).
 * <p>
 * 11. Entire Agreement:
 *    This document constitutes the entire License agreement between You and the Author regarding the use of the Project.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right to update this License. Material changes will be announced at least 30 days in advance on official channels.
 * <p>
 * 13. Attribution and Sharing Guidelines:
 *    a. You may show the Project in videos, livestreams, or screenshots, as long as the Project is not the main monetized content.
 *    b. You may share the Project only by linking to the official pages (GitHub, Modrinth, CurseForge, etc.).
 *    c. Re-uploading the mod is prohibited unless authorized.
 *    d. Clear attribution to the Author ("nokarin") is required in any redistributable or public-facing content involving the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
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

    // Cache Layout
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

        // Render Icon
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