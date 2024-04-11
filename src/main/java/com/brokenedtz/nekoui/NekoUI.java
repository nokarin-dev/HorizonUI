package com.brokenedtz.nekoui;

import com.brokenedtz.nekoui.api.NekoConfig;
import com.brokenedtz.nekoui.config.ClientConfig;
import net.minecraft.client.Minecraft;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.api.distmarker.Dist;

import org.jetbrains.annotations.ApiStatus.Internal;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(NekoUI.MOD_ID)
@EventBusSubscriber(value = {Dist.CLIENT}, modid = "simpleconfig", bus = Bus.MOD)
@Internal
public class NekoUI
{
    public static final String MOD_ID = "nekoui_id";
    public static final Logger LOGGER = LogManager.getLogger();
    public static NekoConfig CLIENT_CONFIG;
    public static final Logger log = LogManager.getLogger("nekoui");

    public NekoUI() {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> {
            return () -> {
                CLIENT_CONFIG = ClientConfig.build();
            };
        });
        MinecraftForge.EVENT_BUS.register(this);

        IEventBus MOD_BUS = FMLJavaModLoadingContext.get().getModEventBus();

        MOD_BUS.addListener(this::clientSetup);
    };

    private void clientSetup(final FMLClientSetupEvent event) {
        LOGGER.info("NekoUI > v1.0, we're on Minecraft version {}!", Minecraft.getInstance().getLaunchedVersion());
    }

    @SubscribeEvent
    public void explode(ExplosionEvent.Detonate event) {
        LOGGER.info("Something just blew up in {}!", event.getLevel());
    }
}
