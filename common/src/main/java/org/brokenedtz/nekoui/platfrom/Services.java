package org.brokenedtz.nekoui.platfrom;

import org.brokenedtz.nekoui.core.Constants;
import org.brokenedtz.nekoui.platfrom.services.IPlatfromHelper;

import java.util.ServiceLoader;

public class Services {
    public static final IPlatfromHelper PLATFROM  = load(IPlatfromHelper.class);

    public static <T> T load(Class<T> c) {
        final T loadedService = ServiceLoader.load(c)
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + c.getName()));
        Constants.LOG.debugInfo("Loaded {} for service {}", loadedService, c);
        return loadedService;
    }
}
