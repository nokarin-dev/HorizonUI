package com.brokenedtz.nekoui.api;

import java.util.function.Consumer;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public interface ConfigGroupBuilder extends ConfigEntryHolderBuilder<ConfigGroupBuilder> {
    @Contract("_, _ -> this")
    @NotNull ConfigGroupBuilder n(ConfigGroupBuilder var1, int var2);

    @Contract("_ -> this")
    @NotNull ConfigGroupBuilder withBaker(Consumer<ConfigGroup> var1);

    @Contract("_, _ -> this")
    <V, C, G, B extends ConfigEntryBuilder<V, C, G, B> & AtomicEntryBuilder> @NotNull ConfigGroupBuilder caption(String var1, B var2);
}
