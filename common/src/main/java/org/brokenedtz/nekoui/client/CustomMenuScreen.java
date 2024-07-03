package org.brokenedtz.nekoui.client;

import net.minecraft.client.Minecraft;
import org.brokenedtz.nekoui.client.gui.button.ButtonBuilder;
import org.brokenedtz.nekoui.client.gui.button.IconButton;

import com.mojang.realmsclient.RealmsMainScreen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.NotNull;

public class CustomMenuScreen extends Screen {
    private static final ResourceLocation PLAY_ICON_TEXTURE = new ResourceLocation("nekoui", "textures/gui/play_icon.png");
    private static final ResourceLocation QUIT_ICON_TEXTURE = new ResourceLocation("nekoui", "textures/gui/quit_icon.png");
    private static final ResourceLocation OPTIONS_ICON_TEXTURE = new ResourceLocation("nekoui", "textures/gui/options_icon.png");
    private static final ResourceLocation LOGO_TEXTURE = new ResourceLocation("nekoui", "textures/gui/neko_studios.png");

    protected Minecraft minecraft;

    public CustomMenuScreen() {
        super(Component.translatable("menu.game"));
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
                buttonPosition + 55, buttonY, modsButtonWidth, 20,
                modsText,
                button -> {
                    this.minecraft.setScreen(null);
                }));

        // realms button
        this.addRenderableWidget(new ButtonBuilder(
                buttonPosition + 95, buttonY, realmsButtonWidth, 20,
                realmsText,
                button -> {
                    this.minecraft.setScreen(new RealmsMainScreen(this));
                }));

        // play button
        this.addRenderableWidget(new IconButton(
                buttonPosition + 5, y - 25, 130, 50, PLAY_ICON_TEXTURE, 130, 50, playText,
                button -> {
                    // play
                }, true, 10, 2));
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics) {
        BackgroundBuilder.renderBackground(graphics, this.width, this.height);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics);

        // headline
        int lineHeight = 25;
        int lineWidth = this.width;
        int lineColor = 0xCC000000;
        graphics.fill(0, 0, lineWidth, lineHeight, lineColor);

        // nekoui studio
        int logoX = 5;
        int logoY = -4;
        graphics.blit(LOGO_TEXTURE, logoX, logoY, 0, 0, 62, 32, 62, 32);

        super.render(graphics, mouseX, mouseY, delta);
    }
}
