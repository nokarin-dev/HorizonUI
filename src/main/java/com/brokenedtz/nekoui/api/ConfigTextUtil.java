package com.brokenedtz.nekoui.api;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class ConfigTextUtil {
    protected static final Pattern NEW_LINE = Pattern.compile("\\R");
    protected static final Pattern FS_PATTERN = Pattern.compile("%(?:(?<index>\\d+)\\$)?(?<flags>[-#+ 0,(<]*)?(?<width>\\d+)?(?<precision>\\.\\d+)?(?<t>[tT])?(?<conversion>[a-zA-Z%])");
    protected static final Pattern FORMATTING_CODE_PATTERN = Pattern.compile("§[\\da-fklmnor]");
    protected static final Pattern FS_INDEX_PATTERN = Pattern.compile("(?<pre>(?<!%)(?:%%)*+%)(?:(?<d>\\d+)\\$)?(?<flags>[-#+ 0,(<]*)(?<pos>[a-zA-Z])");

    public ConfigTextUtil() {
    }

    public static @NotNull String stripFormattingCodes(@NotNull String text) {
        return FORMATTING_CODE_PATTERN.matcher(text).replaceAll("");
    }

    public static @NotNull String toTitleCase(@NotNull String s) {
        String var10000 = s.substring(0, 1).toUpperCase();
        return var10000 + s.substring(1);
    }

    public static @NotNull List<Component> paragraph(@NotNull String key, Object... lines) {
        List<Component> result = new ArrayList();
        List<Object> args = new ArrayList();
        Object[] var4 = lines;
        int var5 = lines.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            Object line = var4[var6];
            if (line instanceof String) {
                result.addAll(splitTtc(key, args.toArray()));
                key = (String)line;
                args.clear();
            } else {
                args.add(line);
            }
        }

        result.addAll(splitTtc(key, args.toArray()));
        return result;
    }

    @OnlyIn(Dist.CLIENT)
    public static @NotNull MutableComponent subText(@NotNull Component component, int start) {
        int length = component.getString().length();
        if (start >= 0 && start <= length) {
            SubTextVisitor visitor = new SubTextVisitor(start, Integer.MAX_VALUE);
            component.m_7451_(visitor, Style.f_131099_);
            return visitor.getResult();
        } else {
            throw new StringIndexOutOfBoundsException(start);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static @NotNull MutableComponent subText(@NotNull Component component, int start, int end) {
        int length = component.getString().length();
        if (start >= 0 && start <= length) {
            if (end >= 0 && end <= length) {
                SubTextVisitor visitor = new SubTextVisitor(start, end);
                component.m_7451_(visitor, Style.f_131099_);
                return visitor.getResult();
            } else {
                throw new StringIndexOutOfBoundsException(end);
            }
        } else {
            throw new StringIndexOutOfBoundsException(start);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static @NotNull MutableComponent applyStyle(@NotNull Component component, ChatFormatting style, int start, int end) {
        return applyStyle(component, Style.f_131099_.m_131157_(style), start, end);
    }

    @OnlyIn(Dist.CLIENT)
    public static @NotNull MutableComponent applyStyle(@NotNull Component component, Style style, int start, int end) {
        int length = component.getString().length();
        checkBounds(start, length);
        checkBounds(end, length);
        if (start == end) {
            return component.m_6881_();
        } else {
            ApplyStyleVisitor visitor = new ApplyStyleVisitor(style, start, end);
            component.m_7451_(visitor, Style.f_131099_);
            return visitor.getResult();
        }
    }

    private static void checkBounds(int index, int length) {
        if (index < 0 || index > length) {
            throw new StringIndexOutOfBoundsException(index);
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Internal
    public static @NotNull List<Component> splitTtc(@NotNull String key, Object... args) {
        List<Component> ls = optSplitTtc(key, args);
        if (ls.isEmpty()) {
            ls.add(Component.m_237113_(key));
        }

        return ls;
    }

    @OnlyIn(Dist.CLIENT)
    @Internal
    public static @NotNull List<Component> optSplitTtc(@NotNull String key, Object... args) {
        if (!I18n.m_118936_(key)) {
            return Lists.newArrayList();
        } else {
            String f = addExplicitFormatIndexes(Language.m_128107_().m_6834_(key));
            String[] lines = NEW_LINE.split(f);
            List<Component> components = new ArrayList();
            String[] var5 = lines;
            int var6 = lines.length;

            for(int var7 = 0; var7 < var6; ++var7) {
                String line = var5[var7];
                Matcher m = FS_PATTERN.matcher(line);
                MutableComponent built = Component.m_237113_("");
                int cursor = 0;

                while(m.find()) {
                    if ("%".equals(m.group("conversion"))) {
                        built.m_130946_("%");
                    } else {
                        int s = m.start();
                        if (s > cursor) {
                            built.m_130946_(line.substring(cursor, s));
                        }

                        int i = Integer.parseInt(m.group("index")) - 1;
                        if (i < args.length) {
                            if (args[i] instanceof Component) {
                                built.m_7220_((Component)args[i]);
                            } else {
                                built.m_130946_(String.format(m.group(), args));
                            }
                        }

                        cursor = m.end();
                    }
                }

                if (line.length() > cursor) {
                    built.m_130946_(line.substring(cursor));
                }

                components.add(built);
            }

            return components;
        }
    }

    protected static String addExplicitFormatIndexes(String fmt) {
        Matcher m = FS_INDEX_PATTERN.matcher(fmt);
        StringBuilder sb = new StringBuilder();
        int last_gen = -1;

        String rep;
        for(int last = -1; m.find(); m.appendReplacement(sb, "${pre}" + rep + "${pos}")) {
            String g = m.group("d");
            String f = m.group("flags");
            rep = g + f;
            if (f.contains("<")) {
                if (last >= 0) {
                    rep = last + 1 + "\\$" + f.replace("<", "");
                }
            } else if (g != null && !g.isEmpty()) {
                last = Integer.parseInt(g) - 1;
                rep = rep + "\\$";
            } else {
                ++last_gen;
                last = last_gen;
                rep = last_gen + 1 + "\\$" + f;
            }
        }

        m.appendTail(sb);
        return sb.toString();
    }

    @Internal
    public static Component asComponent(FormattedCharSequence sequence) {
        return (new FormattedCharSequenceConverter(sequence)).convert();
    }

    @OnlyIn(Dist.CLIENT)
    private static class SubTextVisitor implements FormattedText.StyledContentConsumer<Boolean> {
        private final int start;
        private final int end;
        private MutableComponent result = null;
        private int length = 0;

        private SubTextVisitor(int start, int end) {
            this.start = start;
            this.end = end;
        }

        private void appendFragment(String fragment, Style style) {
            if (this.result == null) {
                this.result = Component.m_237113_(fragment).m_130948_(style);
            } else {
                this.result.m_7220_(Component.m_237113_(fragment).m_130948_(style));
            }

        }

        public @NotNull Optional<Boolean> m_7164_(@NotNull Style style, @NotNull String contents) {
            int l = contents.length();
            if (this.length + l > this.end) {
                this.appendFragment(contents.substring(Math.max(0, this.start - this.length), this.end - this.length), style);
                return Optional.of(true);
            } else {
                if (this.length + l >= this.start) {
                    this.appendFragment(contents.substring(Math.max(0, this.start - this.length)), style);
                }

                this.length += l;
                return Optional.empty();
            }
        }

        public MutableComponent getResult() {
            return this.result != null ? this.result : Component.m_237119_();
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static final class ApplyStyleVisitor implements FormattedText.StyledContentConsumer<Boolean> {
        private final Style style;
        private final int start;
        private final int end;
        private MutableComponent result = null;
        private int length = 0;

        private ApplyStyleVisitor(Style style, int start, int end) {
            this.style = style;
            this.start = start;
            this.end = end;
        }

        public @NotNull Optional<Boolean> m_7164_(@NotNull Style style, @NotNull String text) {
            int l = text.length();
            if (l + this.length > this.start && this.length < this.end) {
                int relStart = Math.max(0, this.start - this.length);
                int relEnd = Math.min(l, this.end - this.length);
                if (relStart > 0) {
                    this.appendFragment(text.substring(0, relStart), style);
                }

                if (relEnd > relStart) {
                    this.appendFragment(text.substring(relStart, relEnd), this.style.m_131146_(style));
                }

                if (relEnd < l) {
                    this.appendFragment(text.substring(relEnd), style);
                }
            } else {
                this.appendFragment(text, style);
            }

            this.length += l;
            return Optional.empty();
        }

        public MutableComponent getResult() {
            return this.result != null ? this.result : Component.m_237119_();
        }

        private void appendFragment(String fragment, Style style) {
            if (this.result == null) {
                this.result = Component.m_237113_(fragment).m_6270_(style);
            } else {
                this.result.m_7220_(Component.m_237113_(fragment).m_6270_(style));
            }

        }
    }

    private static class FormattedCharSequenceConverter {
        private Style style;
        private MutableComponent component;
        private StringBuilder builder;
        private final FormattedCharSequence sequence;

        public FormattedCharSequenceConverter(FormattedCharSequence sequence) {
            this.style = Style.f_131099_;
            this.component = null;
            this.builder = new StringBuilder();
            this.sequence = sequence;
        }

        public MutableComponent convert() {
            this.sequence.m_13731_(this::append);
            if (this.builder.length() > 0) {
                this.flush();
            }

            return this.component != null ? this.component : Component.m_237119_();
        }

        private boolean append(int width, Style style, int ch) {
            if (this.style != style) {
                if (this.builder.length() > 0) {
                    this.flush();
                    this.builder = new StringBuilder();
                }

                this.style = style;
            }

            this.builder.appendCodePoint(ch);
            return true;
        }

        private void flush() {
            if (this.component == null) {
                this.component = Component.m_237113_(this.builder.toString()).m_6270_(this.style);
            } else {
                this.component.m_7220_(Component.m_237113_(this.builder.toString()).m_6270_(this.style));
            }

        }
    }
}
