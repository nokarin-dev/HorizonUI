package com.brokenedtz.nekoui.fabric;

import com.brokenedtz.nekoui.NekoUI;
import net.fabricmc.api.ModInitializer;

public class NekoUIFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        NekoUI.init();
    }
}