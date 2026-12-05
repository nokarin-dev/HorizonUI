/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.mixin.common.client;

import org.nokarin.horizonui.utils.WindowTitleManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftWindowTitleMixin {
    @Inject(method = "setScreenAndShow", at = @At("RETURN"))
    private void horizonui$onSetScreen(Screen screen, CallbackInfo ci) {
        WindowTitleManager.updateTitle(screen);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void horizonui$onTick(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.level != null && mc.gui.screen() == null) {
            WindowTitleManager.updateInGameTitle();
        }
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void horizonui$onClose(CallbackInfo ci) {
        WindowTitleManager.reset();
    }
}
