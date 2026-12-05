/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.neoforge;

import org.nokarin.horizonui.core.commands.HorizonUICommand;
import org.nokarin.horizonui.core.config.screen.ConfigScreen;
import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.neoforge.mods.ModScreenSuppliers;
import org.nokarin.horizonui.utils.MappingUtils;
import org.nokarin.horizonui.utils.OSUtils;
import org.nokarin.horizonui.HorizonUI;

import net.minecraft.client.gui.screens.TitleScreen;

import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.ConfigScreenHandler;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;

import org.jetbrains.annotations.NotNull;

@Mod(Constants.MOD_ID)
public final class HorizonUINeoForge {
    public HorizonUINeoForge() {
        if (OSUtils.JAVA_SPEC < 1.8f) {
            throw new UnsupportedOperationException(String.format("HorizonUI > Incompatible JVM!!! %1$s requires Java 8 or above to work properly!", Constants.MOD_ID));
        }

        if (FMLEnvironment.dist.isClient()) {
            try {
                ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () ->
                        new ConfigScreenHandler.ConfigScreenFactory((client, parent) ->
                                new ConfigScreen(parent)));
                Constants.LOG.info("HorizonUI > %1$s-%2$s, Registered GUI Config", Constants.VERSION_ID, Constants.VERSION_TYPE);
            } catch (Throwable ex) {
                Constants.LOG.error("HorizonUI > %1$s-%2$s, Failed while register GUI Config", Constants.VERSION_ID, Constants.VERSION_TYPE, ex);
            }

            MappingUtils.setFilePath("/mappings-neoforge.srg");

            Constants.MOD_COUNT_SUPPLIER = () -> ModList.get().getMods().size();
            Constants.MOD_SCREEN_SUPPLIER = new ModScreenSuppliers();
            Constants.GAME_LOADER = "neoforge";

            new HorizonUI(this::setupIntegrations);

            NeoForge.EVENT_BUS.addListener(this::onScreenOpen);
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
