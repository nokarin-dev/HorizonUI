package com.brokenedtz.nekoui.api;

import java.util.Optional;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModInfo;
import org.jetbrains.annotations.ApiStatus.Internal;

class ConfigProxy {
    private static Boolean runtimePresent = null;

    ConfigProxy() {
    }

    public static boolean isRuntimePresent() {
        if (runtimePresent != null) {
            return runtimePresent;
        } else {
            try {
                Class.forName("com.brokenedtz.nekoui.core.SimpleConfigImpl");
                return runtimePresent = true;
            } catch (ClassNotFoundException var1) {
                return runtimePresent = false;
            }
        }
    }

    @Internal
    public static String getModNameOrId(String modId) {
        Optional<IModInfo> first = ModList.get().getMods().stream().filter((m) -> {
            return modId.equals(m.getModId());
        }).findFirst();
        return first.isPresent() ? ((IModInfo)first.get()).getDisplayName() : modId;
    }
}
