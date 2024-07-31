/**
 * All Rights Reserved
 * <p>
 * Copyright © 2024 by SIT Community. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to brokenedtz.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Publicly displaying, performing, or broadcasting the Project;
 *    c. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project;
 *    d. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    e. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    f. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    g. Re-publishing, uploading, or making the Project available to the public in any form without the express written permission of the Author.
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain.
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
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.brokenedtz.nekoui.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import org.brokenedtz.nekoui.client.background.BackgroundBuilder;
import org.brokenedtz.nekoui.client.gui.button.ButtonBuilder;
import org.brokenedtz.nekoui.client.gui.button.IconButton;

import com.mojang.realmsclient.RealmsMainScreen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.brokenedtz.nekoui.core.Constants;
import org.jetbrains.annotations.NotNull;

public class CustomMenuScreen extends Screen {
    private static final ResourceLocation PLAY_ICON_TEXTURE = new ResourceLocation("nekoui", "textures/gui/play_icon.png");
    private static final ResourceLocation QUIT_ICON_TEXTURE = new ResourceLocation("nekoui", "textures/gui/quit_icon.png");
    private static final ResourceLocation OPTIONS_ICON_TEXTURE = new ResourceLocation("nekoui", "textures/gui/options_icon.png");
    private static final ResourceLocation LOGO_TEXTURE = new ResourceLocation("nekoui", "textures/gui/neko_studios.png");
    private static final ResourceLocation MC_LOGO = new ResourceLocation("nekoui", "textures/gui/mc_ui.png");
    private static final ResourceLocation NEKOUI_LOGO = new ResourceLocation("nekoui", "textures/gui/neko_ui.png");
    private boolean isPlayPopupVisible = false;
    private Button singleplayerButton;
    private Button multiplayerButton;

    public CustomMenuScreen() {
        super(Component.literal("Game Menu"));
    }

    @Override
    protected void init() {
        int screenWidth = this.width;
        int screenHeight = this.height;
        int buttonHeight = screenHeight / 20;
        int y = screenHeight - (buttonHeight * 2);

        Component playText = Component.translatable("nekoui.menu.play");
        Component modsText = Component.translatable("nekoui.menu.mods");
        Component realmsText = Component.translatable("nekoui.menu.realms");

        int modsButtonWidth = font.width(modsText) + 20;
        int realmsButtonWidth = font.width(realmsText) + 20;

        int buttonPosition = 5;
        int buttonX = screenWidth - 35;
        int buttonY = 2;

        // quit button
        this.addRenderableWidget(new IconButton(
                buttonX, buttonY + 2, 16, 16, QUIT_ICON_TEXTURE, 16, 16, Component.empty(),
                button -> {
                    this.minecraft.stop();
                }, false, 0, 0));

        // options button
        this.addRenderableWidget(new IconButton(
                buttonX - 40, buttonY + 2, 16, 16, OPTIONS_ICON_TEXTURE, 16, 16, Component.empty(),
                button -> {
                    this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
                }, false, 0, 0));

        // mods button
        this.addRenderableWidget(new ButtonBuilder(
                buttonPosition + 70, buttonY, modsButtonWidth, 20,
                modsText,
                button -> {
                    if (Constants.MOD_SCREEN_SUPPLIER != null) {
                        this.minecraft.setScreen(Constants.MOD_SCREEN_SUPPLIER.getModListScreen(this));
                    }
                }));

        // realms button
        this.addRenderableWidget(new ButtonBuilder(
                buttonPosition + 115, buttonY, realmsButtonWidth, 20,
                realmsText,
                button -> {
                    this.minecraft.setScreen(new RealmsMainScreen(this));
                }));

        // play button
        this.addRenderableWidget(new IconButton(
                buttonPosition + 5, y - 25, 130, 50, PLAY_ICON_TEXTURE, 130, 50, playText,
                button -> {
                    this.isPlayPopupVisible = true;
                    this.singleplayerButton.visible = true;
                    this.multiplayerButton.visible = true;
                }, true, 10, 2));

        // singleplayer button (initially invisible)
        this.singleplayerButton = Button.builder(
                Component.translatable("menu.singleplayer"), button -> {
                    this.minecraft.setScreen(new SelectWorldScreen(this));
        }).bounds(screenWidth / 2 - 100, screenHeight / 2 - 24, 200, 20).build();
        this.singleplayerButton.visible = false;
        this.addRenderableWidget(this.singleplayerButton);

        // multiplayer button (initially invisible)
        this.multiplayerButton = Button.builder(
                Component.translatable("menu.multiplayer"), button -> {
                    this.minecraft.setScreen(new JoinMultiplayerScreen(this));
        }).bounds(screenWidth / 2 - 100, screenHeight / 2 + 4, 200, 20).build();
        this.multiplayerButton.visible = false;
        this.addRenderableWidget(this.multiplayerButton);
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics) {
        BackgroundBuilder.renderBackground(graphics, this.width, this.height);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        int screenHeight = 25;
        int screenWidth = this.width;
        int screenHeights = this.height;
        int lineColor = 0xCC000000;
        int lineX = screenWidth - 35;
        int lineY = screenHeights - 10;
        int color = 0xFFFFFF;
        int textHeight = screenHeight / 20;
        int y = screenHeights - (textHeight * 2);
        int logoX = 5;
        int logoY = -4;

        Minecraft minecraft = Minecraft.getInstance();
        this.renderBackground(graphics);

        // headline
        graphics.fill(0, 0, screenWidth, screenHeight, lineColor);

        // copyright background
        graphics.fill(lineX - 80, lineY - 20, lineX + 40, lineY + 60, lineColor);
        graphics.fill(lineX - 200, lineY - 20, lineX - 85, lineY + 60, lineColor);

        // nekoui studio
        graphics.blit(LOGO_TEXTURE, logoX, logoY, 0, 0, 62, 32, 62, 32);

        graphics.pose().pushPose();
        graphics.pose().scale(0.8F, 0.8F, 0.8F);

        // copyright text
        String minecraftC = "Minecraft 1.20.1";
        String minecraftC1 = "© Mojang AB";

        String nekoUIC = "NekoUI Java v1.0";
        String nekoUIC1 = "Alpha | NIGHTLY";

        int adjustedLineX = (int) ((lineX - 10) / 0.8F);
        int adjustedLineY = (int) ((y - 22) / 0.8F);
        int adjustedLineY1 = (int) ((y - 12) / 0.8F);
        int adjustedLineX1 = (int) ((lineX - 130) / 0.8F);

        graphics.drawCenteredString(minecraft.font, minecraftC, adjustedLineX, adjustedLineY, color);
        graphics.drawCenteredString(minecraft.font, minecraftC1, adjustedLineX, adjustedLineY1, color);
        graphics.drawCenteredString(minecraft.font, nekoUIC, adjustedLineX1, adjustedLineY, color);
        graphics.drawCenteredString(minecraft.font, nekoUIC1, adjustedLineX1, adjustedLineY1, color);
        graphics.blit(MC_LOGO, adjustedLineX - 80, adjustedLineY - 2, 0, 0, 28, 28, 28, 28);
        graphics.blit(NEKOUI_LOGO, adjustedLineX1 - 90, adjustedLineY - 10, 0, 0, 46, 46, 46, 46);

        graphics.pose().popPose();

        if (isPlayPopupVisible) {
            graphics.fill(0, 0, this.width, this.height, 0x80000000);

            this.singleplayerButton.render(graphics, mouseX, mouseY, delta);
            this.multiplayerButton.render(graphics, mouseX, mouseY, delta);
        }

        super.render(graphics, mouseX, mouseY, delta);
    }
}
