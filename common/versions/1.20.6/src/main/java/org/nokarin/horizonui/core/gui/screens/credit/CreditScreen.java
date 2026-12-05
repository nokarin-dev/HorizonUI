/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.screens.credit;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.gui.button.ImageButton;
import org.nokarin.horizonui.core.gui.widget.AnimatedWidget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.NotNull;

public class CreditScreen extends Screen {
    private final Screen parent;
    private static final Minecraft client = Minecraft.getInstance();

    private static final int PADDING = 10;

    ResourceLocation BANNER = new ResourceLocation("horizonui", "textures/gui/credit_banner.png");
    ResourceLocation BACK_ICON_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/back_icon.png");

    public CreditScreen(Screen parent) {
        super(Component.literal("HorizonUI Credits"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int backSize = Math.min(16, height / 20);
        this.addRenderableWidget(
                new AnimatedWidget(
                        new ImageButton(
                                PADDING, PADDING, backSize, backSize, BACK_ICON_TEXTURE,
                                button -> client.setScreen(parent),
                                Component.translatable("nekoui.config.back")
                        ), AnimatedWidget.Direction.LEFT
                )
        );
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        int bannerW = 1500;
        int bannerH = 480;

        int centerX = this.width / 2;
        int centerY = this.height / 2;
        this.renderBackground(graphics, mouseX, mouseY, partialTicks);

        graphics.blit(BANNER, this.width / 2, this.height / 2, 0, 0, bannerW, bannerH, bannerW, bannerH);

        super.render(graphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
