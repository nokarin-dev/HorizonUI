package com.brokenedtz.nekoui.forge;

import dev.architectury.platform.forge.EventBuses;

import net.minecraft.client.Minecraft;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(NekoUIForge.MOD_ID)
public class NekoUIForge {
    public static final String MOD_ID = "nekoui_id";
    public static final Logger LOGGER = LogManager.getLogger();

    public NekoUIForge() {
        // Submit our event bus to let architectury register our content on the right time
        EventBuses.registerModEventBus(NekoUIForge.MOD_ID, FMLJavaModLoadingContext.get().getModEventBus());
        init();
    }

    public static void init() {
    }

    @SubscribeEvent
    public void clientSetup(final FMLClientSetupEvent event) {
        LOGGER.info("NekoUI > 1.0-SNAPSHOT, we're on Minecraft version {}!", Minecraft.getInstance().getLaunchedVersion());
    }
}