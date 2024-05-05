package com.brokenedtz.nekoui.forge.config.screen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.brokenedtz.nekoui.forge.config.*;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class ConfigScreenBuilders {
    private static final Map<Class<? extends ConfigItem<?>>, EntryBuilder<?>> COMMANDS = new HashMap<>();

    static {
        register(BooleanConfigItem.class, (EntryBuilder<Boolean>) (configItem, entryBuilder, config) -> entryBuilder.startBooleanToggle(Component.translatable(configItem.getDetails()), configItem.getValue()).setSaveConsumer(configItem::setValue).setDefaultValue(configItem::getDefaultValue).build());
        register(DoubleConfigItem.class, (EntryBuilder<Double>) (configItem, entryBuilder, config) -> {
            DoubleConfigItem doubleConfigItem = (DoubleConfigItem) configItem;
            return entryBuilder.startDoubleField(Component.translatable(doubleConfigItem.getDetails()), doubleConfigItem.getValue()).setSaveConsumer(doubleConfigItem::setValue).setDefaultValue(doubleConfigItem::getDefaultValue).setMin(doubleConfigItem.getMin()).setMax(doubleConfigItem.getMax()).build();
        });
        register(IntegerConfigItem.class, (EntryBuilder<Integer>) (configItem, entryBuilder, config) -> {
            IntegerConfigItem integerConfigItem = (IntegerConfigItem) configItem;
            return entryBuilder.startIntField(Component.translatable(integerConfigItem.getDetails()), integerConfigItem.getValue()).setSaveConsumer(integerConfigItem::setValue).setDefaultValue(integerConfigItem::getDefaultValue).setMin(integerConfigItem.getMin()).setMax(integerConfigItem.getMax()).build();
        });
        register(StringConfigItem.class, (EntryBuilder<String>) (configItem, entryBuilder, config) -> entryBuilder.startStrField(Component.translatable(configItem.getDetails()), configItem.getValue()).setSaveConsumer(configItem::setValue).setDefaultValue(configItem::getDefaultValue).build());
        register(EnumConfigItem.class, new EnumEntryBuilder<>());
        register(ArrayConfigItem.class, new ArrayEntryBuilder<>());
    }

    public static <T extends ConfigItem<?>> void register(Class<T> configItemClass, EntryBuilder<?> builder) {
        if (COMMANDS.containsKey(configItemClass)) {
            throw new IllegalArgumentException("Duplicate entries for " + configItemClass.getSimpleName());
        }

        COMMANDS.put(configItemClass, builder);
    }

    @SuppressWarnings("unchecked")
    public static <T, C extends ConfigItem<T>> EntryBuilder<T> getEntryBuilder(C configItem) {
        return (EntryBuilder<T>) COMMANDS.getOrDefault(configItem.getClass(), (EntryBuilder<T>) (configItem1, entryBuilder, config) -> {
            throw new IllegalArgumentException("Unknown Config Type");
        });
    }

    public interface EntryBuilder<T> {
        AbstractConfigListEntry<?> getConfigEntry(ConfigItem<T> configItem, ConfigEntryBuilder entryBuilder, Config config);
    }

    @SuppressWarnings("all")
    private static class ArrayEntryBuilder<T> implements EntryBuilder<T[]> {
        @Override
        public AbstractConfigListEntry<?> getConfigEntry(ConfigItem<T[]> configItem, ConfigEntryBuilder entryBuilder, Config config) {
            ArrayConfigItem<T> arrayConfigItem = (ArrayConfigItem<T>) configItem;
            switch (arrayConfigItem.getDefaultValue()[0].getClass().isEnum() ? "ENUM" : arrayConfigItem.getDefaultValue()[0].getClass().getSimpleName().toUpperCase()) {
                case "BOOLEAN":
                    List<AbstractConfigListEntry> bconfigs = new ArrayList<>();
                    for (int i = 0; i < arrayConfigItem.getValue().length; i++) {
                        int finalI = i;
                        AbstractConfigListEntry<?> entry = entryBuilder.startBooleanToggle(Component.translatable(arrayConfigItem.getDetails()).append(": " + i), (Boolean) arrayConfigItem.getValue(i)).setSaveConsumer(val -> arrayConfigItem.setValue((T) val, finalI)).setDefaultValue(() -> (Boolean) arrayConfigItem.getDefaultValue(finalI)).build();
                        bconfigs.add(entry);
                    }
                    return entryBuilder.startSubCategory(Component.translatable(configItem.getDetails()), bconfigs).build();

                case "INTEGER":
                    List<AbstractConfigListEntry> iconfigs = new ArrayList<>();
                    for (int i = 0; i < arrayConfigItem.getValue().length; i++) {
                        int finalI = i;
                        AbstractConfigListEntry<?> entry = entryBuilder.startIntField(Component.translatable(arrayConfigItem.getDetails()).append(": " + i), (Integer) arrayConfigItem.getValue(i)).setSaveConsumer(val -> arrayConfigItem.setValue((T) val, finalI)).setDefaultValue(() -> (Integer) arrayConfigItem.getDefaultValue(finalI)).build();
                        iconfigs.add(entry);
                    }
                    return entryBuilder.startSubCategory(Component.translatable(configItem.getDetails()), iconfigs).build();
                case "DOUBLE":
                    List<AbstractConfigListEntry> dconfigs = new ArrayList<>();
                    for (int i = 0; i < arrayConfigItem.getValue().length; i++) {
                        int finalI = i;
                        AbstractConfigListEntry<?> entry = entryBuilder.startDoubleField(Component.translatable(arrayConfigItem.getDetails()).append(": " + i), (Double) arrayConfigItem.getValue(i)).setSaveConsumer(val -> arrayConfigItem.setValue((T) val, finalI)).setDefaultValue(() -> (Double) arrayConfigItem.getDefaultValue(finalI)).build();
                        dconfigs.add(entry);
                    }
                    return entryBuilder.startSubCategory(Component.translatable(configItem.getDetails()), dconfigs).build();

                case "STRING":
                    List<AbstractConfigListEntry> sconfigs = new ArrayList<>();
                    for (int i = 0; i < arrayConfigItem.getValue().length; i++) {
                        int finalI = i;
                        AbstractConfigListEntry<?> entry = entryBuilder.startStrField(Component.translatable(arrayConfigItem.getDetails()).append(": " + i), (String) arrayConfigItem.getValue(i)).setSaveConsumer(val -> arrayConfigItem.setValue((T) val, finalI)).setDefaultValue(() -> (String) arrayConfigItem.getDefaultValue(finalI)).build();
                        sconfigs.add(entry);
                    }
                    return entryBuilder.startSubCategory(Component.translatable(arrayConfigItem.getDetails()), sconfigs).build();

                case "ENUM":
                    return getEnumArrayEntry(entryBuilder, (ArrayConfigItem) arrayConfigItem);

                default:
                    throw new IllegalStateException("Class " + arrayConfigItem.getDefaultValue()[0].getClass().getSimpleName() + " is an unsupported type");
            }
        }

        @NotNull
        private <S extends Enum<S>> AbstractConfigListEntry<?> getEnumArrayEntry(ConfigEntryBuilder entryBuilder, ArrayConfigItem<S> arrayConfigItem) {
            List<AbstractConfigListEntry> configs = new ArrayList<>();
            for (int i = 0; i < arrayConfigItem.getValue().length; i++) {
                int finalI = i;
                AbstractConfigListEntry<?> entry = entryBuilder.startEnumSelector(Component.translatable(arrayConfigItem.getDetails()).append(": " + i), (Class<S>) ((Enum<?>) arrayConfigItem.getValue(i)).getClass().getEnumConstants()[0].getClass(), arrayConfigItem.getValue(i))
                        .setSaveConsumer(val -> arrayConfigItem.setValue((S) val, finalI))
                        .setDefaultValue(() -> (S) arrayConfigItem.getDefaultValue(finalI)).build();
                configs.add(entry);
            }

            return entryBuilder.startSubCategory(Component.translatable(arrayConfigItem.getDetails()), configs).build();
        }
    }

    private static class EnumEntryBuilder<T extends Enum<?>> implements EntryBuilder<T> {
        @SuppressWarnings("unchecked")
        @Override
        public AbstractConfigListEntry<?> getConfigEntry(ConfigItem<T> configItem, ConfigEntryBuilder entryBuilder, Config config) {
            return entryBuilder.startEnumSelector(Component.translatable(configItem.getDetails()), (Class<T>) configItem.getValue().getClass().getEnumConstants()[0].getClass(), configItem.getValue())
                    .setSaveConsumer(configItem::setValue)
                    .setDefaultValue(configItem::getValue).build();
        }
    }
}