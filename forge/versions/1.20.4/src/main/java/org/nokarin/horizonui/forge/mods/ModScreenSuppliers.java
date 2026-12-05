/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.forge.mods;

import org.nokarin.horizonui.core.Constants.ModScreenSupplier;
import org.nokarin.horizonui.utils.ModListScreens;

import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.gui.ModListScreen;

public class ModScreenSuppliers implements ModScreenSupplier {
    @Override
    public Screen getModListScreen(Screen parentScreen) {
        Screen better = ModListScreens.betterModList(parentScreen);
        if (better != null) {
            return better;
        }
        return new ModListScreen(parentScreen);
    }
}