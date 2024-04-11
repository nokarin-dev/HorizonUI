package com.brokenedtz.nekoui.api;

import com.brokenedtz.nekoui.api.EntryTag;
import java.util.function.Function;
import java.util.function.Supplier;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface ConfigEntryBuilder<V, Config, Gui, Self extends ConfigEntryBuilder<V, Config, Gui, Self>> extends TooltipEntryBuilder<V, Gui, Self>, ErrorEntryBuilder<V, Config, Gui, Self> {
    @Internal
    V getValue();

    @Contract(
            pure = true
    )
    @NotNull Self withValue(V var1);

    @Contract(
            pure = true
    )
    @NotNull Self tooltipArgs(Object... var1);

    @Contract(
            pure = true
    )
    @NotNull Self tooltipArgs(Supplier<Object>... var1);

    @Contract(
            pure = true
    )
    @NotNull Self nameArgs(Object... var1);

    @Contract(
            pure = true
    )
    @NotNull Self baked(Function<V, V> var1);

    @Contract(
            pure = true
    )
    @NotNull Self baked(Function<V, V> var1, Function<V, V> var2);

    @Contract(
            pure = true
    )
    <F> @NotNull Self addField(String var1, Function<V, F> var2, Class<?> var3);

    @Contract(
            pure = true
    )
    <F> @NotNull Self add_field(String var1, Function<V, F> var2, Class<?> var3);

    @Contract(
            pure = true
    )
    <F> @NotNull Self field(Function<V, F> var1, Function<F, V> var2, Class<?> var3);

    <F> @NotNull Self field(String var1, Function<V, F> var2, Class<?> var3);

    @Contract(
            pure = true
    )
    <F> @NotNull Self field(Function<V, F> var1, Class<?> var2);

    @Contract(
            pure = true
    )
    @NotNull Self restart();

    @Contract(
            pure = true
    )
    @NotNull Self restart(boolean var1);

    @Contract(
            pure = true
    )
    @NotNull Self experimental();

    @Contract(
            pure = true
    )
    @NotNull Self experimental(boolean var1);

    @Contract(
            pure = true
    )
    @NotNull Self editable(Supplier<Boolean> var1);

    @Contract(
            pure = true
    )
    @NotNull Self editable(Function<ConfigEntryHolder, Boolean> var1);

    @Contract(
            pure = true
    )
    @NotNull Self temp();

    @Contract(
            pure = true
    )
    @NotNull Self temp(boolean var1);

    @Contract(
            pure = true
    )
    @NotNull Self ignored();

    @Contract(
            pure = true
    )
    @NotNull Self ignored(boolean var1);

    @Contract(
            pure = true
    )
    @NotNull Self withTags(EntryTag... var1);

    @Contract(
            pure = true
    )
    default @NotNull Self withTags(boolean add, EntryTag... tags) {
        return add ? this.withTags(tags) : this.withoutTags(tags);
    }

    @Contract(
            pure = true
    )
    @NotNull Self withoutTags(EntryTag... var1);
}
