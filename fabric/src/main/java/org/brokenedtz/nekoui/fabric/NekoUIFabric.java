package org.brokenedtz.nekoui.fabric;

import org.brokenedtz.nekoui.NekoUI;
import net.fabricmc.api.ModInitializer;

public class NekoUIFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        NekoUI.init();
    }
}