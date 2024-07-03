package org.brokenedtz.nekoui.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import org.brokenedtz.nekoui.config.Config.Background;
import org.jetbrains.annotations.NotNull;

public class BackgroundBuilder extends TitleScreen {
    public static Background selectedBackground = Background.MIYU;
    private static boolean isMusicPaused = false;

    public static void selectBackground(Background background) {
        selectedBackground = background;
        changeMusic(background.getMusicKey());
    }

    public static void changeMusic(String musicKey) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getSoundManager().stop();
        minecraft.getSoundManager().play(SimpleSoundInstance.forMusic(SoundEvent.createVariableRangeEvent(new ResourceLocation(musicKey))));
        isMusicPaused = false;
    }

    public static void stopMusic() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getSoundManager().stop();
        isMusicPaused = false;
    }

    public static void pauseMusic() {
        if (!isMusicPaused) {
            Minecraft.getInstance().getSoundManager().pause();
            isMusicPaused = true;
        }
    }

    public static void resumeMusic() {
        if (isMusicPaused) {
            Minecraft.getInstance().getSoundManager().resume();
            isMusicPaused = false;
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
    }

    public static void renderBackground(GuiGraphics graphics, int width, int height) {
        RenderSystem.setShaderTexture(0, new ResourceLocation(selectedBackground.getPath()));
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(new ResourceLocation(selectedBackground.getPath()), 0, 0, 0, 0, width, height, width, height);
    }
}
