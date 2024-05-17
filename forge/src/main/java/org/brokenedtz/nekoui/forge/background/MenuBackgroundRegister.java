package org.brokenedtz.nekoui.forge.background;

import org.brokenedtz.nekoui.forge.NekoUIForge;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class MenuBackgroundRegister {
    private static final Map<String, MenuBackgroundBuilder<?>> BACKGROUNDS = new LinkedHashMap<>();

    public static void register(@NotNull MenuBackgroundBuilder<?> builder) {
        if (BACKGROUNDS.containsKey(Objects.requireNonNull(builder.getIdentifier()))) {
            NekoUIForge.LOGGER.warn("NekoUI > Menu background with identifier '" + builder.getIdentifier() + "' already registered! Overriding background!");
        }
        BACKGROUNDS.put(builder.getIdentifier(), builder);
    }
}
