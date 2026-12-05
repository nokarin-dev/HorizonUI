/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.forge;

import org.nokarin.horizonui.core.commands.HorizonUICommand;
import org.nokarin.horizonui.core.config.screen.ConfigScreen;
import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.forge.mods.ModScreenSuppliers;
import org.nokarin.horizonui.utils.MappingUtils;
import org.nokarin.horizonui.utils.OSUtils;
import org.nokarin.horizonui.HorizonUI;

import net.minecraft.client.gui.screens.TitleScreen;

import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.common.Mod;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;

@Mod(Constants.MOD_ID)
public class HorizonUIForge {
    public HorizonUIForge(FMLJavaModLoadingContext context) {
        if (OSUtils.JAVA_SPEC < 1.8f) {
            throw new UnsupportedOperationException(String.format("HorizonUI > Incompatible JVM!!! %1$s requires Java 8 or above to work properly!", Constants.MOD_ID));
        }

        if (FMLEnvironment.dist.isClient()) {
            try {
                context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () ->
                        new ConfigScreenHandler.ConfigScreenFactory((client, parent) ->
                                new ConfigScreen(parent)));
                Constants.LOG.info("HorizonUI > %1$s-%2$s, Successfully resgiter GUI Config", Constants.VERSION_ID, Constants.VERSION_TYPE);
            } catch (Throwable ex) {
                Constants.LOG.error("HorizonUI > %1$s-%2$s, Failed while register GUI Config", Constants.VERSION_ID, Constants.VERSION_TYPE, ex);
            }

            MappingUtils.setFilePath("/mappings-forge.srg");

            Constants.MOD_COUNT_SUPPLIER = () -> ModList.get().getMods().size();
            Constants.MOD_SCREEN_SUPPLIER = new ModScreenSuppliers();
            Constants.GAME_LOADER = "forge";

            Mixins.addConfiguration("horizonui.mixins.json");
            MixinEnvironment.getDefaultEnvironment().setObfuscationContext("searge");

            new HorizonUI(this::setupIntegrations);

            MinecraftForge.EVENT_BUS.addListener(this::onScreenOpen);
        } else {
            Constants.LOG.info("HorizonUI > %1$s-%2$s, Disabling, as it is client side only.", Constants.VERSION_ID, Constants.VERSION_TYPE);
        }
    }

    public void setupIntegrations() {
    }

    @SubscribeEvent
    public void onScreenOpen(ScreenEvent.@NotNull Opening event) {
        if (event.getScreen() instanceof TitleScreen) {
            event.setNewScreen(new org.nokarin.horizonui.core.gui.screens.TitleScreen());
        }
    }

    @SubscribeEvent
    public void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        HorizonUICommand.register(event.getDispatcher());
    }
}
