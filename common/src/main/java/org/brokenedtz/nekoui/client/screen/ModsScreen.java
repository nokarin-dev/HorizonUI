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
package org.brokenedtz.nekoui.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.brokenedtz.nekoui.impl.IModProvider;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class ModsScreen extends Screen {
    private ModList modList;
    private EditBox searchBox;
    private Button configButton;
    private Button openModsFolderButton;
    private Button doneButton;
    private IModProvider modInfoProvider;

    public ModsScreen() {
        super(Component.translatable("fml.menu.mods"));
        this.modInfoProvider = modInfoProvider;
    }

    @Override
    protected void init() {
        int buttonWidth = 200;
        int buttonHeight = 20;
        int buttonSpacing = 4;

        this.searchBox = new EditBox(this.font, this.width / 2 - buttonWidth / 2, 40, buttonWidth, buttonHeight, Component.translatable("Search"));
        this.addWidget(this.searchBox);

        this.modList = new ModList(this.minecraft, this.width, this.height, 60, this.height - 60, buttonHeight);
        this.addWidget(this.modList);

        int y = this.height - buttonHeight - buttonSpacing;
        this.openModsFolderButton = this.addRenderableWidget(Button.builder(
                Component.translatable("Open mods folder"),
                        button -> {
                            try {
                                File modsDir = new File(Minecraft.getInstance().gameDirectory, "mods");
                                if (!modsDir.exists()) {
                                    modsDir.mkdirs();
                                }
                                java.awt.Desktop.getDesktop().open(modsDir);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        })
                .bounds(this.width / 2 - buttonWidth - buttonSpacing, y, buttonWidth, buttonHeight)
                .build());
        this.doneButton = this.addRenderableWidget(Button.builder(
                Component.translatable("Done"),
                        button -> this.minecraft.setScreen(null))
                .bounds(this.width / 2 + buttonSpacing, y, buttonWidth, buttonHeight)
                .build());

        this.configButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("Config"),
                        button -> {
                        })
                .bounds(this.width / 2 - buttonWidth / 2, y - buttonHeight - buttonSpacing, buttonWidth, buttonHeight)
                .build());
        this.configButton.active = false;
        this.populateModList();
    }

    private void populateModList() {
        List<String> mods = modInfoProvider.getModNames();
        for (String mod : mods) {
            this.modList.children().add(new ModEntry(mod));
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 16777215);
        this.searchBox.render(graphics, mouseX, mouseY, partialTicks);
        this.modList.render(graphics, mouseX, mouseY, partialTicks);
        super.render(graphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(null);
    }

    public class ModList extends ObjectSelectionList<ModEntry> {
        public ModList(Minecraft client, int width, int height, int top, int bottom, int itemHeight) {
            super(client, width, height, top, bottom, itemHeight);
        }

        @Override
        protected int getScrollbarPosition() {
            return this.width - 6;
        }

        @Override
        public int getRowWidth() {
            return this.width - 12;
        }

        @Override
        protected void renderBackground(@NotNull GuiGraphics graphics) {
            ModsScreen.this.renderBackground(graphics);
        }
    }

    public static class ModEntry extends ObjectSelectionList.Entry<ModEntry> {
        private final Component modName;

        public ModEntry(String modName) {
            this.modName = Component.literal(modName);
        }

        @Override
        public void render(@NotNull GuiGraphics graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickDelta) {
            graphics.drawString(Minecraft.getInstance().font, this.modName.getString(), x + 2, y + 2, 16777215);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public @NotNull Component getNarration() {
            return Component.translatable("Mod: " + this.modName.getString());
        }
    }
}
