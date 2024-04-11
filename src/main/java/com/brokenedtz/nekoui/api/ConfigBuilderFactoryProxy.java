package com.brokenedtz.nekoui.api;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.mojang.brigadier.arguments.ArgumentType;
import endorh.simpleconfig.api.command.ParsedArgument;
import endorh.simpleconfig.api.entry.BeanEntryBuilder;
import endorh.simpleconfig.api.entry.BlockEntryBuilder;
import endorh.simpleconfig.api.entry.BlockNameEntryBuilder;
import endorh.simpleconfig.api.entry.BooleanEntryBuilder;
import endorh.simpleconfig.api.entry.ButtonEntryBuilder;
import endorh.simpleconfig.api.entry.ByteEntryBuilder;
import endorh.simpleconfig.api.entry.ByteListEntryBuilder;
import endorh.simpleconfig.api.entry.CaptionedCollectionEntryBuilder;
import endorh.simpleconfig.api.entry.ColorEntryBuilder;
import endorh.simpleconfig.api.entry.CommandArgumentEntryBuilder;
import endorh.simpleconfig.api.entry.CommentedConfigEntryBuilder;
import endorh.simpleconfig.api.entry.CompoundTagEntryBuilder;
import endorh.simpleconfig.api.entry.ConfigEntrySerializer;
import endorh.simpleconfig.api.entry.DoubleEntryBuilder;
import endorh.simpleconfig.api.entry.DoubleListEntryBuilder;
import endorh.simpleconfig.api.entry.DoubleRangeEntryBuilder;
import endorh.simpleconfig.api.entry.EntryButtonEntryBuilder;
import endorh.simpleconfig.api.entry.EntryListEntryBuilder;
import endorh.simpleconfig.api.entry.EntryMapEntryBuilder;
import endorh.simpleconfig.api.entry.EntryPairEntryBuilder;
import endorh.simpleconfig.api.entry.EntryPairListEntryBuilder;
import endorh.simpleconfig.api.entry.EntrySetEntryBuilder;
import endorh.simpleconfig.api.entry.EntryTripleEntryBuilder;
import endorh.simpleconfig.api.entry.EnumEntryBuilder;
import endorh.simpleconfig.api.entry.FloatEntryBuilder;
import endorh.simpleconfig.api.entry.FloatListEntryBuilder;
import endorh.simpleconfig.api.entry.FloatRangeEntryBuilder;
import endorh.simpleconfig.api.entry.FluidEntryBuilder;
import endorh.simpleconfig.api.entry.FluidNameEntryBuilder;
import endorh.simpleconfig.api.entry.ISerializableConfigEntry;
import endorh.simpleconfig.api.entry.ISerializableEntryBuilder;
import endorh.simpleconfig.api.entry.IntegerEntryBuilder;
import endorh.simpleconfig.api.entry.IntegerListEntryBuilder;
import endorh.simpleconfig.api.entry.IntegerRangeEntryBuilder;
import endorh.simpleconfig.api.entry.ItemEntryBuilder;
import endorh.simpleconfig.api.entry.ItemNameEntryBuilder;
import endorh.simpleconfig.api.entry.KeyBindEntryBuilder;
import endorh.simpleconfig.api.entry.ListEntryBuilder;
import endorh.simpleconfig.api.entry.LongEntryBuilder;
import endorh.simpleconfig.api.entry.LongListEntryBuilder;
import endorh.simpleconfig.api.entry.LongRangeEntryBuilder;
import endorh.simpleconfig.api.entry.OptionEntryBuilder;
import endorh.simpleconfig.api.entry.PatternEntryBuilder;
import endorh.simpleconfig.api.entry.PresetSwitcherEntryBuilder;
import endorh.simpleconfig.api.entry.ResourceLocationEntryBuilder;
import endorh.simpleconfig.api.entry.SerializableEntryBuilder;
import endorh.simpleconfig.api.entry.ShortEntryBuilder;
import endorh.simpleconfig.api.entry.ShortListEntryBuilder;
import endorh.simpleconfig.api.entry.StringEntryBuilder;
import endorh.simpleconfig.api.entry.StringListEntryBuilder;
import endorh.simpleconfig.api.entry.TagEntryBuilder;
import endorh.simpleconfig.api.range.DoubleRange;
import endorh.simpleconfig.api.range.FloatRange;
import endorh.simpleconfig.api.range.IntRange;
import endorh.simpleconfig.api.range.LongRange;
import endorh.simpleconfig.api.ui.hotkey.ExtendedKeyBind;
import endorh.simpleconfig.api.ui.hotkey.KeyBindMapping;
import java.awt.Color;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public final class ConfigBuilderFactoryProxy {
    private static ConfigBuilderFactory factory = null;

    private ConfigBuilderFactoryProxy() {
    }

    private static ConfigBuilderFactory getFactory() {
        if (factory != null) {
            return factory;
        } else {
            try {
                return factory = (ConfigBuilderFactory)Class.forName("com.brokenedtz.nekoui.core.ConfigBuilderFactoryImpl").getConstructor().newInstance();
            } catch (ClassNotFoundException var1) {
                ClassNotFoundException e = var1;
                throw new RuntimeException("Missing NekoUI runtime. One of your mods depends on NekoUI, which is not present.", e);
            } catch (IllegalAccessException | InstantiationException | InvocationTargetException | NoSuchMethodException var2) {
                ReflectiveOperationException e = var2;
                throw new RuntimeException("Error loading NekoUI runtime. You may report this bug to the NekoUI issue tracker.", e);
            }
        }
    }

    @Contract(
            pure = true
    )
    public static @NotNull ConfigBuilder config(NekoConfig.Type type) {
        return getFactory().config(type);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ConfigBuilder config(NekoConfig.Type type, Class<?> configClass) {
        return getFactory().config(type, configClass);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ConfigBuilder config(String modId, NekoConfig.Type type) {
        return getFactory().config(modId, type);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ConfigBuilder config(String modId, NekoConfig.Type type, Class<?> configClass) {
        return getFactory().config(modId, type, configClass);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ConfigGroupBuilder group(String name) {
        return getFactory().group(name);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ConfigGroupBuilder group(String name, boolean expand) {
        return getFactory().group(name, expand);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ConfigCategoryBuilder category(String name) {
        return getFactory().category(name);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ConfigCategoryBuilder category(String name, Class<?> configClass) {
        return getFactory().category(name, configClass);
    }

    @Contract(
            pure = true
    )
    public static @NotNull BooleanEntryBuilder bool(boolean value) {
        return getFactory().bool(value);
    }

    @Contract(
            pure = true
    )
    public static ConfigEntryBuilder<?, ?, ?, ?> yesNo(boolean value) {
        return getFactory().yesNo(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull BooleanEntryBuilder enable(boolean value) {
        return getFactory().enable(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull BooleanEntryBuilder onOff(boolean value) {
        return getFactory().onOff(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull StringEntryBuilder string(String value) {
        return getFactory().string(value);
    }

    /** @deprecated */
    @Deprecated
    @Contract(
            pure = true
    )
    public static <E extends Enum<E>> @NotNull EnumEntryBuilder<E> enum_(E value) {
        return getFactory().enum_(value);
    }

    @Contract(
            pure = true
    )
    public static <E extends Enum<E>> ConfigEntryBuilder<?, ?, ?, ?> option(E value) {
        return getFactory().option(value);
    }

    @Contract(
            pure = true
    )
    public static <T> @NotNull OptionEntryBuilder<T> option(T value, Supplier<List<T>> options) {
        return getFactory().option(value, options);
    }

    @Contract(
            pure = true
    )
    public static <T> @NotNull OptionEntryBuilder<T> option(T value, List<T> options) {
        return getFactory().option(value, options);
    }

    @SafeVarargs
    @Contract(
            pure = true
    )
    public static <T> @NotNull OptionEntryBuilder<T> option(T value, T... options) {
        return getFactory().option(value, options);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ButtonEntryBuilder button(Runnable action) {
        return getFactory().button(action);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ButtonEntryBuilder button(Consumer<ConfigEntryHolder> action) {
        return getFactory().button(action);
    }

    @Contract(
            pure = true
    )
    public static <V, Gui, B extends ConfigEntryBuilder<V, ?, Gui, B> & AtomicEntryBuilder> @NotNull EntryButtonEntryBuilder<V, Gui, B> button(B inner, Consumer<V> action) {
        return getFactory().button(inner, action);
    }

    @Contract(
            pure = true
    )
    public static <V, Gui, B extends ConfigEntryBuilder<V, ?, Gui, B> & AtomicEntryBuilder> @NotNull EntryButtonEntryBuilder<V, Gui, B> button(B inner, BiConsumer<V, ConfigEntryHolder> action) {
        return getFactory().button(inner, action);
    }

    @Contract(
            pure = true
    )
    public static @NotNull PresetSwitcherEntryBuilder globalPresetSwitcher(Map<String, Map<String, Object>> presets, String path) {
        return getFactory().globalPresetSwitcher(presets, path);
    }

    @Contract(
            pure = true
    )
    public static @NotNull PresetSwitcherEntryBuilder localPresetSwitcher(Map<String, Map<String, Object>> presets, String path) {
        return getFactory().localPresetSwitcher(presets, path);
    }

    @Contract(
            pure = true
    )
    public static @NotNull Map<String, Map<String, Object>> presets(ConfigBuilderFactory.PresetBuilder... presets) {
        return getFactory().presets(presets);
    }

    @Contract(
            pure = true
    )
    @NotNull
    public static ConfigBuilderFactory.@NotNull PresetBuilder preset(String name) {
        return getFactory().preset(name);
    }

    /** @deprecated */
    @Deprecated
    @Contract(
            pure = true
    )
    public static @NotNull ByteEntryBuilder number(byte value) {
        return getFactory().number(value);
    }

    /** @deprecated */
    @Deprecated
    @Contract(
            pure = true
    )
    public static @NotNull ByteEntryBuilder number(byte value, byte max) {
        return getFactory().number(value, max);
    }

    /** @deprecated */
    @Deprecated
    @Contract(
            pure = true
    )
    public static @NotNull ByteEntryBuilder number(byte value, byte min, byte max) {
        return getFactory().number(value, min, max);
    }

    /** @deprecated */
    @Deprecated
    @Contract(
            pure = true
    )
    public static @NotNull ShortEntryBuilder number(short value) {
        return getFactory().number(value);
    }

    /** @deprecated */
    @Deprecated
    @Contract(
            pure = true
    )
    public static @NotNull ShortEntryBuilder number(short value, short max) {
        return getFactory().number(value, max);
    }

    /** @deprecated */
    @Deprecated
    @Contract(
            pure = true
    )
    public static @NotNull ShortEntryBuilder number(short value, short min, short max) {
        return getFactory().number(value, min, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull IntegerEntryBuilder number(int value) {
        return getFactory().number(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull IntegerEntryBuilder number(int value, int max) {
        return getFactory().number(value, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull IntegerEntryBuilder number(int value, int min, int max) {
        return getFactory().number(value, min, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull IntegerEntryBuilder percent(int value) {
        return getFactory().percent(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull LongEntryBuilder number(long value) {
        return getFactory().number(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull LongEntryBuilder number(long value, long max) {
        return getFactory().number(value, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull LongEntryBuilder number(long value, long min, long max) {
        return getFactory().number(value, min, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FloatEntryBuilder number(float value) {
        return getFactory().number(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FloatEntryBuilder number(float value, float max) {
        return getFactory().number(value, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FloatEntryBuilder number(float value, float min, float max) {
        return getFactory().number(value, min, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FloatEntryBuilder percent(float value) {
        return getFactory().percent(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull DoubleEntryBuilder number(double value) {
        return getFactory().number(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull DoubleEntryBuilder number(double value, double max) {
        return getFactory().number(value, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull DoubleEntryBuilder number(double value, double min, double max) {
        return getFactory().number(value, min, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull DoubleEntryBuilder percent(double value) {
        return getFactory().percent(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FloatEntryBuilder fraction(float value) {
        return getFactory().fraction(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull DoubleEntryBuilder fraction(double value) {
        return getFactory().fraction(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FloatEntryBuilder volume(float value) {
        return getFactory().volume(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FloatEntryBuilder volume() {
        return getFactory().volume();
    }

    @Contract(
            pure = true
    )
    public static @NotNull DoubleEntryBuilder volume(double value) {
        return getFactory().volume(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull DoubleRangeEntryBuilder range(DoubleRange range) {
        return getFactory().range(range);
    }

    @Contract(
            pure = true
    )
    public static @NotNull DoubleRangeEntryBuilder range(double min, double max) {
        return getFactory().range(min, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FloatRangeEntryBuilder range(FloatRange range) {
        return getFactory().range(range);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FloatRangeEntryBuilder range(float min, float max) {
        return getFactory().range(min, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull LongRangeEntryBuilder range(LongRange range) {
        return getFactory().range(range);
    }

    @Contract(
            pure = true
    )
    public static @NotNull LongRangeEntryBuilder range(long min, long max) {
        return getFactory().range(min, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull IntegerRangeEntryBuilder range(IntRange range) {
        return getFactory().range(range);
    }

    @Contract(
            pure = true
    )
    public static @NotNull IntegerRangeEntryBuilder range(int min, int max) {
        return getFactory().range(min, max);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ColorEntryBuilder color(Color value) {
        return getFactory().color(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull PatternEntryBuilder pattern(Pattern pattern) {
        return getFactory().pattern(pattern);
    }

    @Contract(
            pure = true
    )
    public static @NotNull PatternEntryBuilder pattern(String pattern) {
        return getFactory().pattern(pattern);
    }

    @Contract(
            pure = true
    )
    public static @NotNull PatternEntryBuilder pattern(String pattern, int flags) {
        return getFactory().pattern(pattern, flags);
    }

    @Contract(
            pure = true
    )
    public static <V> @NotNull SerializableEntryBuilder<V, ?> entry(V value, Function<V, String> serializer, Function<String, Optional<V>> deserializer) {
        return getFactory().entry(value, serializer, deserializer);
    }

    @Contract(
            pure = true
    )
    public static <V> @NotNull ISerializableEntryBuilder<V> entry(V value, ConfigEntrySerializer<V> serializer) {
        return getFactory().entry(value, serializer);
    }

    @Contract(
            pure = true
    )
    public static <V extends ISerializableConfigEntry<V>> @NotNull ISerializableEntryBuilder<V> entry(V value) {
        return getFactory().entry(value);
    }

    @Contract(
            pure = true
    )
    public static <B> @NotNull BeanEntryBuilder<B> bean(B value) {
        return getFactory().bean(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull CommentedConfigEntryBuilder nightConfig(CommentedConfig config) {
        return getFactory().nightConfig(config);
    }

    @Contract(
            pure = true
    )
    public static @NotNull TagEntryBuilder tag(Tag value) {
        return getFactory().tag(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull CompoundTagEntryBuilder compoundTag(CompoundTag value) {
        return getFactory().compoundTag(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ResourceLocationEntryBuilder resource(String resourceName) {
        return getFactory().resource(resourceName);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ResourceLocationEntryBuilder resource(ResourceLocation value) {
        return getFactory().resource(value);
    }

    @OnlyIn(Dist.CLIENT)
    @Contract(
            pure = true
    )
    public static @NotNull KeyBindEntryBuilder key(ExtendedKeyBind keyBind) {
        return getFactory().key(keyBind);
    }

    @OnlyIn(Dist.CLIENT)
    @Contract(
            pure = true
    )
    public static @NotNull KeyBindEntryBuilder key(KeyBindMapping key) {
        return getFactory().key(key);
    }

    @OnlyIn(Dist.CLIENT)
    @Contract(
            pure = true
    )
    public static @NotNull KeyBindEntryBuilder key(String key) {
        return getFactory().key(key);
    }

    @OnlyIn(Dist.CLIENT)
    @Contract(
            pure = true
    )
    public static @NotNull KeyBindEntryBuilder key() {
        return getFactory().key();
    }

    @Contract(
            pure = true
    )
    public static @NotNull ItemEntryBuilder item(@Nullable Item value) {
        return getFactory().item(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ItemNameEntryBuilder itemName(@Nullable ResourceLocation value) {
        return getFactory().itemName(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull ItemNameEntryBuilder itemName(Item value) {
        return getFactory().itemName(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull BlockEntryBuilder block(@Nullable Block value) {
        return getFactory().block(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull BlockNameEntryBuilder blockName(@Nullable ResourceLocation value) {
        return getFactory().blockName(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull BlockNameEntryBuilder blockName(Block value) {
        return getFactory().blockName(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FluidEntryBuilder fluid(@Nullable Fluid value) {
        return getFactory().fluid(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FluidNameEntryBuilder fluidName(@Nullable ResourceLocation value) {
        return getFactory().fluidName(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FluidNameEntryBuilder fluidName(Fluid value) {
        return getFactory().fluidName(value);
    }

    @Contract(
            pure = true
    )
    public static <A, T extends ArgumentType<A>> @NotNull CommandArgumentEntryBuilder<A, T> commandArgument(T type, ParsedArgument<A> value) {
        return getFactory().commandArgument(type, value);
    }

    @Contract(
            pure = true
    )
    public static <A, T extends ArgumentType<A>> @NotNull CommandArgumentEntryBuilder<A, T> commandArgument(T type, String value) {
        return getFactory().commandArgument(type, value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull StringListEntryBuilder stringList(List<String> value) {
        return getFactory().stringList(value);
    }

    /** @deprecated */
    @Deprecated
    @Contract(
            pure = true
    )
    public static @NotNull ByteListEntryBuilder byteList(List<Byte> value) {
        return getFactory().byteList(value);
    }

    /** @deprecated */
    @Deprecated
    @Contract(
            pure = true
    )
    public static @NotNull ShortListEntryBuilder shortList(List<Short> value) {
        return getFactory().shortList(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull IntegerListEntryBuilder intList(List<Integer> value) {
        return getFactory().intList(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull LongListEntryBuilder longList(List<Long> value) {
        return getFactory().longList(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull FloatListEntryBuilder floatList(List<Float> value) {
        return getFactory().floatList(value);
    }

    @Contract(
            pure = true
    )
    public static @NotNull DoubleListEntryBuilder doubleList(List<Double> value) {
        return getFactory().doubleList(value);
    }

    @Contract(
            pure = true
    )
    public static <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntryListEntryBuilder<@NotNull V, C, G, Builder> list(Builder entry) {
        return getFactory().list(entry);
    }

    @Contract(
            pure = true
    )
    public static <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntryListEntryBuilder<@NotNull V, C, G, Builder> list(Builder entry, List<V> value) {
        return getFactory().list(entry, value);
    }

    @Contract(
            pure = true
    )
    public static <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntryListEntryBuilder<@NotNull V, C, G, Builder> list(Builder entry, V... values) {
        return getFactory().list(entry, values);
    }

    @Contract(
            pure = true
    )
    public static <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntrySetEntryBuilder<@NotNull V, C, G, Builder> set(Builder entry) {
        return getFactory().set(entry);
    }

    @Contract(
            pure = true
    )
    public static <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntrySetEntryBuilder<@NotNull V, C, G, Builder> set(Builder entry, Set<V> value) {
        return getFactory().set(entry, value);
    }

    @Contract(
            pure = true
    )
    public static <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntrySetEntryBuilder<@NotNull V, C, G, Builder> set(Builder entry, V... values) {
        return getFactory().set(entry, values);
    }

    @Contract(
            pure = true
    )
    public static <K, V, KC, C, KG, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>, KeyBuilder extends ConfigEntryBuilder<K, KC, KG, KeyBuilder> & AtomicEntryBuilder> @NotNull EntryMapEntryBuilder<@NotNull K, @NotNull V, KC, C, KG, G, Builder, KeyBuilder> map(KeyBuilder keyEntry, Builder entry) {
        return getFactory().map(keyEntry, entry);
    }

    @Contract(
            pure = true
    )
    public static <K, V, KC, C, KG, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>, KeyBuilder extends ConfigEntryBuilder<K, KC, KG, KeyBuilder> & AtomicEntryBuilder> @NotNull EntryMapEntryBuilder<@NotNull K, @NotNull V, KC, C, KG, G, Builder, KeyBuilder> map(KeyBuilder keyEntry, Builder entry, Map<K, V> value) {
        return getFactory().map(keyEntry, entry, value);
    }

    @Contract(
            pure = true
    )
    public static <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntryMapEntryBuilder<@NotNull String, @NotNull V, String, C, String, G, Builder, StringEntryBuilder> map(Builder entry) {
        return getFactory().map(entry);
    }

    @Contract(
            pure = true
    )
    public static <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntryMapEntryBuilder<@NotNull String, @NotNull V, String, C, String, G, Builder, StringEntryBuilder> map(Builder entry, Map<String, V> value) {
        return getFactory().map(entry, value);
    }

    @Contract(
            pure = true
    )
    public static <K, V, KC, C, KG, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>, KeyBuilder extends ConfigEntryBuilder<K, KC, KG, KeyBuilder> & AtomicEntryBuilder> @NotNull EntryPairListEntryBuilder<@NotNull K, @NotNull V, KC, C, KG, G, Builder, KeyBuilder> pairList(KeyBuilder keyEntry, Builder entry) {
        return getFactory().pairList(keyEntry, entry);
    }

    @Contract(
            pure = true
    )
    public static <K, V, KC, C, KG, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>, KeyBuilder extends ConfigEntryBuilder<K, KC, KG, KeyBuilder> & AtomicEntryBuilder> @NotNull EntryPairListEntryBuilder<@NotNull K, @NotNull V, KC, C, KG, G, Builder, KeyBuilder> pairList(KeyBuilder keyEntry, Builder entry, List<Pair<K, V>> value) {
        return getFactory().pairList(keyEntry, entry, value);
    }

    @Contract(
            pure = true
    )
    public static <V, C, G, B extends ListEntryBuilder<V, C, G, B>, CV, CC, CG, CB extends ConfigEntryBuilder<CV, CC, CG, CB> & AtomicEntryBuilder> @NotNull CaptionedCollectionEntryBuilder<@NotNull List<@NotNull V>, List<C>, G, B, CV, CC, CG, CB> caption(CB caption, B list) {
        return getFactory().caption(caption, list);
    }

    @Contract(
            pure = true
    )
    public static <V, C, G, B extends ConfigEntryBuilder<V, C, G, B>, CV, CC, CG, CB extends ConfigEntryBuilder<CV, CC, CG, CB> & AtomicEntryBuilder> @NotNull CaptionedCollectionEntryBuilder<@NotNull Set<@NotNull V>, Set<C>, G, EntrySetEntryBuilder<V, C, G, B>, CV, CC, CG, CB> caption(CB caption, EntrySetEntryBuilder<V, C, G, B> set) {
        return getFactory().caption(caption, set);
    }

    @Contract(
            pure = true
    )
    public static <K, V, KC, C, KG, G, KB extends ConfigEntryBuilder<K, KC, KG, KB> & AtomicEntryBuilder, B extends ConfigEntryBuilder<V, C, G, B>, CV, CC, CG, CB extends ConfigEntryBuilder<CV, CC, CG, CB> & AtomicEntryBuilder> @NotNull CaptionedCollectionEntryBuilder<@NotNull Map<@NotNull K, @NotNull V>, Map<KC, C>, Pair<KG, G>, EntryMapEntryBuilder<K, V, KC, C, KG, G, B, KB>, CV, CC, CG, CB> caption(CB caption, EntryMapEntryBuilder<K, V, KC, C, KG, G, B, KB> map) {
        return getFactory().caption(caption, map);
    }

    @Contract(
            pure = true
    )
    public static <K, V, KC, C, KG, G, KB extends ConfigEntryBuilder<K, KC, KG, KB> & AtomicEntryBuilder, B extends ConfigEntryBuilder<V, C, G, B>, CV, CC, CG, CB extends ConfigEntryBuilder<CV, CC, CG, CB> & AtomicEntryBuilder> @NotNull CaptionedCollectionEntryBuilder<@NotNull List<@NotNull Pair<@NotNull K, @NotNull V>>, List<Pair<KC, C>>, Pair<KG, G>, EntryPairListEntryBuilder<K, V, KC, C, KG, G, B, KB>, CV, CC, CG, CB> caption(CB caption, EntryPairListEntryBuilder<K, V, KC, C, KG, G, B, KB> pairList) {
        return getFactory().caption(caption, pairList);
    }

    @Contract(
            pure = true
    )
    public static <L, R, LC, RC, LG, RG, LB extends ConfigEntryBuilder<L, LC, LG, LB> & AtomicEntryBuilder, RB extends ConfigEntryBuilder<R, RC, RG, RB> & AtomicEntryBuilder> @NotNull EntryPairEntryBuilder<@NotNull L, @NotNull R, LC, RC, LG, RG> pair(LB leftEntry, RB rightEntry) {
        return getFactory().pair(leftEntry, rightEntry);
    }

    @Contract(
            pure = true
    )
    public static <L, R, LC, RC, LG, RG, LB extends ConfigEntryBuilder<L, LC, LG, LB> & AtomicEntryBuilder, RB extends ConfigEntryBuilder<R, RC, RG, RB> & AtomicEntryBuilder> @NotNull EntryPairEntryBuilder<@NotNull L, @NotNull R, LC, RC, LG, RG> pair(LB leftEntry, RB rightEntry, Pair<L, R> value) {
        return getFactory().pair(leftEntry, rightEntry, value);
    }

    @Contract(
            pure = true
    )
    public static <L, M, R, LC, MC, RC, LG, MG, RG, LB extends ConfigEntryBuilder<L, LC, LG, LB> & AtomicEntryBuilder, MB extends ConfigEntryBuilder<M, MC, MG, MB> & AtomicEntryBuilder, RB extends ConfigEntryBuilder<R, RC, RG, RB> & AtomicEntryBuilder> @NotNull EntryTripleEntryBuilder<@NotNull L, @NotNull M, @NotNull R, LC, MC, RC, LG, MG, RG> triple(LB leftEntry, MB middleEntry, RB rightEntry) {
        return getFactory().triple(leftEntry, middleEntry, rightEntry);
    }

    @Contract(
            pure = true
    )
    public static <L, M, R, LC, MC, RC, LG, MG, RG, LB extends ConfigEntryBuilder<L, LC, LG, LB> & AtomicEntryBuilder, MB extends ConfigEntryBuilder<M, MC, MG, MB> & AtomicEntryBuilder, RB extends ConfigEntryBuilder<R, RC, RG, RB> & AtomicEntryBuilder> @NotNull EntryTripleEntryBuilder<@NotNull L, @NotNull M, @NotNull R, LC, MC, RC, LG, MG, RG> triple(LB leftEntry, MB middleEntry, RB rightEntry, Triple<L, M, R> value) {
        return getFactory().triple(leftEntry, middleEntry, rightEntry, value);
    }
}
