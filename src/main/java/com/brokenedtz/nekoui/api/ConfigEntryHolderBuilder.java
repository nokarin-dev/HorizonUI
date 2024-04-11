package com.brokenedtz.nekoui.api;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public interface ConfigEntryHolderBuilder<Builder extends ConfigEntryHolderBuilder<Builder>> {
    @Contract("-> this")
    @NotNull Builder restart();

    @Contract("_, _ -> this")
    @NotNull Builder add(String var1, ConfigEntryBuilder<?, ?, ?, ?> var2);

    @Contract("_, _ -> this")
    @NotNull Builder text(String var1, Object... var2);

    @Contract("_ -> this")
    @NotNull Builder text(Component var1);

    @Contract("_ -> this")
    @NotNull Builder text(Supplier<Component> var1);

    @Contract("_ -> this")
    @NotNull Builder n(ConfigGroupBuilder var1);
}
