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
package org.nokarin.horizonui.core.gui.screens;

import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.gui.button.TextButton;
import org.nokarin.horizonui.core.gui.layout.FlexLayout;
import org.nokarin.horizonui.core.gui.layout.Spacing;
import org.nokarin.horizonui.core.gui.layout.UIAnchor;
import org.nokarin.horizonui.core.gui.widget.AnimatedWidget;

import net.minecraft.Util;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.mojang.blaze3d.systems.RenderSystem;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class AgreementPopupScreen extends Screen {
    private final Screen parent;
    private final List<AnimatedWidget> animatedWidgets = new ArrayList<>();
    private float fadeProgress = 0.0f;
    private final Minecraft client = Minecraft.getInstance();

    // Agreement card dimensions
    private static final int CARD_WIDTH = 500;
    private static final int CARD_HEIGHT = 340;
    private static final int CARD_PADDING = 20;
    private static final int CORNER_RADIUS = 8;

    // Colors
    private static final int CARD_BG_COLOR = 0xE0202020;
    private static final int CARD_BORDER_COLOR = 0xFF404040;
    private static final int TITLE_COLOR = 0xFFFFFFFF;
    private static final int SUBTITLE_COLOR = 0xFFCCCCCC;
    private static final int TEXT_COLOR = 0xFFAAAAAA;
    private static final int LINK_COLOR = 0xFF55AAFF;
    private static final int LINK_HOVER_COLOR = 0xFF7799FF;
    private static final int DIVIDER_COLOR = 0xFF303030;

    private String hoveredLink = null;

    public AgreementPopupScreen(Screen parent) {
        super(Component.literal("User Agreement"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        animatedWidgets.clear();

        int cardX = (this.width - CARD_WIDTH) / 2;
        int cardY = (this.height - CARD_HEIGHT) / 2;
        int buttonY = cardY + CARD_HEIGHT - 60;

        FlexLayout buttonLayout = new FlexLayout(
                FlexLayout.Direction.ROW,
                UIAnchor.CENTER,
                10,
                FlexLayout.Alignment.CENTER,
                FlexLayout.Alignment.CENTER
        ).padding(Spacing.vertical(10));

        // Decline button
        TextButton declineButton = new TextButton(0, 0, 100, 25,
                Component.literal("Decline"),
                btn -> client.stop(), // Exit game
                TextButton.TextAlign.CENTER
        );

        // Agree button
        TextButton agreeButton = new TextButton(0, 0, 100, 25,
                Component.literal("I Agree"),
                btn -> {
                    Config.getInstance().setAgreed();
                    client.setScreen(parent);
                },
                TextButton.TextAlign.CENTER
        );

        buttonLayout.add(declineButton);
        buttonLayout.add(agreeButton);

        List<AnimatedWidget> buttons = new ArrayList<>();
        int totalButtonWidth = 100 + 10 + 140;
        int buttonStartX = (this.width - totalButtonWidth) / 2;

        declineButton.setX(buttonStartX);
        declineButton.setY(buttonY);
        AnimatedWidget declineAnimated = new AnimatedWidget(declineButton, AnimatedWidget.Direction.BOTTOM);
        buttons.add(declineAnimated);

        agreeButton.setX(buttonStartX + 100 + 10);
        agreeButton.setY(buttonY);
        AnimatedWidget agreeAnimated = new AnimatedWidget(agreeButton, AnimatedWidget.Direction.BOTTOM);
        buttons.add(agreeAnimated);

        for (AnimatedWidget widget : buttons) {
            this.addRenderableWidget(widget);
            animatedWidgets.add(widget);
        }
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        // Render parent screen
        if (parent != null) {
            parent.render(graphics, -1, -1, partialTicks);
        }

        if (client.gameRenderer.currentEffect() != null) {
            try {
                client.gameRenderer.processBlurEffect(1f);
            } catch (Exception e) {
                // ignore
            }
        }

        // Dark overlay with fade-in animation
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        float targetFade = 1.0f;
        fadeProgress = Math.min(fadeProgress + 0.05f, targetFade);
        int overlayAlpha = (int)(fadeProgress * 180);
        graphics.fillGradient(0, 0, width, height,
                (overlayAlpha << 24),
                (overlayAlpha << 24)
        );

        RenderSystem.disableBlend();
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);

        int cardX = (this.width - CARD_WIDTH) / 2;
        int cardY = (this.height - CARD_HEIGHT) / 2;

        // Draw card shadow
        graphics.fill(cardX + 4, cardY + 4, cardX + CARD_WIDTH + 4, cardY + CARD_HEIGHT + 4, 0x80000000);

        // Draw card background
        graphics.fill(cardX, cardY, cardX + CARD_WIDTH, cardY + CARD_HEIGHT, CARD_BG_COLOR);

        // Draw card border
        drawBorder(graphics, cardX, cardY);

        // Header section
        int currentY = cardY + CARD_PADDING;

        // Title
        drawCenteredScaledString(graphics,
                this.width / 2, currentY);
        currentY += 25;

        // Subtitle
        graphics.drawCenteredString(this.font,
                "Please review and accept the terms of use",
                this.width / 2, currentY, SUBTITLE_COLOR);
        currentY += 20;

        // Divider
        graphics.fill(cardX + CARD_PADDING, currentY,
                cardX + CARD_WIDTH - CARD_PADDING, currentY + 1, DIVIDER_COLOR);
        currentY += 15;

        // Terms content
        List<TermLine> terms = getTermsContent();
        for (TermLine term : terms) {
            if (term.isLink) {
                boolean isHovered = isMouseOverText(mouseX, mouseY,
                        this.width / 2, currentY, term.text);
                int linkColor = isHovered ? LINK_HOVER_COLOR : LINK_COLOR;

                graphics.drawCenteredString(this.font, term.text,
                        this.width / 2, currentY, linkColor);

                if (isHovered) {
                    hoveredLink = term.url;
                    // Draw underline
                    int textWidth = this.font.width(term.text);
                    int x1 = this.width / 2 - textWidth / 2;
                    int x2 = this.width / 2 + textWidth / 2;
                    graphics.fill(x1, currentY + 9, x2, currentY + 10, linkColor);
                } else if (hoveredLink != null && hoveredLink.equals(term.url)) {
                    hoveredLink = null;
                }
            } else {
                graphics.drawCenteredString(this.font, term.text,
                        this.width / 2, currentY, term.color);
            }
            currentY += term.spacing;
        }

        currentY = cardY + CARD_HEIGHT - 90;
        graphics.fill(cardX + CARD_PADDING, currentY,
                cardX + CARD_WIDTH - CARD_PADDING, currentY + 1, DIVIDER_COLOR);
        currentY += 10;

        graphics.drawCenteredString(this.font,
                "By clicking 'I Agree', you accept full responsibility for usage.",
                this.width / 2, currentY, 0xFF888888);
        graphics.drawCenteredString(this.font,
                "This mod is provided 'AS IS' without warranty.",
                this.width / 2, currentY + 12, 0xFF888888);

        super.render(graphics, mouseX, mouseY, delta);
    }

    private List<TermLine> getTermsContent() {
        List<TermLine> lines = new ArrayList<>();

        lines.add(new TermLine("This mod is for non-commercial, personal use only.", TEXT_COLOR, 14));
        lines.add(new TermLine("You may NOT redistribute, modify, or monetized it.", TEXT_COLOR, 12));
        lines.add(new TermLine("", TEXT_COLOR, 8));
        lines.add(new TermLine("Full license terms available at:", TEXT_COLOR, 12));
        lines.add(new TermLine("github.com/nokarin-dev/horizonui", LINK_COLOR, 12, true,
                "https://github.com/nokarin-dev/horizonui/blob/main/LICENSE"));
        lines.add(new TermLine("", TEXT_COLOR, 8));
        lines.add(new TermLine("Not affiliated with Mojang AB, Microsoft or any third party.", 0xFF999999, 12));

        return lines;
    }

    private static class TermLine {
        String text;
        int color;
        int spacing;
        boolean isLink;
        String url;

        TermLine(String text, int color, int spacing) {
            this(text, color, spacing, false, null);
        }

        TermLine(String text, int color, int spacing, boolean isLink, String url) {
            this.text = text;
            this.color = color;
            this.spacing = spacing;
            this.isLink = isLink;
            this.url = url;
        }
    }

    private void drawCenteredScaledString(GuiGraphics graphics, int x, int y) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale((float) 1.5, (float) 1.5, 1.0f);

        int textWidth = this.font.width("Welcome to HorizonUI");
        graphics.drawString(this.font, "Welcome to HorizonUI", -textWidth / 2, 0, AgreementPopupScreen.TITLE_COLOR);

        graphics.pose().popPose();
    }

    private void drawBorder(GuiGraphics graphics, int x, int y) {
        // Top
        graphics.fill(x, y, x + AgreementPopupScreen.CARD_WIDTH, y + 1, AgreementPopupScreen.CARD_BORDER_COLOR);
        // Bottom
        graphics.fill(x, y + AgreementPopupScreen.CARD_HEIGHT - 1, x + AgreementPopupScreen.CARD_WIDTH, y + AgreementPopupScreen.CARD_HEIGHT, AgreementPopupScreen.CARD_BORDER_COLOR);
        // Left
        graphics.fill(x, y, x + 1, y + AgreementPopupScreen.CARD_HEIGHT, AgreementPopupScreen.CARD_BORDER_COLOR);
        // Right
        graphics.fill(x + AgreementPopupScreen.CARD_WIDTH - 1, y, x + AgreementPopupScreen.CARD_WIDTH, y + AgreementPopupScreen.CARD_HEIGHT, AgreementPopupScreen.CARD_BORDER_COLOR);
    }

    private boolean isMouseOverText(double mouseX, double mouseY, int textX, int textY, String text) {
        int textWidth = this.font.width(text);
        int x1 = textX - textWidth / 2;
        int x2 = textX + textWidth / 2;
        int y2 = textY + 10;

        return mouseX >= x1 && mouseX <= x2 && mouseY >= textY && mouseY <= y2;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (hoveredLink != null) {
            String url = hoveredLink;
            Minecraft.getInstance().setScreen(new ConfirmLinkScreen(open -> {
                if (open) {
                    Util.getPlatform().openUri(url);
                }
                Minecraft.getInstance().setScreen(this);
            }, url, false));
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        // Don't allow closing without agreeing
        // Player must click "I Agree" or "Decline" (which exits game)
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false; // Prevent ESC from closing
    }

    @Override
    public void removed() {
        super.removed();
        // Clear blur effect when leaving screen
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameRenderer.currentEffect() != null) {
            minecraft.gameRenderer.shutdownEffect();
        }
    }
}
