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
package org.brokenedtz.nekoui.config.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.resources.ResourceLocation;
import org.brokenedtz.nekoui.client.background.BackgroundBuilder;
import org.brokenedtz.nekoui.config.Config;
import org.brokenedtz.nekoui.config.widget.ConfigWidget;
import org.brokenedtz.nekoui.config.widget.LabelWidget;
import org.brokenedtz.nekoui.core.Constants;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.NotNull;

public class GuiConfig extends Screen {
    private final Screen parent;
    private Constants.Background selectedBackground;
    private EditBox searchBox;
    private CycleButton<Constants.Background> backgroundButton;
    private final Component note = Component.literal("This Is NekoUI Alpha Versions");

    public GuiConfig(Screen parent) {
        super(Component.literal("NekoUI Config GUI"));
        this.parent = parent;
        this.selectedBackground = Config.getInstance().background;
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(200, (width - 50 - 12) / 3);
        int buttonHeights = 20;
        int yPosition = this.height / 2 - 50;

        searchBox = new EditBox(this.font, this.width / 2 - buttonWidth / 2, yPosition - 110, buttonWidth, buttonHeights, Component.literal("Search..."));
        this.addRenderableWidget(searchBox);

        this.addRenderableWidget(new LabelWidget(this.width / 2 - 150, yPosition, Component.literal("Select Background")));

        backgroundButton = CycleButton.builder((Constants.Background background) -> Component.literal(background.name()))
                .withValues(Constants.Background.values())
                .withInitialValue(selectedBackground)
                .create(this.width / 2 - buttonWidth / 2 + 100, yPosition, buttonWidth - 50, buttonHeights, Component.literal(""), (button, background) -> {
                    selectedBackground = background;
                });
        this.addRenderableWidget(backgroundButton);

        this.addRenderableWidget(new ConfigWidget(this.width / 2 - buttonWidth / 2 + 265, yPosition + 180, buttonWidth, buttonHeights, Component.literal("Reset to Default"), button -> {
            selectedBackground = Constants.Background.STATIC;
            backgroundButton.setValue(Constants.Background.STATIC);
        }));

        this.addRenderableWidget(new ConfigWidget(this.width / 2 - buttonWidth / 2 - 170, yPosition + 180, 10, buttonHeights, Component.literal("Save"), button -> {
            Config.getInstance().background = selectedBackground;
            Config.getInstance().save();
            BackgroundBuilder.selectBackground(selectedBackground);
            this.minecraft.setScreen(parent);
        }));

        this.addRenderableWidget(new ConfigWidget(this.width / 2 - buttonWidth / 2 - 200, yPosition + 180, 10, buttonHeights, Component.literal("Exit"), button -> {
            this.minecraft.setScreen(parent);
        }));
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        graphics.drawString(this.font, note.getString(), this.width / 2 - this.font.width(note) / 2, this.height / 2 + 150, 0xFFFFFF);
        searchBox.render(graphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics) {
        RenderSystem.setShaderTexture(0, new ResourceLocation(selectedBackground.getFramePaths()[0]));
        RenderSystem.setShaderColor(0.5F, 0.5F, 0.5F, 1.0F);
        graphics.blit(new ResourceLocation(selectedBackground.getFramePaths()[0]), 0, 0, 0, 0, width, height, width, height);
    }
}
