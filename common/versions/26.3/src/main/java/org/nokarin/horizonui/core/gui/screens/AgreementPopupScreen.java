/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.screens;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import org.nokarin.horizonui.utils.McCompat;

import org.nokarin.horizonui.core.background.BackgroundBuilder;
import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.gui.button.TextButton;
import org.nokarin.horizonui.core.gui.layout.FlexLayout;
import org.nokarin.horizonui.core.gui.layout.Spacing;
import org.nokarin.horizonui.core.gui.layout.UIAnchor;
import org.nokarin.horizonui.core.gui.widget.AnimatedWidget;

import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.systems.RenderSystem;
import org.jetbrains.annotations.NotNull;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class AgreementPopupScreen extends Screen {
    private final Screen parent;
    private final List<AnimatedWidget> animatedWidgets = new ArrayList<>();
    private float fadeProgress = 0.0f;
    private final Minecraft client = Minecraft.getInstance();

    private static final int CARD_WIDTH = 480;
    private static final int CARD_HEIGHT = 320;
    private static final int CARD_PADDING = 24;

    private static final int CARD_BG_COLOR = 0xF0141416;
    private static final int CARD_BORDER_COLOR = 0xFF2A2A2E;
    private static final int TITLE_COLOR = 0xFFDDDDFF;
    private static final int SUBTITLE_COLOR = 0xFF888899;
    private static final int TEXT_COLOR = 0xFF777788;
    private static final int LINK_COLOR = 0xFF7B9FFF;
    private static final int LINK_HOVER_COLOR = 0xFFAEBEFF;
    private static final int DIVIDER_COLOR = 0xFF2A2A2E;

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

        TextButton declineButton = new TextButton(0, 0, 100, 25,
                Component.literal("Decline"),
                btn -> client.stop(), // Exit game
                TextButton.TextAlign.CENTER
        );

        TextButton agreeButton = new TextButton(0, 0, 100, 25,
                Component.literal("I Agree"),
                btn -> {
                    Config.getInstance().setAgreed();
                    client.setScreenAndShow(parent);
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
    public void extractBackground(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        BackgroundBuilder.renderAnimatedBackground(graphics, width, height, partialTicks);

        McCompat.enableBlend();
        McCompat.defaultBlendFunc();

        fadeProgress = Math.min(fadeProgress + 0.06f, 1.0f);
        int overlayAlpha = (int) (fadeProgress * 160);
        graphics.fill(0, 0, width, height, (overlayAlpha << 24));

        McCompat.disableBlend();
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        this.extractBackground(graphics, mouseX, mouseY, delta);

        int cardX = (this.width - CARD_WIDTH) / 2;
        int cardY = (this.height - CARD_HEIGHT) / 2;

        graphics.fill(cardX, cardY, cardX + CARD_WIDTH, cardY + CARD_HEIGHT, CARD_BG_COLOR);
        drawBorder(graphics, cardX, cardY);

        int currentY = cardY + CARD_PADDING;

        drawCenteredScaledString(graphics,
                this.width / 2, currentY);
        currentY += 25;

        graphics.centeredText(this.font,
                "Please review and accept the terms of use",
                this.width / 2, currentY, SUBTITLE_COLOR);
        currentY += 20;

        graphics.fill(cardX + CARD_PADDING, currentY,
                cardX + CARD_WIDTH - CARD_PADDING, currentY + 1, DIVIDER_COLOR);
        currentY += 15;

        List<TermLine> terms = getTermsContent();
        for (TermLine term : terms) {
            if (term.isLink) {
                boolean isHovered = isMouseOverText(mouseX, mouseY,
                        this.width / 2, currentY, term.text);
                int linkColor = isHovered ? LINK_HOVER_COLOR : LINK_COLOR;

                graphics.centeredText(this.font, term.text,
                        this.width / 2, currentY, linkColor);

                if (isHovered) {
                    hoveredLink = term.url;
                    int textWidth = this.font.width(term.text);
                    int x1 = this.width / 2 - textWidth / 2;
                    int x2 = this.width / 2 + textWidth / 2;
                    graphics.fill(x1, currentY + 9, x2, currentY + 10, linkColor);
                } else if (hoveredLink != null && hoveredLink.equals(term.url)) {
                    hoveredLink = null;
                }
            } else {
                graphics.centeredText(this.font, term.text,
                        this.width / 2, currentY, term.color);
            }
            currentY += term.spacing;
        }

        currentY = cardY + CARD_HEIGHT - 90;
        graphics.fill(cardX + CARD_PADDING, currentY,
                cardX + CARD_WIDTH - CARD_PADDING, currentY + 1, DIVIDER_COLOR);
        currentY += 10;

        graphics.centeredText(this.font,
                "By clicking 'I Agree', you accept full responsibility for usage.",
                this.width / 2, currentY, 0xFF666677);
        graphics.centeredText(this.font,
                "This mod is provided 'AS IS' without warranty.",
                this.width / 2, currentY + 12, 0xFF555566);

        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    private List<TermLine> getTermsContent() {
        List<TermLine> lines = new ArrayList<>();

        lines.add(new TermLine("This mod is for non-commercial, personal use only.", TEXT_COLOR, 14));
        lines.add(new TermLine("You may NOT redistribute, modify, or monetize it.", TEXT_COLOR, 12));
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

    private void drawCenteredScaledString(GuiGraphicsExtractor graphics, int x, int y) {
        McCompat.posePush(graphics);
        McCompat.poseTranslate(graphics, x, y, 0);
        McCompat.poseScale(graphics, (float) 1.5, (float) 1.5, 1.0f);

        int textWidth = this.font.width("Welcome to HorizonUI");
        graphics.text(this.font, "Welcome to HorizonUI", -textWidth / 2, 0, AgreementPopupScreen.TITLE_COLOR);

        McCompat.posePop(graphics);
    }

    private void drawBorder(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x, y, x + AgreementPopupScreen.CARD_WIDTH, y + 1, AgreementPopupScreen.CARD_BORDER_COLOR);
        graphics.fill(x, y + AgreementPopupScreen.CARD_HEIGHT - 1, x + AgreementPopupScreen.CARD_WIDTH, y + AgreementPopupScreen.CARD_HEIGHT, AgreementPopupScreen.CARD_BORDER_COLOR);
        graphics.fill(x, y, x + 1, y + AgreementPopupScreen.CARD_HEIGHT, AgreementPopupScreen.CARD_BORDER_COLOR);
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
  public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
    double mouseX = event.x();
    double mouseY = event.y();
    int button = event.button();

        if (hoveredLink != null) {
            URI url = URI.create(hoveredLink);
            Minecraft.getInstance().setScreenAndShow(new ConfirmLinkScreen(open -> {
                if (open) {
                    Blaze3D.openUri(url);
                }
                Minecraft.getInstance().setScreenAndShow(this);
            }, url, false));
            return true;
        }

        return super.mouseClicked(event, doubled);
    }

    @Override
    public void onClose() {
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false; // Prevent ESC from closing
    }

    @Override
    public void removed() {
        super.removed();
    }
}
