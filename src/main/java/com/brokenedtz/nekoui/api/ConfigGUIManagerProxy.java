package com.brokenedtz.nekoui.api;

import java.lang.reflect.Field;
import org.jetbrains.annotations.NotNull;

class ConfigGUIManagerProxy {
    private static ConfigGUIManager manager;

    ConfigGUIManagerProxy() {
    }

    static @NotNull ConfigGUIManager getSimpleConfigGUIManager() {
        if (manager != null) {
            return manager;
        } else {
            try {
                Class<?> cls = Class.forName("com.brokenedtz.nekoui.core.SimpleConfigGUIManagerImpl");
                Field inst = cls.getDeclaredField("INSTANCE");
                inst.setAccessible(true);
                return manager = (ConfigGUIManager)inst.get((Object)null);
            } catch (ClassNotFoundException var2) {
                throw new RuntimeException("Missing NekoUI runtime. One of your mods depends on NekoUI, which is not present.", var2);
            } catch (IllegalAccessException | ClassCastException | NoSuchFieldException var3) {
                throw new RuntimeException("Error loading NekoUI runtime. You may report this bug to the NekoUI issue tracker.", var3);
            }
        }
    }
}
