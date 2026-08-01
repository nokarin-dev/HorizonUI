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
