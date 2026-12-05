/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.gui.screens;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Tooltip;
import org.joml.Matrix4f;
import org.nokarin.horizonui.core.background.BackgroundRenderer;
import org.nokarin.horizonui.core.gui.widget.ImageWidget;
import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.background.BackgroundBuilder;
import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.gui.button.ImageButton;
import org.nokarin.horizonui.core.gui.button.TextIconButton;
import org.nokarin.horizonui.core.gui.layout.*;
import org.nokarin.horizonui.core.gui.widget.AnimatedWidget;
import org.nokarin.horizonui.utils.ModUtils;
import org.nokarin.horizonui.utils.McCompat;

import net.minecraft.Util;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.NotNull;
import com.mojang.realmsclient.RealmsMainScreen;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class TitleScreen extends Screen {
    private static final ResourceLocation SINGLEPLAYER_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/sword_icon.png");
    private static final ResourceLocation MULTIPLAYER_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/network_icon.png");
    private static final ResourceLocation REALMS_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/realms_icon.png");
    private static final ResourceLocation MODS_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/mods_icon.png");
    private static final ResourceLocation OPTIONS_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/options_icon.png");
    private static final ResourceLocation DISCORD_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/discord_icon.png");
    private static final ResourceLocation SUPPORT_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/support_icon.png");
    private static final ResourceLocation EXIT_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/exit_icon.png");
    private static final ResourceLocation CLEAN_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/clean_icon.png");
    private static final ResourceLocation REPLAYMOD_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/replaymod_icon.png");

    private static final ResourceLocation BANNER_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/banner.png");
    private static final ResourceLocation BETA_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/beta_icon.png");
    private static final ResourceLocation FEEDBACK_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/feedback_icon.png");
    private static final ResourceLocation EXTENSION_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/extension_icon.png");

    private boolean cleanMode = false;
    private float gradientProgress = 1.0F;
    private float versionAlphaProgress = 1.0F;
    private final List<AnimatedWidget> animatedWidgets = new ArrayList<>();
    private static boolean hasInitialized = false;
    private final boolean isReturningFromSubscreen;

    private String cachedMcVersionText;
    private String cachedHorizonVersionText;
    private int cachedPillW;
    private int cachedLineH;
    private int cachedPillH;

    public TitleScreen() {
        super(Component.literal("Menu Screen"));
        this.isReturningFromSubscreen = hasInitialized;
    }

    @Override
    protected void init() {
        if (this.minecraft == null) return;

        if (!Config.getInstance().hasAgreed()) {
            this.minecraft.setScreen(new AgreementPopupScreen(this));
            return;
        }

        this.animatedWidgets.clear();

        this.cachedMcVersionText = "Minecraft " + Constants.MCVersion + " © Mojang AB";
        this.cachedHorizonVersionText = "HorizonUI: Java " + Constants.VERSION_ID + "-" + Constants.VERSION_TYPE;
        this.cachedLineH = this.font.lineHeight + 2;
        this.cachedPillW = Math.max(this.font.width(this.cachedMcVersionText), this.font.width(this.cachedHorizonVersionText)) + 8;
        this.cachedPillH = this.cachedLineH * 2 + 6;

        ImageWidget horizonuiBanner = new ImageWidget(10, 10, 100, 40, BANNER_TEXTURE);
        AnimatedWidget bannerAnimated = new AnimatedWidget(horizonuiBanner, AnimatedWidget.Direction.TOP);

        if (isReturningFromSubscreen) {
            bannerAnimated.opacity = 1.0f;
            bannerAnimated.slideIn();
        }
        this.addRenderableWidget(bannerAnimated);
        this.animatedWidgets.add(bannerAnimated);

        FlexLayout headerLayout = new FlexLayout(
                FlexLayout.Direction.ROW,
                UIAnchor.TOP_RIGHT,
                8,
                FlexLayout.Alignment.START,
                FlexLayout.Alignment.START
        ).padding(Spacing.all(5));

        if (BackgroundBuilder.isUsingExtension()) {
            String bgName = BackgroundBuilder.getCurrentBackgroundName();
            String creatorName = BackgroundRenderer.getExtensionCreator(bgName);
            ImageWidget extensionWidget = new ImageWidget(0, 0, 75, 16, EXTENSION_TEXTURE);

            Component tooltipContent = Component.literal("Extension Active: " + bgName)
                    .append(Component.literal("\nCreator: " + creatorName).withStyle(ChatFormatting.GRAY));

            extensionWidget.setTooltip(Tooltip.create(tooltipContent));
            headerLayout.add(extensionWidget);
        }

        headerLayout.add(new ImageButton(0, 0, 65, 16, SUPPORT_TEXTURE, button -> {
            Util.getPlatform().openUri("https://ko-fi.com/nokarin");
        }, Component.translatable("horizonui.menu.support")));

        headerLayout.add(new ImageButton(0, 0, 55, 16, DISCORD_TEXTURE, button -> {
            Util.getPlatform().openUri("https://discord.gg/PgfBrGrd9b");
        }, Component.translatable("horizonui.menu.discord")));

        if (ModUtils.isModLoaded("replaymod")) {
            headerLayout.add(new ImageButton(0, 0, 16, 16, REPLAYMOD_TEXTURE, b -> {
                try {
                    Class<?> replayModReplayClass = Class.forName("com.replaymod.replay.ReplayModReplay");
                    java.lang.reflect.Field instanceField = replayModReplayClass.getField("instance");
                    Object replayModInstance = instanceField.get(null);

                    if (replayModInstance == null) {
                        Constants.LOG.error("ReplayModReplay instance is null - mod may not be loaded properly");
                        return;
                    }

                    Class<?> guiReplayViewerClass = Class.forName("com.replaymod.replay.gui.screen.GuiReplayViewer");
                    Object replayViewer = guiReplayViewerClass
                            .getConstructor(replayModReplayClass)
                            .newInstance(replayModInstance);

                    Method displayMethod = guiReplayViewerClass.getMethod("display");
                    displayMethod.invoke(replayViewer);
                } catch (Throwable e) {
                    Constants.LOG.error("Failed to open ReplayMod viewer", e);
                }
            }, Component.translatable("horizonui.menu.replaymod")));
        }

        headerLayout.add(new ImageButton(0, 0, 16, 16, OPTIONS_TEXTURE,
                button -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options)), Component.translatable("horizonui.menu.options")));

        headerLayout.add(new ImageButton(0, 0, 16, 16, EXIT_TEXTURE,
                button -> this.minecraft.stop(), Component.translatable("horizonui.menu.close")));

        for (var widget : headerLayout.build(this.width, this.height)) {
            AnimatedWidget animated = new AnimatedWidget(widget, AnimatedWidget.Direction.TOP);
            if (isReturningFromSubscreen) {
                animated.opacity = 1.0f;
                animated.slideIn();
            }
            this.addRenderableWidget(animated);
            this.animatedWidgets.add(animated);
        }

        FlexLayout buttonLayout = new FlexLayout(
                FlexLayout.Direction.COLUMN,
                UIAnchor.CENTER_LEFT,
                10,
                FlexLayout.Alignment.START,
                FlexLayout.Alignment.START
        ).padding(Spacing.horizontal(10));

        buttonLayout.add(new TextIconButton(0, 0, 120, 20, Component.translatable("horizonui.menu.play"), button -> {
            this.minecraft.setScreen(new SelectWorldScreen(this));
        }, TextIconButton.TextAlign.LEFT, SINGLEPLAYER_TEXTURE, 1f, 15));

        buttonLayout.add(new TextIconButton(0, 0, 120, 20, Component.translatable("horizonui.menu.multiplayer"), button -> {
            this.minecraft.setScreen(new JoinMultiplayerScreen(this));
        }, TextIconButton.TextAlign.LEFT, MULTIPLAYER_TEXTURE, 1f, 15));

        buttonLayout.add(new TextIconButton(0, 0, 120, 20, Component.translatable("horizonui.menu.realms"), button -> {
            this.minecraft.setScreen(new RealmsMainScreen(this));
        }, TextIconButton.TextAlign.LEFT, REALMS_TEXTURE, 1f, 15));

        buttonLayout.add(new TextIconButton(0, 0, 120, 20, Component.translatable("horizonui.menu.mods"), button -> {
            if (Constants.MOD_SCREEN_SUPPLIER != null) {
                this.minecraft.setScreen(Constants.MOD_SCREEN_SUPPLIER.getModListScreen(this));
            }
        }, TextIconButton.TextAlign.LEFT, MODS_TEXTURE, 1f, 15));

        for (var widget : buttonLayout.build(this.width, this.height)) {
            AnimatedWidget animated = new AnimatedWidget(widget, AnimatedWidget.Direction.LEFT);
            if (isReturningFromSubscreen) {
                animated.opacity = 1.0f;
                animated.slideIn();
            }
            this.addRenderableWidget(animated);
            this.animatedWidgets.add(animated);
        }

        FlexLayout footerLayout = new FlexLayout(
                FlexLayout.Direction.ROW,
                UIAnchor.BOTTOM_RIGHT,
                8,
                FlexLayout.Alignment.START,
                FlexLayout.Alignment.START
        ).padding(Spacing.all(5));

        if (!Constants.VERSION_TYPE.equals("release")) {
            ImageWidget betaButton = new ImageWidget(0, 0, 70, 16, BETA_TEXTURE, Component.translatable("horizonui.menu.beta"));
            footerLayout.add(betaButton);
        }

        ImageButton feedbackButton = new ImageButton(0, 0, 65, 16, FEEDBACK_TEXTURE, button -> {
            Util.getPlatform().openUri("https://github.com/nokarin-dev/HorizonUI/issues");
        }, Component.translatable("horizonui.menu.feedback"));

        ImageButton cleanButton = new ImageButton(0, 0, 16, 16, CLEAN_TEXTURE,
                button -> toggleCleanMode(), Component.translatable("horizonui.menu.clean_mode"));

        footerLayout.add(feedbackButton);
        footerLayout.add(cleanButton);

        for (var widget : footerLayout.build(this.width, this.height)) {
            AnimatedWidget animated = new AnimatedWidget(widget, AnimatedWidget.Direction.BOTTOM);
            if (widget == cleanButton) {
                animated.cleanModeIgnore();
            }
            if (isReturningFromSubscreen) {
                animated.opacity = 1.0f;
                animated.slideIn();
            }
            this.addRenderableWidget(animated);
            this.animatedWidgets.add(animated);
        }

        if (cleanMode) {
            for (AnimatedWidget widget : animatedWidgets) {
                widget.slideOut();
            }
        }

        hasInitialized = true;

        if (this.minecraft.level != null && !this.minecraft.getDebugOverlay().showDebugScreen()) {
            McCompat.hideDebugOverlay(this.minecraft);
        }
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        BackgroundBuilder.renderAnimatedBackground(graphics, this.width, this.height, delta);

        float gradientSpeed = 0.1F;

        if (cleanMode) {
            gradientProgress = Math.max(0.0F, gradientProgress - gradientSpeed * delta);
        } else {
            gradientProgress = Math.min(1.0F, gradientProgress + gradientSpeed * delta);
        }

        float t = gradientProgress;
        float eased = t * t * (3 - 2 * t);

        int panelW = (int) (this.width * 0.45f);
        int maxAlpha = (int) (105 * eased);

        if (maxAlpha > 0) {
            for (int x = 0; x < panelW; x++) {
                float alphaProgress = x / (float) panelW;
                int alpha = (int) ((1.0F - alphaProgress) * maxAlpha);
                graphics.fill(x, 0, x + 1, this.height, (alpha << 24));
            }
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        float alphaSpeed = 0.1f;

        this.renderBackground(graphics, mouseX, mouseY, delta);

        if (cleanMode) {
            versionAlphaProgress = Math.max(0.0f, versionAlphaProgress - alphaSpeed * delta);
        } else {
            versionAlphaProgress = Math.min(1.0f, versionAlphaProgress + alphaSpeed * delta);
        }

        if (versionAlphaProgress > 0.01f) {
            McCompat.posePush(graphics);
            float scale = 0.75F;
            McCompat.poseScale(graphics, scale, scale, 1.0F);

            int baseX = (int) (10 / scale);
            int baseY = (int) ((this.height - 24) / scale);

            int pillAlpha = (int) (versionAlphaProgress * 60);
            graphics.fill(baseX - 2, baseY - 2, baseX + this.cachedPillW, baseY + this.cachedPillH, (pillAlpha << 24));

            int textAlpha = (int) (versionAlphaProgress * 255);
            int textColor = (textAlpha << 24) | 0xFFFFFF;

            graphics.drawString(this.font, this.cachedMcVersionText, baseX + 2, baseY + 1, textColor);
            graphics.drawString(this.font, this.cachedHorizonVersionText, baseX + 2, baseY + this.cachedLineH + 2, textColor);

            McCompat.posePop(graphics);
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
}
