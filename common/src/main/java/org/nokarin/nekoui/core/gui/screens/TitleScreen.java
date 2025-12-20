/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * Note: This license is based on common principles of “All Rights Reserved” and designed to be clear and understandable for community modding use. While not written by a legal professional, it outlines specific usage terms intended to protect the integrity of the NekoUI project.
 * <p>
 * ---
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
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
 *    NekoUI is an independent project and is not affiliated with, endorsed by, or associated with any third-party company, game, or brand. Any external background assets used or created by users remain their own responsibility.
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
 * 14. Contributor Exception
 *    This section applies only to the repository "NekoUI-Resources".
 * <p>
 *    a. You may contribute original assets to the `assets/` folder, such as translation files or UI variants.
 *    b. All contributions must be:
 *       - Free of third-party rights
 *       - Non-commercial
 *       - Compatible with the format and structure of the repository
 *    c. By submitting content, You agree that:
 *       - The Author has the right to use, modify, and publish your work as part of the Project
 *       - No compensation is owed beyond optional credit
 *    d. This section does **not** apply to the main NekoUI codebase or other repositories.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.nekoui.core.gui.screens;

import org.nokarin.nekoui.core.Constants;
import org.nokarin.nekoui.core.config.Config;
import org.nokarin.nekoui.core.gui.button.ImageButton;
import org.nokarin.nekoui.core.gui.button.TextIconButton;
import org.nokarin.nekoui.core.gui.layout.*;
import org.nokarin.nekoui.core.gui.widget.AnimatedWidget;
import org.nokarin.nekoui.core.gui.widget.VersionInfoWidget;

import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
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

    ResourceLocation VERSION_INFO_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/version_info.png");
    ResourceLocation SINGLEPLAYER_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/sword_icon.png");
    ResourceLocation MULTIPLAYER_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/signal_icon.png");
    ResourceLocation OPTIONS_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/settings_icon.png");
    ResourceLocation REALMS_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/realms_icon.png");
    ResourceLocation EXIT_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/exit_icon.png");
    ResourceLocation MODS_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/cube_icon.png");
    ResourceLocation CLEAN_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/clean_icon.png");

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

        // Version info
        mainMenu.add(new VersionInfoWidget(0, 0, 120, 50, VERSION_INFO_TEXTURE, 0.8f));

        // Main buttons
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

        // Build and add widgets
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

        // Clean mode button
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

        // Exit button
        ImageButton exitButton = new ImageButton(0, 0, 16, 16, EXIT_ICON_TEXTURE,
                button -> client.stop(), Component.translatable("nekoui.menu.close"));

        utilityButtons.addWidget(exitButton)
                .alignHorizontal(LayoutBuilder.WidgetConfig.Alignment.END)
                .alignVertical(LayoutBuilder.WidgetConfig.Alignment.START)
                .margin(Spacing.all(8))
                .add();

        // Build and add utility buttons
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

        if (minecraft != null && minecraft.level != null && !minecraft.getDebugOverlay().showDebugScreen()) {
            minecraft.getDebugOverlay().toggleOverlay();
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

        // Minecraft Version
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
