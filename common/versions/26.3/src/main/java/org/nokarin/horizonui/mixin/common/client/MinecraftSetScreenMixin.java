/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.mixin.common.client;

import org.nokarin.horizonui.core.gui.screens.TitleScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftSetScreenMixin {
    @Inject(method = "setScreenAndShow", at = @At("HEAD"), cancellable = true)
    private void horizonui$replaceTitleScreen(Screen screen, CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;

        if (screen instanceof net.minecraft.client.gui.screens.TitleScreen) {
            if (!(mc.gui.screen() instanceof TitleScreen)) {
                mc.setScreenAndShow(new TitleScreen());
            }
            ci.cancel();
            return;
        }

        if (screen == null && mc.gui.screen() instanceof TitleScreen) {
            ci.cancel();
        }
    }
}
