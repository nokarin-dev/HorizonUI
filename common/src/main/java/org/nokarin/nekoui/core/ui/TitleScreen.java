/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project;
 *    c. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    d. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    e. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    f. Re-publishing, uploading, or making the Project available to the public in any form without following the Attribution and Sharing Guidelines (see Section 13).
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain, except as permitted in Section 13.
 * <p>
 * 5. No Affiliation:
 *    The Project is not affiliated, associated, authorized, endorsed by, or in any way officially connected with Nexon, NAT GAMES, Yostar, or any of their subsidiaries or affiliates. The names Nexon, NAT GAMES, Yostar, as well as related names, marks, emblems, and images, are registered trademarks of their respective owners.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This Agreement is effective until terminated. Your rights under this Agreement will terminate automatically without notice from the Author if You fail to comply with any term(s) of this Agreement. Upon termination, You must cease all use of the Project and destroy all copies, full or partial, of the Project.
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
 *    b. Sharing the Project is permitted only if You share the original and official links to the Project (such as the official GitHub, Modrinth, CurseForge, or the official NekoUI website).
 *    c. You are not allowed to share the Project using monetized links (such as ad shorteners or paid download mirrors).
 *    d. Any re-upload or redistribution must include clear attribution to the Author and must not misrepresent the source or author of the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.nekoui.core.ui;

import org.nokarin.nekoui.core.Constants;
import org.nokarin.nekoui.core.background.BackgroundBuilder;
import org.nokarin.nekoui.core.config.Config;
import org.nokarin.nekoui.core.config.screen.ConfigScreen;
import org.nokarin.nekoui.core.ui.button.ImageButton;
import org.nokarin.nekoui.core.ui.button.TextIconButton;
import org.nokarin.nekoui.core.ui.layout.ColumnLayout;
import org.nokarin.nekoui.core.ui.layout.UIAnchor;
import org.nokarin.nekoui.core.ui.widget.AnimatedWidget;
import org.nokarin.nekoui.core.ui.widget.VersionInfoWidget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.NotNull;
import com.mojang.realmsclient.RealmsMainScreen;

import java.util.Objects;

public class TitleScreen extends Screen {
    private long startTime = -1;

    ResourceLocation VERSION_INFO_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/version_info.png");
    ResourceLocation SINGLEPLAYER_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/sword_icon.png");
    ResourceLocation MULTIPLAYER_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/signal_icon.png");
    ResourceLocation OPTIONS_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/settings_icon.png");
    ResourceLocation REALMS_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/realms_icon.png");
    ResourceLocation EXIT_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/exit_icon.png");
    ResourceLocation MODS_ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(Constants.MOD_NAMESPACE, "textures/gui/cube_icon.png");

    public TitleScreen() {
        super(Component.literal("Title Screen"));
    }

    @Override
    protected void init() {
        final Minecraft client = Minecraft.getInstance();

        if (!Config.hasAgreed()) {
            client.setScreen(new AgreementPopupScreen(this));
            return;
        }

        ColumnLayout menuLayout = new ColumnLayout(UIAnchor.CENTER_LEFT, 4);

        menuLayout.add(new VersionInfoWidget(0, 0, 120, 50, VERSION_INFO_TEXTURE, 0.8f));

        // Text Button
        menuLayout.add(new TextIconButton(0, 0, 120, 45, Component.translatable("nekoui.menu.play"), button -> {
            client.setScreen(new SelectWorldScreen(this));
        }, TextIconButton.TextAlign.LEFT, SINGLEPLAYER_ICON_TEXTURE, 1.8f, 35));

        menuLayout.add(new TextIconButton(0, 0, 120, 20, Component.translatable("nekoui.menu.multiplayer"), button -> {
            client.setScreen(new JoinMultiplayerScreen(this));
        }, TextIconButton.TextAlign.LEFT, MULTIPLAYER_ICON_TEXTURE, 1f, 12));

        menuLayout.add(new TextIconButton(0, 0, 120, 20, Component.translatable("nekoui.menu.options"), button -> {
            client.setScreen(new OptionsScreen(this, client.options));
        }, TextIconButton.TextAlign.LEFT, OPTIONS_ICON_TEXTURE, 1f, 12));

        menuLayout.add(new TextIconButton(0, 0, 120, 20, Component.translatable("nekoui.menu.realms"), button -> {
            client.setScreen(new RealmsMainScreen(this));
        }, TextIconButton.TextAlign.LEFT, REALMS_ICON_TEXTURE, 1f, 12));

        menuLayout.add(new TextIconButton(0, 0, 120, 20, Component.translatable("nekoui.menu.mods"), button -> {
            if(Objects.equals(Constants.GAME_LOADER, "fabric")) {
                client.setScreen(new ConfigScreen(this));
            } else {
                if (Constants.MOD_SCREEN_SUPPLIER != null) {
                    client.setScreen(Constants.MOD_SCREEN_SUPPLIER.getModListScreen(this));
                }
            }
        }, TextIconButton.TextAlign.LEFT, MODS_ICON_TEXTURE, 1f, 12));

        for (var widget : menuLayout.build(this.width, this.height)) {
            AnimatedWidget animated = new AnimatedWidget(widget, AnimatedWidget.Direction.LEFT);
            this.addRenderableWidget(animated);
        }

        // Icon Button
        int size = 16;
        int quitX = UIAnchor.TOP_RIGHT.resolveX(this.width, size);
        int quitY = UIAnchor.TOP_RIGHT.resolveY(this.height, size);
        this.addRenderableWidget(new AnimatedWidget(new ImageButton(quitX, quitY, size, size, EXIT_ICON_TEXTURE, button -> {
            client.stop();
        }, Component.translatable("nekoui.menu.close")), AnimatedWidget.Direction.RIGHT));

        if (minecraft != null && minecraft.level != null && !minecraft.getDebugOverlay().showDebugScreen()) {
            minecraft.getDebugOverlay().toggleOverlay();
        }
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        BackgroundBuilder.renderBackground(graphics, this.width, this.height);

        int gradientWidth = this.width / 3;
        int height = this.height;

        for (int x = 0; x < gradientWidth; x++) {
            float progress = x / (float) gradientWidth;
            int alpha = (int) ((1.0f - progress) * 200);
            int color = (alpha << 24);

            graphics.fill(x, 0, x + 1, height, color);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        final Minecraft client = Minecraft.getInstance();

        this.renderBackground(graphics, mouseX, mouseY, delta);

        if (startTime == -1) {
            startTime = System.currentTimeMillis();
        }

        long elapsed = System.currentTimeMillis() - startTime;
        int versionFadeAlpha = Math.min(255, (int) (elapsed / 4));

        int alpha = versionFadeAlpha << 24;
        int whiteWithAlpha = 0xFFFFFF | alpha;

        // Minecraft Version
        int mcVersionX = UIAnchor.BOTTOM_LEFT.resolveX(this.width, 10);
        int mcVersionY = UIAnchor.BOTTOM_LEFT.resolveY(this.height, 10);
        float scale = 0.75f;
        graphics.pose().pushPose();
        graphics.pose().scale(scale, scale, 1.0f);
        graphics.drawString(client.font, "Minecraft " + Constants.MCVersion + " © Mojang AB", (int)(mcVersionX / scale), (int)(mcVersionY / scale), whiteWithAlpha);
        graphics.pose().popPose();

        super.render(graphics, mouseX, mouseY, delta);
    }
}
