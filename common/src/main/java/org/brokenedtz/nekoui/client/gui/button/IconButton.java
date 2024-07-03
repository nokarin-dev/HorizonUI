package org.brokenedtz.nekoui.client.gui.button;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class IconButton extends Button {
    private final ResourceLocation iconTexture;
    private final int iconWidth;
    private final int iconHeight;
    private final boolean drawText;
    private final int textOffsetX;
    private final int textOffsetY;

    public IconButton(int x, int y, int width, int height, ResourceLocation iconTexture, int iconWidth, int iconHeight, Component text, OnPress onPress, boolean drawText, int textOffsetX, int textOffsetY) {
        super(x, y, width, height, text, onPress, DEFAULT_NARRATION);
        this.iconTexture = iconTexture;
        this.iconWidth = iconWidth;
        this.iconHeight = iconHeight;
        this.drawText = drawText;
        this.textOffsetX = textOffsetX;
        this.textOffsetY = textOffsetY;
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        if (this.visible) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, this.alpha);
            RenderSystem.setShaderTexture(0, this.iconTexture);
            graphics.blit(this.iconTexture, this.getX(), this.getY(), 0, 0, this.width, this.height, this.iconWidth, this.iconHeight);

            if (this.drawText) {
                Font font = Minecraft.getInstance().font;
                int textWidth = font.width(this.getMessage());
                int textX = this.getX() + (this.width - textWidth) / 2 + this.textOffsetX;
                int textY = this.getY() + (this.height - 8) / 2 + this.textOffsetY;

                graphics.pose().pushPose();
                graphics.pose().scale(1.5f, 1.5f, 1.5f);
                int scaledTextX = (int) ((textX + 1) / 1.5f);
                int scaledTextY = (int) ((textY + 1) / 1.5f);

                graphics.drawString(font, this.getMessage().getVisualOrderText(), scaledTextX, scaledTextY, 0xFF000000, false);
                graphics.drawString(font, this.getMessage().getVisualOrderText(), scaledTextX + 1, scaledTextY, 0xFF000000, false);

                graphics.pose().popPose();
            }
        }
    }
}
