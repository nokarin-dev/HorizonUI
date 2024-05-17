package org.brokenedtz.nekoui.forge;

import com.mojang.authlib.minecraft.client.MinecraftClient;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkConstants;
import org.brokenedtz.nekoui.NekoUI;

import dev.architectury.platform.forge.EventBuses;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.brokenedtz.nekoui.forge.config.Config;

import java.util.UUID;

@Mod(NekoUI.MOD_ID)
public class NekoUIForge {
    public static final Logger LOGGER = LogManager.getLogger();

    public NekoUIForge() {
        ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class, () -> new IExtensionPoint.DisplayTest(() -> NetworkConstants.IGNORESERVERONLY, (a, b) -> true));
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> Config::registerModsPage);

        EventBuses.registerModEventBus(NekoUI.MOD_ID, FMLJavaModLoadingContext.get().getModEventBus());
        NekoUI.init();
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