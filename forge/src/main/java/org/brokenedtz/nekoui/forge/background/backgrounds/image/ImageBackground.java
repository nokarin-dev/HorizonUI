package org.brokenedtz.nekoui.forge.background.backgrounds.image;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.resources.ResourceLocation;
import org.brokenedtz.nekoui.forge.background.MenuBackground;
import org.brokenedtz.nekoui.forge.background.MenuBackgroundBuilder;
import org.brokenedtz.nekoui.forge.util.rendering.AspectRatio;
import org.brokenedtz.nekoui.forge.util.rendering.DrawableColor;
import org.brokenedtz.nekoui.forge.util.rendering.RenderingUtils;
import org.brokenedtz.nekoui.forge.util.resource.resources.texture.ITexture;
import org.jetbrains.annotations.NotNull;

public class ImageBackground extends MenuBackground {
    private static final DrawableColor BACKGROUND_COLOR = DrawableColor.BLACK;

    public ImageBackground(MenuBackgroundBuilder<ImageBackground> builder) {
        super(builder);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        RenderSystem.enableBlend();
        graphics.fill(0, 0, getScreenWidth(), getScreenHeight(), BACKGROUND_COLOR.getColorIntWithAlpha(1.0F));

        RenderingUtils.resetShaderColor(graphics);

        ResourceLocation backgroundLocation = new ResourceLocation("nekoui:background/yuuka/yuuka1.png");
        ITexture tex = null;
        AspectRatio ratio = new AspectRatio(10, 10);

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
