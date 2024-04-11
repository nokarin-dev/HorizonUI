package com.brokenedtz.nekoui.api;

import org.jetbrains.annotations.NotNull;

public interface ConfigGroup extends ConfigEntryHolder {
    @NotNull ConfigCategory getCategory();

    @NotNull ConfigGroup getGroup(String var1);
}
