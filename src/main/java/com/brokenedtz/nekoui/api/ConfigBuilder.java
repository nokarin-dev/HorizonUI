package com.brokenedtz.nekoui.api;

import com.brokenedtz.nekoui.api.ui.icon.Icon;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public interface ConfigBuilder extends ConfigEntryHolderBuilder<ConfigBuilder> {
    @Contract("_ -> this")
    @NotNull ConfigBuilder withBaker(Consumer<NekoConfig> var1);

    @Contract("_ -> this")
    @NotNull ConfigBuilder withBackground(String var1);

    @Contract("_ -> this")
    @NotNull ConfigBuilder withBackground(ResourceLocation var1);

    @Contract("_ -> this")
    @NotNull ConfigBuilder withIcon(Icon var1);

    @Contract("_ -> this")
    @NotNull ConfigBuilder withColor(int var1);

    @Contract("-> this")
    @NotNull ConfigBuilder withSolidInGameBackground();

    @Contract("_ -> this")
    @NotNull ConfigBuilder withDynamicGUICategoryFilter(Predicate<SimpleConfigCategory> var1);

    @Contract("_ -> this")
    @NotNull ConfigBuilder withCommandRoot(LiteralArgumentBuilder<CommandSourceStack> var1);

    @Contract("_ -> this")
    @NotNull ConfigBuilder n(ConfigCategoryBuilder var1);

    @Contract("_, _ -> this")
    @NotNull ConfigBuilder n(ConfigCategoryBuilder var1, int var2);

    @Contract("_, _ -> this")
    @NotNull ConfigBuilder n(ConfigGroupBuilder var1, int var2);

    @NotNull NekoConfig buildAndRegister();

    @NotNull NekoConfig buildAndRegister(@NotNull IEventBus var1);
}
