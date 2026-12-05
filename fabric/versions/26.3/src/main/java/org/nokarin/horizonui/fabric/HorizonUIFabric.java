/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.fabric;

import org.nokarin.horizonui.HorizonUI;
import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.commands.HorizonUICommand;
import org.nokarin.horizonui.fabric.mods.ModScreenSuppliers;
import org.nokarin.horizonui.utils.OSUtils;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

public final class HorizonUIFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        try {
            if (OSUtils.JAVA_SPEC < 1.8f) {
                throw new UnsupportedOperationException(String.format("Incompatible JVM!!! %1$s requires Java 8 or above to work properly!", Constants.MOD_ID));
            }

            CommandRegistrationCallback.EVENT.register((commandDispatcher, commandBuildContext, commandSelection) -> {
                HorizonUICommand.register(commandDispatcher);
            });

            Constants.GAME_LOADER = "fabric";
            Constants.MOD_SCREEN_SUPPLIER = new ModScreenSuppliers();

            new HorizonUI(this::setupIntegrations);

            ScreenEvents.AFTER_INIT.register(this::onScreenOpen);
        } catch (Throwable ignored) {
        }
    }

    public void setupIntegrations() {
    }

    public void onScreenOpen(Minecraft client, Screen screen, int scaledWidth, int scaledHeight) {
        if(screen instanceof TitleScreen) {
            client.setScreenAndShow(new org.nokarin.horizonui.core.gui.screens.TitleScreen());
        }
    }
}
