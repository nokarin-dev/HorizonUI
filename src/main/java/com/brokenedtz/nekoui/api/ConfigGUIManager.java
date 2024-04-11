package com.brokenedtz.nekoui.api;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;

public interface ConfigGUIManager {
    static void hideConfigPauseMenuButton() {
        ConfigGUIManagerProxy.getSimpleConfigGUIManager().setAddButton(false);
    }

    void setAddButton(boolean var1);

    boolean hasConfigGUI(String var1);

    @Nullable Screen getConfigGUI(String var1, Screen var2);

    default @Nullable Screen getConfigGUI(String modId) {
        return this.getConfigGUI(modId, Minecraft.getInstance().screen);
    }

    void showConfigGUI(String var1);

    void showModListGUI();

    void showConfigHotkeysGUI();
}
