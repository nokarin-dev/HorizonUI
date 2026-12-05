/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.screens;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.gui.button.ImageButton;
import org.nokarin.horizonui.core.gui.button.TextIconButton;
import org.nokarin.horizonui.core.gui.layout.*;
import org.nokarin.horizonui.core.gui.widget.AnimatedWidget;
import org.nokarin.horizonui.core.gui.widget.VersionInfoWidget;

import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.NotNull;
import com.mojang.realmsclient.RealmsMainScreen;

import java.util.ArrayList;
import java.util.List;

public class TitleScreen extends Screen {
    private boolean cleanMode = false;
    private float gradientProgress = 1.0F;
    private float versionAlphaProgress = 1.0F;
    private final List<AnimatedWidget> animatedWidgets = new ArrayList<>();

    private static boolean hasInitialized = false;
    private boolean isReturningFromSubscreen = false;

    ResourceLocation VERSION_INFO_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/version_info.png");
    ResourceLocation SINGLEPLAYER_ICON_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/sword_icon.png");
    ResourceLocation MULTIPLAYER_ICON_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/signal_icon.png");
    ResourceLocation OPTIONS_ICON_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/settings_icon.png");
    ResourceLocation REALMS_ICON_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/realms_icon.png");
    ResourceLocation EXIT_ICON_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/exit_icon.png");
    ResourceLocation MODS_ICON_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/cube_icon.png");
    ResourceLocation CLEAN_ICON_TEXTURE = new ResourceLocation(Constants.MOD_NAMESPACE, "textures/gui/clean_icon.png");

    public TitleScreen() {
        super(Component.literal("Title Screen"));
        isReturningFromSubscreen = hasInitialized;
    }

    @Override
    protected void init() {
        final Minecraft client = Minecraft.getInstance();

        if (!Config.getInstance().hasAgreed()) {
            client.setScreen(new AgreementPopupScreen(this));
            return;
        }

        animatedWidgets.clear();

        FlexLayout mainMenu = new FlexLayout(
                FlexLayout.Direction.COLUMN,
                UIAnchor.CENTER_LEFT,
                4,
                FlexLayout.Alignment.START,
                FlexLayout.Alignment.START
        ).padding(Spacing.horizontal(20));

        mainMenu.add(new VersionInfoWidget(0, 0, 120, 50, VERSION_INFO_TEXTURE, 0.8f));

        mainMenu.add(new TextIconButton(0, 0, 120, 45, Component.translatable("nekoui.menu.play"), button -> {
            client.setScreen(new SelectWorldScreen(this));
        }, TextIconButton.TextAlign.LEFT, SINGLEPLAYER_ICON_TEXTURE, 1.8f, 35));

        mainMenu.add(new TextIconButton(0, 0, 120, 20, Component.translatable("nekoui.menu.multiplayer"), button -> {
            client.setScreen(new JoinMultiplayerScreen(this));
        }, TextIconButton.TextAlign.LEFT, MULTIPLAYER_ICON_TEXTURE, 1f, 12));

        mainMenu.add(new TextIconButton(0, 0, 120, 20, Component.translatable("nekoui.menu.options"), button -> {
            client.setScreen(new OptionsScreen(this, client.options));
        }, TextIconButton.TextAlign.LEFT, OPTIONS_ICON_TEXTURE, 1f, 12));

        mainMenu.add(new TextIconButton(0, 0, 120, 20, Component.translatable("nekoui.menu.realms"), button -> {
            client.setScreen(new RealmsMainScreen(this));
        }, TextIconButton.TextAlign.LEFT, REALMS_ICON_TEXTURE, 1f, 12));

        mainMenu.add(new TextIconButton(0, 0, 120, 20, Component.translatable("nekoui.menu.mods"), button -> {
            if (Constants.MOD_SCREEN_SUPPLIER != null) {
                client.setScreen(Constants.MOD_SCREEN_SUPPLIER.getModListScreen(this));
            }
        }, TextIconButton.TextAlign.LEFT, MODS_ICON_TEXTURE, 1f, 12));

        for (var widget : mainMenu.build(this.width, this.height)) {
            AnimatedWidget animated = new AnimatedWidget(widget, AnimatedWidget.Direction.LEFT);

            if (isReturningFromSubscreen) {
                animated.opacity = 1.0f;
                animated.slideIn();
            }

            this.addRenderableWidget(animated);
            animatedWidgets.add(animated);
        }

        LayoutBuilder utilityButtons = new LayoutBuilder();

        int cleanModeSize = 16;
        int cleanX = UIAnchor.BOTTOM_RIGHT.resolveX(this.width, cleanModeSize);
        int cleanY = UIAnchor.BOTTOM_RIGHT.resolveY(this.height, cleanModeSize);

        AnimatedWidget cleanModeButton = new AnimatedWidget(
                new ImageButton(cleanX, cleanY, cleanModeSize, cleanModeSize, CLEAN_ICON_TEXTURE,
                        button -> toggleCleanMode(),
                        Component.translatable("nekoui.menu.clean_mode")),
                AnimatedWidget.Direction.RIGHT
        ).cleanModeIgnore();

        if (isReturningFromSubscreen) {
            cleanModeButton.opacity = 1.0f;
            cleanModeButton.slideIn();
        }

        this.addRenderableWidget(cleanModeButton);

        ImageButton exitButton = new ImageButton(0, 0, 16, 16, EXIT_ICON_TEXTURE,
                button -> client.stop(), Component.translatable("nekoui.menu.close"));

        utilityButtons.addWidget(exitButton)
                .alignHorizontal(LayoutBuilder.WidgetConfig.Alignment.END)
                .alignVertical(LayoutBuilder.WidgetConfig.Alignment.START)
                .margin(Spacing.all(8))
                .add();

        for (var widget : utilityButtons.build(this.width, this.height)) {
            AnimatedWidget animated = new AnimatedWidget(widget, AnimatedWidget.Direction.RIGHT);

            if (isReturningFromSubscreen) {
                animated.opacity = 1.0f;
                animated.slideIn();
            }

            this.addRenderableWidget(animated);
            animatedWidgets.add(animated);
        }

        if (cleanMode) {
            for (AnimatedWidget widget : animatedWidgets) {
                widget.slideOut();
            }
        }

        hasInitialized = true;
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        float gradientSpeed = 0.1F;

        if (cleanMode) {
            gradientProgress = Math.max(0.0F, gradientProgress - gradientSpeed * delta);
        } else {
            gradientProgress = Math.min(1.0F, gradientProgress + gradientSpeed * delta);
        }

        int gradientWidth = this.width / 3;
        int visibleWidth = (int) (gradientWidth * gradientProgress);
        int height = this.height;

        float maxOpacity = 100.0F * gradientProgress;

        for (int x = 0; x < visibleWidth; x++) {
            float alphaProgress = x / (float) gradientWidth;
            int alpha = (int) ((1.0F - alphaProgress) * maxOpacity);
            int color = (alpha << 24);
            graphics.fill(x, 0, x + 1, height, color);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        float alphaSpeed = 0.1f;
        final Minecraft client = Minecraft.getInstance();

        this.renderBackground(graphics, mouseX, mouseY, delta);

        if (cleanMode) {
            versionAlphaProgress = Math.max(0.0f, versionAlphaProgress - alphaSpeed * delta);
        } else {
            versionAlphaProgress = Math.min(1.0f, versionAlphaProgress + alphaSpeed * delta);
        }

        int mcVersionX = UIAnchor.BOTTOM_LEFT.resolveX(this.width, 10);
        int mcVersionY = UIAnchor.BOTTOM_LEFT.resolveY(this.height, 10);
        float scale = 0.75F;

        if (versionAlphaProgress > 0.0f) {
            int alpha = (int)(versionAlphaProgress * 255);
            int whiteWithAlpha = 0xFFFFFF | (alpha << 24);

            graphics.pose().pushPose();
            graphics.pose().scale(scale, scale, 1.0F);
            graphics.drawString(client.font, "Minecraft " + Constants.MCVersion + " © Mojang AB",
                    (int)(mcVersionX / scale), (int)(mcVersionY / scale), whiteWithAlpha);
            graphics.pose().popPose();
        }

        super.render(graphics, mouseX, mouseY, delta);
    }

    private void toggleCleanMode() {
        cleanMode = !cleanMode;

        for (AnimatedWidget widget : animatedWidgets) {
            if (cleanMode) {
                widget.slideOut();
            } else {
                widget.slideIn();
            }
        }
    }

    @Override
    public void removed() {
        super.removed();
    }

    public static void resetInitializationState() {
        hasInitialized = false;
    }
}
