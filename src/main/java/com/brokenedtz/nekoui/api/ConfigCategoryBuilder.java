package com.brokenedtz.nekoui.api;

import com.brokenedtz.nekoui.api.ui.icon.Icon;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface ConfigCategoryBuilder extends ConfigEntryHolderBuilder<ConfigCategoryBuilder> {
    @Contract("_ -> this")
    @NotNull ConfigCategoryBuilder withBaker(Consumer<ConfigCategory> var1);

    @Contract("_ -> this")
    @NotNull ConfigCategoryBuilder withBackground(String var1);

    @Contract("_ -> this")
    @NotNull ConfigCategoryBuilder withBackground(ResourceLocation var1);

    @Contract("_ -> this")
    @NotNull ConfigCategoryBuilder withIcon(Icon var1);

    @Contract("_ -> this")
    @NotNull ConfigCategoryBuilder withColor(int var1);

    @Contract("_, _ -> this")
    @NotNull ConfigCategoryBuilder n(ConfigGroupBuilder var1, int var2);

    @Internal
    @Contract("_ -> this")
    @NotNull ConfigCategoryBuilder withDescription(Supplier<List<Component>> var1);
}
