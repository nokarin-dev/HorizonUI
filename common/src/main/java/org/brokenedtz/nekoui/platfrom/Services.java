package org.brokenedtz.nekoui.platfrom;

import org.brokenedtz.nekoui.platfrom.services.IPlatformHelper;

import java.util.ServiceLoader;

public class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    public static <T> T load(Class<T> clazz) {
        return ServiceLoader.load(clazz).findFirst().orElseThrow(() -> new NullPointerException("NekoUI > Failed to load service for " + clazz.getName()));
    }
}
