package com.brokenedtz.nekoui.api;

import org.jetbrains.annotations.NotNull;

public interface ConfigCategory extends ConfigEntryHolder {
    @NotNull ConfigGroup getGroup(String var1);
}
