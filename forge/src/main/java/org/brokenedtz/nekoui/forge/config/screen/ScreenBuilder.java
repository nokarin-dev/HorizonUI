package org.brokenedtz.nekoui.forge.config.screen;

import me.shedaniel.clothconfig2.api.*;
import me.shedaniel.clothconfig2.gui.entries.*;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.brokenedtz.nekoui.forge.NekoUIForge;
import org.brokenedtz.nekoui.forge.config.ConfigManager;

import java.util.*;

public class ScreenBuilder {
    private static final ConfigManager CONFIG_MANAGER = new ConfigManager();
    private static final Map<String, AbstractConfigListEntry<?>> configEntries = new HashMap<>();
    public static ConfigBuilder getConfigBuilder() {
        class Pair<T, R> {
            final T t;
            final R r;

            public Pair(T t, R r) {
                this.t = t;
                this.r = r;
            }

            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (o == null || getClass() != o.getClass()) return false;

                Pair<?, ?> pair = (Pair<?, ?>) o;

                if (!Objects.equals(t, pair.t)) return false;
                return Objects.equals(r, pair.r);
            }

            @Override
            public int hashCode() {
                int result = t != null ? t.hashCode() : 0;
                result = 31 * result + (r != null ? r.hashCode() : 0);
                return result;
            }
        }

        enum DependencyEnum {
            YUUKA, SERIKA, NOA, MIYU, KOTAMA, CHISE,
        }

        ConfigBuilder builder = ConfigBuilder.create()
                .setTitle(Component.translatable("nekoui.config.title"));

        builder.setDefaultBackgroundTexture(new ResourceLocation("nekoui:background/yuuka/yuuka1.png"));
        builder.setGlobalized(true);
        builder.setGlobalizedExpanded(false);
        builder.setDoesConfirmSave(true);
        builder.getSavingRunnable();
        builder.setSavingRunnable(() -> {
            saveConfigFromBuilder();
            CONFIG_MANAGER.saveConfig();
            NekoUIForge.LOGGER.info("Configuration Saved!");
        });

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory mainCategory = builder.getOrCreateCategory(Component.translatable("nekoui.category"));
        SubCategoryBuilder subCategory= entryBuilder.startSubCategory(Component.literal("Background"))
                .setExpanded(true);

        BooleanListEntry blueArchiveBG = entryBuilder.startBooleanToggle(Component.literal("Enable Blue Archive Backrgound"), true)
                .setTooltip(Component.literal("Blue Archive Background"))
                .setDefaultValue(true).build();
        subCategory.add(blueArchiveBG);

        // Background Settings Category
        SubCategoryBuilder backgroundSettings = entryBuilder.startSubCategory(Component.literal("Background Settings"))
                .setTooltip(Component.literal("Default: YES"))
                .setRequirement(Requirement.isTrue(blueArchiveBG));

        Collection<BooleanListEntry> toggles = new LinkedList<>();
        toggles.add(entryBuilder.startBooleanToggle(Component.literal("Enable Animated Background"), true)
                .setRequirement(Requirement.isTrue(blueArchiveBG)).setTooltip(Component.literal("Default: YES"))
                .setDefaultValue(true).build());

        backgroundSettings.addAll(toggles);
        backgroundSettings.add(entryBuilder.startEnumSelector(Component.literal("Select Blue Archive Background"), DependencyEnum.class, DependencyEnum.YUUKA)
                .setRequirement(Requirement.all(toggles.stream()
                        .map(toggle -> Requirement.matches(blueArchiveBG, toggle))
                        .toArray(Requirement[]::new)))
                .setTooltip(Component.literal("Default: YUUKA"))
                .setDefaultValue(DependencyEnum.YUUKA).build());
        subCategory.add(backgroundSettings.build());

        mainCategory.addEntry(subCategory.build());
        mainCategory.addEntry(entryBuilder.startTextDescription(Component.translatable("nekoui.config.description",
                        Component.literal("NekoUI")
                                .withStyle(s -> s.withBold(true)
                                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM,
                                                new HoverEvent.ItemStackInfo(Util.make(new ItemStack(Items.PINK_WOOL),
                                                        stack -> stack.setHoverName(Component.literal("NekoUI v1.0-alpha"))
                                                .enchant(Enchantments.BLOCK_FORTUNE, 1)))))),
                        Component.translatable("nekoui.config.description.1")
                                .withStyle(s -> s.withColor(ChatFormatting.BLUE)
                                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Officials Discord Servers")))
                                        .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://discord.gg/8QnVAwUwfA")))
                )
        ).build());
        builder.transparentBackground();
        builder.doesConfirmSave();
        return builder;
    }
    private static void saveConfigFromBuilder() {
        for (Map.Entry<String, AbstractConfigListEntry<?>> entry : configEntries.entrySet()) {
            if (entry.getValue() instanceof BooleanListEntry) {
                BooleanListEntry booleanEntry = (BooleanListEntry) entry.getValue();
                CONFIG_MANAGER.setConfig(entry.getKey(), booleanEntry.getValue());
            } else if (entry.getValue() instanceof EnumListEntry) {
                EnumListEntry<?> enumEntry = (EnumListEntry<?>) entry.getValue();
                CONFIG_MANAGER.setConfig(entry.getKey(), enumEntry.getValue().name());
            }
        }
    }
}