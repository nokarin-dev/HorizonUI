/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.screens;

import org.nokarin.horizonui.core.background.BackgroundBuilder;
import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.gui.button.TextButton;
import org.nokarin.horizonui.core.gui.layout.FlexLayout;
import org.nokarin.horizonui.core.gui.layout.UIAnchor;
import org.nokarin.horizonui.core.gui.widget.AnimatedWidget;

import net.minecraft.Util;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.mojang.blaze3d.systems.RenderSystem;
import org.jetbrains.annotations.NotNull;

public class AgreementPopupScreen extends Screen {
    private final Screen parent;

    public AgreementPopupScreen(Screen parent) {
        super(Component.literal("User Agreement"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Minecraft client = Minecraft.getInstance();

        FlexLayout agreementLayout = new FlexLayout(
                FlexLayout.Direction.COLUMN,
                UIAnchor.CENTER,
                4,
                FlexLayout.Alignment.CENTER,
                FlexLayout.Alignment.CENTER
        );

        agreementLayout.add(new TextButton(0, 0, 180, 20, Component.literal("I Agree"),
                btn -> {
                    Config.getInstance().setAgreed();
                    client.setScreen(parent);
                }, TextButton.TextAlign.CENTER));

        for (var widget : agreementLayout.build(this.width, this.height)) {
            this.addRenderableWidget(new AnimatedWidget(widget, AnimatedWidget.Direction.BOTTOM));
        }
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        ResourceLocation[] frames = BackgroundBuilder.getBackground().getFramePaths();
        if (frames.length == 0) return;

        RenderSystem.setShaderColor(0.5F, 0.5F, 0.5F, 1.0F);
        RenderSystem.setShaderTexture(0, frames[0]);
        graphics.blit(frames[0], 0, 0, 0, 0, width, height, width, height);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        graphics.fillGradient(0, 0, width, height, 0xAA000000, 0xAA000000);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        super.render(graphics, mouseX, mouseY, delta);

        int centerX = this.width / 2;
        int startY = this.height / 2 - 90;

        graphics.drawCenteredString(this.font, "Welcome to HorizonUI", centerX, startY, 0xFFFFFF);
        graphics.drawCenteredString(this.font, "Before using this mod, please agree to the following terms:", centerX, startY + 15, 0xCCCCCC);
        graphics.drawCenteredString(this.font, "https://github.strivo.xyz/nekoui-download/blob/main/LICENSE", centerX, startY + 30, 0x55AAFF);
        graphics.drawCenteredString(this.font, "By clicking 'I Agree', you accept responsibility for its usage.", centerX, startY + 50, 0xAAAAAA);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int centerX = this.width / 2;
        int urlY = this.height / 2 - 90 + 30;

        String url = "https://github.strivo.xyz/nekoui-download/blob/main/LICENSE";
        int textWidth = this.font.width(url);
        int x1 = centerX - textWidth / 2;
        int x2 = centerX + textWidth / 2;

        if (mouseY >= urlY && mouseY <= urlY + 10 && mouseX >= x1 && mouseX <= x2) {
            Minecraft.getInstance().keyboardHandler.setClipboard(url);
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
}
