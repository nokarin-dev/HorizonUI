/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the HorizonUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 *    - "Background Assets" refers to visual background files (static or animated) used by the Project, whether bundled or provided separately via external resource packs.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project, excluding Background Assets;
 *    c. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    d. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    e. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    f. Re-publishing, uploading, or making the Project available to the public in any form without following the Attribution and Sharing Guidelines (see Section 13).
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain, except as permitted in Section 13.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    The Project is an independent creation and is not affiliated with, endorsed by, or associated with any third-party game, company, or brand. Any external assets (including custom backgrounds) created or used by users are the sole responsibility of their respective creators.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This License remains in effect as long as You follow all terms stated herein. If You violate any part of this License — including but not limited to modifying or redistributing the Project without permission — Your right to use the Project will be considered terminated. You must then immediately stop using the Project and delete all copies in your possession. Continued use or public distribution of the Project after your rights have been terminated will be considered a violation of copyright law and may result in reporting or legal action. The Author reserves the right to take appropriate action if the License is violated.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" and "AS AVAILABLE" without warranty of any kind, either express or implied, including but not limited to the implied warranties of merchantability, fitness for a particular purpose, or non-infringement. The Author does not warrant that the Project will meet Your requirements, operate without interruption, or be free of errors.
 * <p>
 * 9. Limitation of Liability:
 *    In no event shall the Author be liable for any damages whatsoever (including, without limitation, direct, indirect, incidental, consequential, special, or exemplary damages, or damages for loss of profits, revenue, data, or use) arising out of or in connection with the Project or this Agreement, whether in an action of contract, tort (including negligence), strict liability, or otherwise, even if advised of the possibility of such damages.
 * <p>
 * 10. Governing Law:
 *    This Agreement shall be governed by and construed in accordance with the laws of Indonesia, without regard to its conflict of laws principles. Any legal action or proceeding arising under this Agreement will be brought exclusively in the federal or state courts located in Indonesia.
 * <p>
 * 11. Entire Agreement:
 *    This Agreement constitutes the entire agreement between You and the Author regarding the use of the Project and supersedes all prior and contemporaneous written or oral agreements between You and the Author.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right, at its sole discretion, to modify or replace this Agreement at any time. If a revision is material, the Author will provide at least 30 days' notice prior to any new terms taking effect. What constitutes a material change will be determined at the Author’s sole discretion.
 * <p>
 * 13. Attribution and Sharing Guidelines:
 *    a. You are allowed to use and display the Project (including in screenshots, videos, and livestreams) for content creation purposes such as YouTube videos, Twitch streams, or similar, as long as the content is not monetizing the Project directly (e.g., charging access to the mod or using the mod as the main revenue driver).
 *    b. Sharing the Project is permitted only if You share the original and official links to the Project (such as the official GitHub, Modrinth, CurseForge, or the official HorizonUI website).
 *    c. You are not allowed to share the Project using monetized links (such as ad shorteners or paid download mirrors).
 *    d. Any re-upload or redistribution must include clear attribution to the Author and must not misrepresent the source or author of the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.horizonui.core.gui.button;

import org.nokarin.horizonui.core.Constants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.systems.RenderSystem;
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

        // Smooth fade for background hover
        float targetAlpha = isHoveredOrFocused() ? 0.6f : 0f;
        hoverAlpha += (targetAlpha - hoverAlpha) * 0.1f;

        // Apply background with dynamic alpha
        int alphaInt = (int)(hoverAlpha * 255);
        graphics.fill(getX(), getY(), getX() + width, getY() + height, (alphaInt << 24));

        // Render Icon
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

        // Limit width for text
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