/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.mixin.common.client;

import org.nokarin.horizonui.HorizonUI;
import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.background.BackgroundBuilder;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftCloseMixin {
    @Inject(method = "close", at = @At("HEAD"))
    private void horizonui$onClose(CallbackInfo ci) {
        Constants.IS_GAME_CLOSING = true;
        BackgroundBuilder.shutdown();
        HorizonUI.DISCORD_RPC.shutdown();
    }
}
