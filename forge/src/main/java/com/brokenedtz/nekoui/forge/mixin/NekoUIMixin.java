package com.brokenedtz.nekoui.forge.mixin;

import com.brokenedtz.nekoui.forge.NekoUIForge;
import net.minecraft.client.gui.screens.TitleScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class NekoUIMixin {
    @Inject(at = @At("HEAD"), method = "init()V")
    private void init(CallbackInfo info) {
        NekoUIForge.LOGGER.info("This line is printed by an nekoui mixin!");
    }
}