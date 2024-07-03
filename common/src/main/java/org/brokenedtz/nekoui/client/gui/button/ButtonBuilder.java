package org.brokenedtz.nekoui.client.gui.button;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class ButtonBuilder extends Button {
    public ButtonBuilder(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        Minecraft minecraft = Minecraft.getInstance();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        int color = 0xFFAAAAAA;
        String message = this.getMessage().getString();
        int x = this.getX();
        int y = this.getY();
        int width = this.width;
        int height = this.height;

        graphics.drawCenteredString(minecraft.font, message, x + width / 2 + 1, y + (height - 8) / 2, color);
        graphics.drawCenteredString(minecraft.font, message, x + width / 2 - 1, y + (height - 8) / 2, color);
        graphics.drawCenteredString(minecraft.font, message, x + width / 2, y + (height - 8) / 2 + 1, color);
        graphics.drawCenteredString(minecraft.font, message, x + width / 2, y + (height - 8) / 2 - 1, color);
        graphics.drawCenteredString(minecraft.font, message, x + width / 2, y + (height - 8) / 2, color);
    }
}
