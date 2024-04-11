package com.brokenedtz.nekoui.api;

import com.google.common.collect.Maps;
import com.brokenedtz.nekoui.api.ui.icon.Icon;
import com.brokenedtz.nekoui.api.ui.icon.ConfigIcon.Entries;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.builder.CompareToBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EntryTag implements Comparable<EntryTag> {
    private static final Map<ChatFormatting, EntryTag> TAGS = Maps.newHashMap();
    private static final Map<ChatFormatting, EntryTag> BOOKMARKS = Maps.newHashMap();
    private static final Map<ChatFormatting, EntryTag> WRENCHES = Maps.newHashMap();
    public static final EntryTag REQUIRES_RESTART;
    public static final EntryTag EXPERIMENTAL;
    public static final EntryTag ADVANCED;
    public static final EntryTag OPERATOR;
    public static final EntryTag NON_PERSISTENT;
    private static int STAMP;
    private final int id;
    private final @Nullable String comment;
    private final int order;
    private final Icon icon;
    private final @Nullable Supplier<List<Component>> tooltip;
    private final Consumer<Integer> clickAction;

    public static @NotNull EntryTag coloredTag(ChatFormatting color) {
        String name = ConfigTextUtil.toTitleCase(String.valueOf(color.getColor()));
        return (EntryTag)TAGS.computeIfAbsent(color, (c) -> {
            return of(500 + color.getColor(), name + " tag", Entries.TAG.withTint(color), () -> {
                return ConfigTextUtil.splitTtc("nekoui.config.tag.tag", new Object[]{Component.m_237113_(name).m_130940_(color)});
            }, (Consumer)null);
        });
    }

    public static @NotNull EntryTag coloredBookmark(ChatFormatting color) {
        String name = ConfigTextUtil.toTitleCase(color.m_126666_());
        return (EntryTag)BOOKMARKS.computeIfAbsent(color, (c) -> {
            return of(600 + color.m_126656_(), name + " bookmark", Entries.BOOKMARK.withTint(color), () -> {
                return ConfigTextUtil.splitTtc("nekoui.config.tag.bookmark", new Object[]{Component.m_237113_(name).m_130940_(color)});
            }, (Consumer)null);
        });
    }

    public static @NotNull EntryTag coloredWrench(ChatFormatting color) {
        return (EntryTag)WRENCHES.computeIfAbsent(color, (c) -> {
            return translated(100 + color.m_126656_(), "Advanced!", Entries.WRENCH.withTint(color), "simpleconfig.config.tag.advanced", (Consumer)null);
        });
    }

    public static @NotNull EntryTag copyTag(int order, String text, String tooltipTranslationKey) {
        return copyTag(order, text, () -> {
            return ConfigTextUtil.splitTtc(tooltipTranslationKey, new Object[0]);
        });
    }

    public static @NotNull EntryTag copyTag(int order, String text, Supplier<List<Component>> tooltip) {
        return of(order, (String)null, Entries.COPY, tooltip, (b) -> {
            Minecraft.m_91087_().f_91068_.m_90911_(text);
        });
    }

    public static @NotNull EntryTag translated(@Nullable String comment, Icon icon, String tooltipTranslationKey, @Nullable Consumer<Integer> clickAction) {
        return translated(0, comment, icon, tooltipTranslationKey, clickAction);
    }

    public static @NotNull EntryTag translated(int order, @Nullable String comment, Icon icon, String tooltipTranslationKey, @Nullable Consumer<Integer> clickAction) {
        return of(order, comment, icon, () -> {
            return ConfigTextUtil.splitTtc(tooltipTranslationKey, new Object[0]);
        }, clickAction);
    }

    public static @NotNull EntryTag of(@Nullable String comment, Icon icon, @Nullable Supplier<List<Component>> tooltip, @Nullable Consumer<Integer> clickAction) {
        return of(0, comment, icon, tooltip, clickAction);
    }

    public static @NotNull EntryTag of(int order, @Nullable String comment, Icon icon, @Nullable Supplier<List<Component>> tooltip, @Nullable Consumer<Integer> clickAction) {
        return new EntryTag(order, comment, icon, tooltip, clickAction);
    }

    public EntryTag(int order, @Nullable String comment, Icon icon, @Nullable Supplier<List<Component>> tooltip, @Nullable Consumer<Integer> clickAction) {
        this.id = STAMP++;
        this.order = order;
        this.comment = comment;
        this.icon = icon;
        this.tooltip = tooltip;
        this.clickAction = clickAction;
    }

    public void onClick(int button) {
        if (this.clickAction != null) {
            this.clickAction.accept(button);
        }

    }

    public Icon getIcon() {
        return this.icon;
    }

    public List<Component> getTooltip() {
        return this.tooltip != null ? (List)this.tooltip.get() : Collections.emptyList();
    }

    public @Nullable String getComment() {
        return this.comment;
    }

    public int getOrder() {
        return this.order;
    }

    public int getId() {
        return this.id;
    }

    public int compareTo(@NotNull EntryTag o) {
        return (new CompareToBuilder()).append(this.order, o.order).append(this.id, o.id).build();
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        } else if (o != null && this.getClass() == o.getClass()) {
            EntryTag entryFlag = (EntryTag)o;
            return this.order == entryFlag.order && Objects.equals(this.icon, entryFlag.icon) && Objects.equals(this.comment, entryFlag.comment) && Objects.equals(this.tooltip, entryFlag.tooltip);
        } else {
            return false;
        }
    }

    public int hashCode() {
        return Objects.hash(new Object[]{this.order, this.icon, this.comment, this.tooltip});
    }

    static {
        REQUIRES_RESTART = translated(200, "Requires Restart!", Entries.REQUIRES_RESTART, "simpleconfig.config.tag.requires_restart", (Consumer)null);
        EXPERIMENTAL = translated(300, "EXPERIMENTAL!", Entries.EXPERIMENTAL, "simpleconfig.config.tag.experimental", (Consumer)null);
        ADVANCED = coloredWrench(ChatFormatting.GOLD);
        OPERATOR = translated(99, "Operator", Entries.WRENCH.withTint(ChatFormatting.BLUE), "simpleconfig.config.tag.operator", (Consumer)null);
        NON_PERSISTENT = translated(400, (String)null, Entries.NOT_PERSISTENT, "simpleconfig.config.tag.not_persistent", (Consumer)null);
    }
}
