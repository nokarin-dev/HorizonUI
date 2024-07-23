package org.brokenedtz.nekoui.forge.mods;

import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.gui.ModListScreen;
import org.brokenedtz.nekoui.core.Constants;

public class ModScreenSupplier implements Constants.ModScreenSupplier {
    @Override
    public Screen getModListScreen(Screen parentScreen) {
        return new ModListScreen(parentScreen);
    }
}