package org.brokenedtz.nekoui.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import org.brokenedtz.nekoui.client.BackgroundBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class BackgroundMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void renderCustomBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        TitleScreen screen = (TitleScreen) (Object) this;
        BackgroundBuilder.renderBackground(graphics, screen.width, screen.height);
    }
}
