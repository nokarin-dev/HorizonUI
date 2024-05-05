package com.brokenedtz.nekoui.forge;

import com.brokenedtz.nekoui.forge.config.Config;
import com.mojang.authlib.minecraft.client.MinecraftClient;
import dev.architectury.platform.forge.EventBuses;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.UUID;

@Mod(NekoUIForge.MOD_ID)
public class NekoUIForge {
    public static final String MOD_ID = "nekoui_id";
    public static final Logger LOGGER = LogManager.getLogger();
    public static final Config CONFIG = new LoadConfig();
    public static Screen CONFIG_SCREEN;

    public NekoUIForge() {
        CONFIG.readConfigFromFile();
        MinecraftForge.EVENT_BUS.addListener(NekoUIForge::serverStoppedEvent);
        //ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, );

        // Submit our event bus to let architectury register our content on the right time
        EventBuses.registerModEventBus(NekoUIForge.MOD_ID, FMLJavaModLoadingContext.get().getModEventBus());
        init();
    }

    public static void init() {
    }

    public static void serverStoppedEvent(ServerStoppedEvent event) {
        CONFIG.saveConfig();
    }

    @SubscribeEvent
    public void clientSetup(final FMLClientSetupEvent event) {
        LOGGER.info("NekoUI > 1.0-alpha, we're on Minecraft version {}", Minecraft.getInstance().getLaunchedVersion());
    }

    @SubscribeEvent
    public static void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.warn("****************************************");
        LOGGER.warn("NekoUI > Random UUID: {}", UUID.randomUUID());
        LOGGER.warn("****************************************");
    }
}