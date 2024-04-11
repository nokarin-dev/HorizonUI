package com.brokenedtz.nekoui.api;

import com.brokenedtz.nekoui.NekoUI;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import net.minecraft.Util;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.config.ModConfig;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface NekoConfig extends ConfigEntryHolder {
    @Internal
    String MOD_ID = NekoUI.MOD_ID;

    static boolean registerConfig(Type type, @NotNull Class<?> configClass) {
        return registerConfig((String)null, type, configClass);
    }

    static boolean registerConfig(@Nullable String modId, Type type, @NotNull Class<?> configClass) {
        if (!ConfigProxy.isRuntimePresent()) {
            Logger var10000 = LogManager.getLogger();
            String var10001 = ConfigProxy.getModNameOrId(modId);
            var10000.warn("Config file for mod " + var10001 + "(" + modId + ") cannot be created because the Simple Config mod is not present.\n  Install NekoUI to modify the configuration of this mod:\n    https://www.curseforge.com/minecraft/mc-mods/nekoui");
            return false;
        } else {
            ConfigBuilderFactoryProxy.config(modId, type, configClass).buildAndRegister();
            return true;
        }
    }

    boolean isWrapper();

    Optional<Path> getFilePath();

    default Optional<Path> getFilePath(String category) {
        return this.getFilePath();
    }

    @Internal
    String getFileName();

    @NotNull ConfigCategory getCategory(String var1);

    @NotNull ConfigGroup getGroup(String var1);

    boolean canEdit();

    Type getType();

    String getModId();

    String getModName();

    @OnlyIn(Dist.CLIENT)
    static boolean hasConfigGUI(String modId) {
        return ConfigGUIManagerProxy.getSimpleConfigGUIManager().hasConfigGUI(modId);
    }

    @OnlyIn(Dist.CLIENT)
    static @Nullable Screen getConfigGUI(String modId, Screen parent) {
        return ConfigGUIManagerProxy.getSimpleConfigGUIManager().getConfigGUI(modId, parent);
    }

    @OnlyIn(Dist.CLIENT)
    static @Nullable Screen getConfigGUI(String modId) {
        return ConfigGUIManagerProxy.getSimpleConfigGUIManager().getConfigGUI(modId);
    }

    @OnlyIn(Dist.CLIENT)
    static void showConfigGUI(String modId) {
        ConfigGUIManagerProxy.getSimpleConfigGUIManager().showConfigGUI(modId);
    }

    @OnlyIn(Dist.CLIENT)
    static void showModListGUI() {
        ConfigGUIManagerProxy.getSimpleConfigGUIManager().showModListGUI();
    }

    @OnlyIn(Dist.CLIENT)
    static void showConfigHotkeysGUI() {
        ConfigGUIManagerProxy.getSimpleConfigGUIManager().showConfigHotkeysGUI();
    }

    public static enum Type {
        CLIENT(net.minecraftforge.fml.config.ModConfig.Type.CLIENT, true, false),
        COMMON(net.minecraftforge.fml.config.ModConfig.Type.COMMON, true, true),
        SERVER(net.minecraftforge.fml.config.ModConfig.Type.SERVER, false, true);

        private static final Map<String, Type> BY_ALIAS = (Map)Util.backgroundExecutor(new HashMap(values().length), (m) -> {
            Type[] var1 = values();
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                Type v = var1[var3];
                m.put(v.getAlias(), v);
            }

        });
        private static final Map<ModConfig.Type, Type> BY_CONFIG_TYPE = (Map)Util.backgroundExecutor(new HashMap(values().length), (m) -> {
            Type[] var1 = values();
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                Type v = var1[var3];
                m.put(v.asConfigType(), v);
            }

        });
        private static final Set<Type> LOCAL_TYPES = (Set)Util.backgroundExecutor(Collections.newSetFromMap(new EnumMap(Type.class)), (s) -> {
            Stream var10000 = Arrays.stream(values()).filter(Type::isLocal);
            Objects.requireNonNull(s);
            var10000.forEach(s::add);
        });
        private static final Set<Type> REMOTE_TYPES = (Set)Util.backgroundExecutor(Collections.newSetFromMap(new EnumMap(Type.class)), (s) -> {
            Stream var10000 = Arrays.stream(values()).filter(Type::isRemote);
            Objects.requireNonNull(s);
            var10000.forEach(s::add);
        });
        @NotNull
        private final ModConfig.@NotNull Type type;
        private final boolean isLocal;
        private final boolean isRemote;
        private final @NotNull String alias;

        public static Set<Type> localTypes() {
            return LOCAL_TYPES;
        }

        public static Set<Type> remoteTypes() {
            return REMOTE_TYPES;
        }

        public static Type fromAlias(String alias) {
            return (Type)BY_ALIAS.get(alias);
        }

        public static Type fromConfigType(ModConfig.Type type) {
            return (Type)BY_CONFIG_TYPE.get(type);
        }

        private Type(@NotNull ModConfig.Type type, boolean isLocal, boolean isRemote) {
            this.type = type;
            this.isLocal = isLocal;
            this.isRemote = isRemote;
            this.alias = type.extension();
        }

        public boolean isLocal() {
            return this.isLocal;
        }

        public boolean isRemote() {
            return this.isRemote;
        }

        @NotNull
        public ModConfig.@NotNull Type asConfigType() {
            return this.type;
        }

        public EditType asEditType(boolean remote) {
            return (EditType)Arrays.stream(NekoConfig.EditType.values()).filter((t) -> {
                return t.getType() == this && t.isOnlyRemote() == remote;
            }).findFirst().orElseGet(() -> {
                return (EditType)Arrays.stream(NekoConfig.EditType.values()).filter((t) -> {
                    return t.getType() == this;
                }).findFirst().orElse((EditType) null);
            });
        }

        public @NotNull String getAlias() {
            return this.alias;
        }
    }

    public static class ConfigReflectiveOperationException extends RuntimeException {
        public ConfigReflectiveOperationException(String message, Exception cause) {
            super(message, cause);
        }
    }

    public static class InvalidConfigValueTypeException extends RuntimeException {
        public InvalidConfigValueTypeException(String path) {
            super("Invalid type requested for config value \"" + path + "\"");
        }

        public InvalidConfigValueTypeException(String path, Throwable cause) {
            super("Invalid type requested for config value \"" + path + "\"", cause);
        }

        public InvalidConfigValueTypeException(String path, Throwable cause, String extra) {
            super("Invalid type requested for config value \"" + path + "\"\n  " + extra, cause);
        }
    }

    public static class UnInvertibleBakingTransformationException extends RuntimeException {
        public UnInvertibleBakingTransformationException(String path) {
            super("Baking transformation of config entry \"" + path + "\" does not support write access");
        }
    }

    public static class InvalidDefaultConfigValueException extends RuntimeException {
        public InvalidDefaultConfigValueException(String path, Object value) {
            super("Invalid default config value set for config entry \"" + path + "\": " + value);
        }
    }

    public static class InvalidConfigValueException extends RuntimeException {
        public InvalidConfigValueException(String path, Object value) {
            super("Invalid config value set for config entry \"" + path + "\": " + value);
        }
    }

    public static class NoSuchConfigGroupError extends RuntimeException {
        public NoSuchConfigGroupError(String path) {
            super("Cannot find config group \"" + path + "\"");
        }
    }

    public static class NoSuchConfigCategoryError extends RuntimeException {
        public NoSuchConfigCategoryError(String path) {
            super("Cannot find config category \"" + path + "\"");
        }
    }

    public static class NoSuchConfigEntryError extends RuntimeException {
        public NoSuchConfigEntryError(String path) {
            super("Cannot find config entry \"" + path + "\"");
        }
    }

    public static enum EditType {
        CLIENT(NekoConfig.Type.CLIENT, false, false),
        COMMON(NekoConfig.Type.COMMON, false, false),
        SERVER_COMMON(NekoConfig.Type.COMMON, true, true),
        SERVER(NekoConfig.Type.SERVER, true, false);

        private static final Map<String, EditType> BY_ALIAS = (Map)Util.backgroundExecutor(new HashMap(values().length), (m) -> {
            EditType[] var1 = values();
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                EditType v = var1[var3];
                m.put(v.getAlias(), v);
            }

        });
        private static final EditType[] LOCAL_TYPES = (EditType[])Arrays.stream(values()).filter((editType) -> {
            return !editType.isRemote();
        }).toArray((x$0) -> {
            return new EditType[x$0];
        });
        private static final EditType[] REMOTE_TYPES = (EditType[])Arrays.stream(values()).filter(EditType::isRemote).toArray((x$0) -> {
            return new EditType[x$0];
        });
        @NotNull
        private final Type type;
        private final boolean isRemote;
        private final boolean onlyRemote;
        private final @NotNull String alias;

        public static EditType[] localTypes() {
            return LOCAL_TYPES;
        }

        public static EditType[] remoteTypes() {
            return REMOTE_TYPES;
        }

        public static EditType fromAlias(String extension) {
            return (EditType)BY_ALIAS.get(extension);
        }

        private EditType(@NotNull Type type, boolean isRemote, boolean onlyRemote) {
            this.type = type;
            this.isRemote = isRemote;
            this.onlyRemote = onlyRemote;
            this.alias = this.name().toLowerCase().replace('_', '-');
        }

        @NotNull
        public Type getType() {
            return this.type;
        }

        public boolean isRemote() {
            return this.isRemote;
        }

        public boolean isOnlyRemote() {
            return this.onlyRemote;
        }

        public @NotNull String getAlias() {
            return this.alias;
        }
    }
}
