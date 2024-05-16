package org.brokenedtz.nekoui.forge.config;

import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import org.brokenedtz.nekoui.forge.config.screen.ScreenBuilder;

public class Config {
    public Config() {

    }

    public static void registerModsPage() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () ->
                new ConfigScreenHandler.ConfigScreenFactory((client, parent) ->
                        ScreenBuilder.getConfigBuilder().setParentScreen(parent).build()));
    }
}
