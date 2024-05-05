package com.brokenedtz.nekoui.forge.config.screen;

import com.brokenedtz.nekoui.forge.config.Config;
import com.brokenedtz.nekoui.forge.config.ConfigItem;
import com.brokenedtz.nekoui.forge.config.ConfigItemGroup;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.stream.Collectors;

public abstract class ConfigScreen {
    protected static Config config;

    protected static ConfigCategory createCategory(ConfigBuilder builder, String categoryName) {
        return builder.getOrCreateCategory(Component.translatable(categoryName));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    protected static AbstractConfigListEntry<?> createConfigItem(ConfigItem<?> con, ConfigEntryBuilder entryBuilder, String superGroupName) {
        if (con instanceof ConfigItemGroup) {
            List<AbstractConfigListEntry> subItems = ((ConfigItemGroup) con)
                    .getConfigs()
                    .stream()
                    .map(configItem ->
                            createConfigItem(configItem, entryBuilder, superGroupName + "." + con.getName()))
                    .collect(Collectors.toList());
            SubCategoryBuilder groupCategory = entryBuilder.startSubCategory(Component.translatable(superGroupName + "." + con.getName()), subItems);
            return groupCategory.build();
        }
        return ConfigScreenBuilders.getEntryBuilder(con).getConfigEntry((ConfigItem) con, entryBuilder, config);
    }

    public ConfigScreen(Config config) {
        ConfigScreen.config = config;
    }

    public static Screen screenBuilder(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("config." + config.getID()));
        builder.setSavingRunnable(config::saveConfig);

        ConfigEntryBuilder entryBuilder = ConfigEntryBuilder.create();

        config.getConfigs().forEach(group -> {
            ConfigCategory groupCategory = createCategory(builder, "config." + config.getID() + "." + group.getName());
            group.getConfigs().forEach(configItem -> {
                AbstractConfigListEntry<?> entry = createConfigItem(configItem, entryBuilder, group.getName());
                groupCategory.addEntry(entry);
            });
        });
        return builder.build();
    }
}