package com.brokenedtz.nekoui.forge.config.screen;

import java.util.function.BiFunction;

import com.brokenedtz.nekoui.forge.config.Config;
import com.mojang.authlib.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screens.Screen;

public class ForgeConfigScreen extends ConfigScreen implements BiFunction<MinecraftClient, Screen, Screen> {
    public ForgeConfigScreen(Config config) {
        super(config);
    }

    public Screen apply(MinecraftClient minecraftClient, Screen screen) {
        return screenBuilder(screen);
    }
}