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

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.GameRenderer;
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

        // UI: HorizonUI Banner
        ImageWidget horizonuiBanner = new ImageWidget(10, 10, 100, 40, BANNER_TEXTURE);
        AnimatedWidget bannerAnimated = new AnimatedWidget(horizonuiBanner, AnimatedWidget.Direction.TOP);

        if (isReturningFromSubscreen) {
            bannerAnimated.opacity = 1.0f;
            bannerAnimated.slideIn();
        }
        this.addRenderableWidget(bannerAnimated);
        this.animatedWidgets.add(bannerAnimated);

        // UI: Header Layout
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

        // UI: Menu Layout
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

        // UI: Footer Layout
        FlexLayout footerLayout = new FlexLayout(
                FlexLayout.Direction.ROW,
                UIAnchor.BOTTOM_RIGHT,
                8,
                FlexLayout.Alignment.START,
                FlexLayout.Alignment.START
        ).padding(Spacing.all(5));

        if (Constants.VERSION_TYPE.contains("beta")) {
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
            this.minecraft.getDebugOverlay().toggleOverlay();
        }
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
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
            int colorStart = (maxAlpha << 24);
            int colorEnd = 0x00000000;

            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.begin(
                    VertexFormat.Mode.QUADS,
                    DefaultVertexFormat.POSITION_COLOR
            );

            Matrix4f matrix = graphics.pose().last().pose();

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);

            bufferBuilder.addVertex(matrix, 0, 0, 0).setColor(colorStart);
            bufferBuilder.addVertex(matrix, 0, this.height, 0).setColor(colorStart);
            bufferBuilder.addVertex(matrix, panelW, this.height, 0).setColor(colorEnd);
            bufferBuilder.addVertex(matrix, panelW, 0, 0).setColor(colorEnd);

            MeshData meshData = bufferBuilder.buildOrThrow();
            BufferUploader.drawWithShader(meshData);

            RenderSystem.disableBlend();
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
            graphics.pose().pushPose();
            float scale = 0.75F;
            graphics.pose().scale(scale, scale, 1.0F);

            int baseX = (int) (10 / scale);
            int baseY = (int) ((this.height - 24) / scale);

            int pillAlpha = (int) (versionAlphaProgress * 60);
            graphics.fill(baseX - 2, baseY - 2, baseX + this.cachedPillW, baseY + this.cachedPillH, (pillAlpha << 24));

            int textAlpha = (int) (versionAlphaProgress * 180);
            int dimColor = (textAlpha << 24) | 0x8888AA;
            int accentColor = (textAlpha << 24) | 0xA0A8CC;

            graphics.drawString(this.font, this.cachedMcVersionText, baseX + 2, baseY + 1, dimColor);
            graphics.drawString(this.font, this.cachedHorizonVersionText, baseX + 2, baseY + this.cachedLineH + 2, accentColor);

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
}
