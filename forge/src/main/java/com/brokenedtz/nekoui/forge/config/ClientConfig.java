package com.brokenedtz.nekoui.forge.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import java.util.function.Supplier;

public class ClientConfig implements IClientConfig {
    // Forge config
    private final Supplier<Boolean> enableAnimatedBackground;
    private final Supplier<Boolean> enableWelcomeScreen;

    public static IClientConfig register(ModLoadingContext modLoadingContext) {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        ClientConfig instance = new ClientConfig(builder);
        ForgeConfigSpec config = builder.build();
        modLoadingContext.registerConfig(ModConfig.Type.CLIENT, config);
        return instance;
    }

    private ClientConfig(ForgeConfigSpec.Builder builder) {
        builder.push("NekoUI Config");
        {
            builder.comment("Enable / Disable Animated Menu Background");
            enableAnimatedBackground = builder.define("enableAnimatedBackground", true);

            builder.comment("Welcome Screen when Launching Minecraft");
            enableWelcomeScreen = builder.define("enableWelcomeScreen", true);
        }
        builder.pop();
    }

    @Override
    public boolean isAnimatedBackgroundEnabled() {
        return enableAnimatedBackground.get();
    }

    @Override
    public boolean isWelcomeScreenEnabled() {
        return enableWelcomeScreen.get();
    }
}
