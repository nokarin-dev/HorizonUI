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
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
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
import org.jetbrains.annotations.NotNull;

public interface ConfigBuilderFactory {
    @NotNull ConfigBuilder config(NekoConfig.Type var1);

    @NotNull ConfigBuilder config(NekoConfig.Type var1, Class<?> var2);

    @NotNull ConfigBuilder config(String var1, NekoConfig.Type var2);

    @NotNull ConfigBuilder config(String var1, NekoConfig.Type var2, Class<?> var3);

    @NotNull ConfigGroupBuilder group(String var1);

    @NotNull ConfigGroupBuilder group(String var1, boolean var2);

    @NotNull ConfigCategoryBuilder category(String var1);

    @NotNull ConfigCategoryBuilder category(String var1, Class<?> var2);

    @NotNull BooleanEntryBuilder bool(boolean var1);

    @NotNull BooleanEntryBuilder yesNo(boolean var1);

    @NotNull BooleanEntryBuilder enable(boolean var1);

    @NotNull BooleanEntryBuilder onOff(boolean var1);

    @NotNull StringEntryBuilder string(String var1);

    /** @deprecated */
    @Deprecated
    <E extends Enum<E>> @NotNull EnumEntryBuilder<E> enum_(E var1);

    <E extends Enum<E>> @NotNull EnumEntryBuilder<E> option(E var1);

    <T> @NotNull OptionEntryBuilder<@NotNull T> option(T var1, List<T> var2);

    <T> @NotNull OptionEntryBuilder<@NotNull T> option(T var1, Supplier<List<T>> var2);

    <T> @NotNull OptionEntryBuilder<@NotNull T> option(T var1, T... var2);

    @NotNull ButtonEntryBuilder button(Runnable var1);

    @NotNull ButtonEntryBuilder button(Consumer<ConfigEntryHolder> var1);

    <V, Gui, B extends ConfigEntryBuilder<V, ?, Gui, B> & AtomicEntryBuilder> @NotNull EntryButtonEntryBuilder<V, Gui, B> button(B var1, Consumer<V> var2);

    <V, Gui, B extends ConfigEntryBuilder<V, ?, Gui, B> & AtomicEntryBuilder> @NotNull EntryButtonEntryBuilder<V, Gui, B> button(B var1, BiConsumer<V, ConfigEntryHolder> var2);

    @NotNull PresetSwitcherEntryBuilder globalPresetSwitcher(Map<String, Map<String, Object>> var1, String var2);

    @NotNull PresetSwitcherEntryBuilder localPresetSwitcher(Map<String, Map<String, Object>> var1, String var2);

    default @NotNull Map<String, Map<String, Object>> presets(PresetBuilder... presets) {
        Map<String, Map<String, Object>> map = new LinkedHashMap();
        Arrays.stream(presets).forEachOrdered((p) -> {
            map.put(p.name, p.build());
        });
        return Collections.unmodifiableMap(map);
    }

    @NotNull
    default @NotNull PresetBuilder preset(String name) {
        return new PresetBuilder(name);
    }

    /** @deprecated */
    @Deprecated
    @NotNull ByteEntryBuilder number(byte var1);

    /** @deprecated */
    @Deprecated
    @NotNull ByteEntryBuilder number(byte var1, byte var2);

    /** @deprecated */
    @Deprecated
    @NotNull ByteEntryBuilder number(byte var1, byte var2, byte var3);

    /** @deprecated */
    @Deprecated
    @NotNull ShortEntryBuilder number(short var1);

    /** @deprecated */
    @Deprecated
    @NotNull ShortEntryBuilder number(short var1, short var2);

    /** @deprecated */
    @Deprecated
    @NotNull ShortEntryBuilder number(short var1, short var2, short var3);

    @NotNull IntegerEntryBuilder number(int var1);

    @NotNull IntegerEntryBuilder number(int var1, int var2);

    @NotNull IntegerEntryBuilder number(int var1, int var2, int var3);

    @NotNull IntegerEntryBuilder percent(int var1);

    @NotNull LongEntryBuilder number(long var1);

    @NotNull LongEntryBuilder number(long var1, long var3);

    @NotNull LongEntryBuilder number(long var1, long var3, long var5);

    @NotNull FloatEntryBuilder number(float var1);

    @NotNull FloatEntryBuilder number(float var1, float var2);

    @NotNull FloatEntryBuilder number(float var1, float var2, float var3);

    @NotNull FloatEntryBuilder percent(float var1);

    @NotNull DoubleEntryBuilder number(double var1);

    @NotNull DoubleEntryBuilder number(double var1, double var3);

    @NotNull DoubleEntryBuilder number(double var1, double var3, double var5);

    @NotNull DoubleEntryBuilder percent(double var1);

    @NotNull FloatEntryBuilder fraction(float var1);

    @NotNull DoubleEntryBuilder fraction(double var1);

    @NotNull FloatEntryBuilder volume(float var1);

    @NotNull FloatEntryBuilder volume();

    @NotNull DoubleEntryBuilder volume(double var1);

    @NotNull DoubleRangeEntryBuilder range(DoubleRange var1);

    @NotNull DoubleRangeEntryBuilder range(double var1, double var3);

    @NotNull FloatRangeEntryBuilder range(FloatRange var1);

    @NotNull FloatRangeEntryBuilder range(float var1, float var2);

    @NotNull LongRangeEntryBuilder range(LongRange var1);

    @NotNull LongRangeEntryBuilder range(long var1, long var3);

    @NotNull IntegerRangeEntryBuilder range(IntRange var1);

    @NotNull IntegerRangeEntryBuilder range(int var1, int var2);

    @NotNull ColorEntryBuilder color(Color var1);

    @NotNull PatternEntryBuilder pattern(Pattern var1);

    @NotNull PatternEntryBuilder pattern(String var1);

    @NotNull PatternEntryBuilder pattern(String var1, int var2);

    <V> @NotNull SerializableEntryBuilder<V, ?> entry(V var1, Function<V, String> var2, Function<String, Optional<V>> var3);

    <V> @NotNull ISerializableEntryBuilder<V> entry(V var1, ConfigEntrySerializer<V> var2);

    <V extends ISerializableConfigEntry<V>> @NotNull ISerializableEntryBuilder<V> entry(V var1);

    <B> @NotNull BeanEntryBuilder<B> bean(B var1);

    @NotNull CommentedConfigEntryBuilder nightConfig(CommentedConfig var1);

    @NotNull TagEntryBuilder tag(Tag var1);

    @NotNull CompoundTagEntryBuilder compoundTag(CompoundTag var1);

    @NotNull ResourceLocationEntryBuilder resource(String var1);

    @NotNull ResourceLocationEntryBuilder resource(ResourceLocation var1);

    @OnlyIn(Dist.CLIENT)
    @NotNull KeyBindEntryBuilder key(ExtendedKeyBind var1);

    @OnlyIn(Dist.CLIENT)
    @NotNull KeyBindEntryBuilder key(KeyBindMapping var1);

    @OnlyIn(Dist.CLIENT)
    @NotNull KeyBindEntryBuilder key(String var1);

    @OnlyIn(Dist.CLIENT)
    @NotNull KeyBindEntryBuilder key();

    @NotNull ItemEntryBuilder item(@Nullable Item var1);

    @NotNull ItemNameEntryBuilder itemName(@Nullable ResourceLocation var1);

    @NotNull ItemNameEntryBuilder itemName(Item var1);

    @NotNull BlockEntryBuilder block(@Nullable Block var1);

    @NotNull BlockNameEntryBuilder blockName(@Nullable ResourceLocation var1);

    @NotNull BlockNameEntryBuilder blockName(Block var1);

    @NotNull FluidEntryBuilder fluid(@Nullable Fluid var1);

    @NotNull FluidNameEntryBuilder fluidName(@Nullable ResourceLocation var1);

    @NotNull FluidNameEntryBuilder fluidName(Fluid var1);

    <A, T extends ArgumentType<A>> @NotNull CommandArgumentEntryBuilder<A, T> commandArgument(T var1, ParsedArgument<A> var2);

    <A, T extends ArgumentType<A>> @NotNull CommandArgumentEntryBuilder<A, T> commandArgument(T var1, String var2);

    @NotNull StringListEntryBuilder stringList(List<String> var1);

    /** @deprecated */
    @Deprecated
    @NotNull ByteListEntryBuilder byteList(List<Byte> var1);

    /** @deprecated */
    @Deprecated
    @NotNull ShortListEntryBuilder shortList(List<Short> var1);

    @NotNull IntegerListEntryBuilder intList(List<Integer> var1);

    @NotNull LongListEntryBuilder longList(List<Long> var1);

    @NotNull FloatListEntryBuilder floatList(List<Float> var1);

    @NotNull DoubleListEntryBuilder doubleList(List<Double> var1);

    <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntryListEntryBuilder<V, C, G, Builder> list(Builder var1);

    <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntryListEntryBuilder<V, C, G, Builder> list(Builder var1, List<V> var2);

    <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntryListEntryBuilder<V, C, G, Builder> list(Builder var1, V... var2);

    <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntrySetEntryBuilder<V, C, G, Builder> set(Builder var1);

    <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntrySetEntryBuilder<V, C, G, Builder> set(Builder var1, Set<V> var2);

    <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntrySetEntryBuilder<V, C, G, Builder> set(Builder var1, V... var2);

    <K, V, KC, C, KG, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>, KeyBuilder extends ConfigEntryBuilder<K, KC, KG, KeyBuilder> & AtomicEntryBuilder> @NotNull EntryMapEntryBuilder<K, V, KC, C, KG, G, Builder, KeyBuilder> map(KeyBuilder var1, Builder var2);

    <K, V, KC, C, KG, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>, KeyBuilder extends ConfigEntryBuilder<K, KC, KG, KeyBuilder> & AtomicEntryBuilder> @NotNull EntryMapEntryBuilder<K, V, KC, C, KG, G, Builder, KeyBuilder> map(KeyBuilder var1, Builder var2, Map<K, V> var3);

    <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntryMapEntryBuilder<String, V, String, C, String, G, Builder, StringEntryBuilder> map(Builder var1);

    <V, C, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>> @NotNull EntryMapEntryBuilder<String, V, String, C, String, G, Builder, StringEntryBuilder> map(Builder var1, Map<String, V> var2);

    <K, V, KC, C, KG, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>, KeyBuilder extends ConfigEntryBuilder<K, KC, KG, KeyBuilder> & AtomicEntryBuilder> @NotNull EntryPairListEntryBuilder<K, V, KC, C, KG, G, Builder, KeyBuilder> pairList(KeyBuilder var1, Builder var2);

    <K, V, KC, C, KG, G, Builder extends ConfigEntryBuilder<V, C, G, Builder>, KeyBuilder extends ConfigEntryBuilder<K, KC, KG, KeyBuilder> & AtomicEntryBuilder> @NotNull EntryPairListEntryBuilder<K, V, KC, C, KG, G, Builder, KeyBuilder> pairList(KeyBuilder var1, Builder var2, List<Pair<K, V>> var3);

    <V, C, G, B extends ListEntryBuilder<V, C, G, B>, CV, CC, CG, CB extends ConfigEntryBuilder<CV, CC, CG, CB> & AtomicEntryBuilder> @NotNull CaptionedCollectionEntryBuilder<List<V>, List<C>, G, B, CV, CC, CG, CB> caption(CB var1, B var2);

    <V, C, G, B extends ConfigEntryBuilder<V, C, G, B>, CV, CC, CG, CB extends ConfigEntryBuilder<CV, CC, CG, CB> & AtomicEntryBuilder> @NotNull CaptionedCollectionEntryBuilder<Set<V>, Set<C>, G, EntrySetEntryBuilder<V, C, G, B>, CV, CC, CG, CB> caption(CB var1, EntrySetEntryBuilder<V, C, G, B> var2);

    <K, V, KC, C, KG, G, KB extends ConfigEntryBuilder<K, KC, KG, KB> & AtomicEntryBuilder, B extends ConfigEntryBuilder<V, C, G, B>, CV, CC, CG, CB extends ConfigEntryBuilder<CV, CC, CG, CB> & AtomicEntryBuilder> @NotNull CaptionedCollectionEntryBuilder<Map<K, V>, Map<KC, C>, Pair<KG, G>, EntryMapEntryBuilder<K, V, KC, C, KG, G, B, KB>, CV, CC, CG, CB> caption(CB var1, EntryMapEntryBuilder<K, V, KC, C, KG, G, B, KB> var2);

    <K, V, KC, C, KG, G, KB extends ConfigEntryBuilder<K, KC, KG, KB> & AtomicEntryBuilder, B extends ConfigEntryBuilder<V, C, G, B>, CV, CC, CG, CB extends ConfigEntryBuilder<CV, CC, CG, CB> & AtomicEntryBuilder> @NotNull CaptionedCollectionEntryBuilder<List<Pair<K, V>>, List<Pair<KC, C>>, Pair<KG, G>, EntryPairListEntryBuilder<K, V, KC, C, KG, G, B, KB>, CV, CC, CG, CB> caption(CB var1, EntryPairListEntryBuilder<K, V, KC, C, KG, G, B, KB> var2);

    <L, R, LC, RC, LG, RG, LB extends ConfigEntryBuilder<L, LC, LG, LB> & AtomicEntryBuilder, RB extends ConfigEntryBuilder<R, RC, RG, RB> & AtomicEntryBuilder> @NotNull EntryPairEntryBuilder<L, R, LC, RC, LG, RG> pair(LB var1, RB var2);

    <L, R, LC, RC, LG, RG, LB extends ConfigEntryBuilder<L, LC, LG, LB> & AtomicEntryBuilder, RB extends ConfigEntryBuilder<R, RC, RG, RB> & AtomicEntryBuilder> @NotNull EntryPairEntryBuilder<L, R, LC, RC, LG, RG> pair(LB var1, RB var2, Pair<L, R> var3);

    <L, M, R, LC, MC, RC, LG, MG, RG, LB extends ConfigEntryBuilder<L, LC, LG, LB> & AtomicEntryBuilder, MB extends ConfigEntryBuilder<M, MC, MG, MB> & AtomicEntryBuilder, RB extends ConfigEntryBuilder<R, RC, RG, RB> & AtomicEntryBuilder> @NotNull EntryTripleEntryBuilder<L, M, R, LC, MC, RC, LG, MG, RG> triple(LB var1, MB var2, RB var3);

    <L, M, R, LC, MC, RC, LG, MG, RG, LB extends ConfigEntryBuilder<L, LC, LG, LB> & AtomicEntryBuilder, MB extends ConfigEntryBuilder<M, MC, MG, MB> & AtomicEntryBuilder, RB extends ConfigEntryBuilder<R, RC, RG, RB> & AtomicEntryBuilder> @NotNull EntryTripleEntryBuilder<L, M, R, LC, MC, RC, LG, MG, RG> triple(LB var1, MB var2, RB var3, Triple<L, M, R> var4);

    public static class PresetBuilder {
        protected final Map<String, Object> map = new LinkedHashMap();
        protected final String name;

        protected PresetBuilder(String presetName) {
            this.name = presetName;
        }

        @NotNull
        public <V> PresetBuilder add(String path, V value) {
            this.map.put(path, value);
            return this;
        }

        @NotNull
        public PresetBuilder n(PresetBuilder nest) {
            Iterator var2 = nest.map.entrySet().iterator();

            while(var2.hasNext()) {
                Map.Entry<String, Object> e = (Map.Entry)var2.next();
                String k = (String)e.getKey();
                this.map.put(nest.name + "." + k, nest.map.get(k));
            }

            return this;
        }

        protected Map<String, Object> build() {
            return Collections.unmodifiableMap(this.map);
        }
    }
}
