/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.mixin.common.client;

import org.nokarin.horizonui.utils.McCompat;

import org.nokarin.horizonui.core.background.BackgroundBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

import com.mojang.blaze3d.systems.RenderSystem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Inject(method = "extractMenuBackground", at = @At("HEAD"))
    private void horizonui$renderMenuBackground(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();

        if (client.level != null) {
            return;
        }

        McCompat.enableBlend();
        McCompat.defaultBlendFunc();

        BackgroundBuilder.renderStaticBackground(graphics,
                client.getWindow().getGuiScaledWidth(),
                client.getWindow().getGuiScaledHeight()
        );

        McCompat.disableBlend();
    }
}
