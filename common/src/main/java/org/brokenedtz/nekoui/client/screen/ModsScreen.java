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
