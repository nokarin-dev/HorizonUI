package com.brokenedtz.nekoui.api;

import com.brokenedtz.nekoui.api.ui.ConfigScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ConfigEntryHolder {
    @NotNull NekoConfig getRoot();

    default @NotNull ConfigEntryHolder getParent() {
        throw new NekoConfig.NoSuchConfigGroupError("");
    }

    @OnlyIn(Dist.CLIENT)
    @Nullable ConfigScreen getGUI();

    default boolean hasGUI() {
        if (FMLEnvironment.dist == Dist.DEDICATED_SERVER) {
            return false;
        } else {
            return this.getGUI() != null;
        }
    }

    @NotNull ConfigEntryHolder getChild(String var1);

    <T> T get(String var1);

    <V> void setForGUI(String var1, V var2);

    void setForGUI(String var1, Number var2);

    boolean hasGUI(String var1);

    <G> G getGUI(String var1);

    <V> V getFromGUI(String var1);

    <V> void set(String var1, V var2);

    default ConfigEntryHolder markDirty() {
        this.markDirty(true);
        return this;
    }

    void markDirty(boolean var1);

    boolean isDirty();

    default boolean getBoolean(String path) {
        try {
            return (Boolean)this.get(path);
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default char getChar(String path) {
        try {
            return (Character)this.get(path);
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default byte getByte(String path) {
        try {
            return ((Number)this.get(path)).byteValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default short getShort(String path) {
        try {
            return ((Number)this.get(path)).shortValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default int getInt(String path) {
        try {
            return ((Number)this.get(path)).intValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default long getLong(String path) {
        try {
            return ((Number)this.get(path)).longValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default float getFloat(String path) {
        try {
            return ((Number)this.get(path)).floatValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default double getDouble(String path) {
        try {
            return ((Number)this.get(path)).doubleValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    <T> T getBaked(String var1);

    default boolean getBakedBoolean(String path) {
        try {
            return (Boolean)this.getBaked(path);
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default char getBakedChar(String path) {
        try {
            return (Character)this.getBaked(path);
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default byte getBakedByte(String path) {
        try {
            return ((Number)this.getBaked(path)).byteValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default short getBakedShort(String path) {
        try {
            return ((Number)this.getBaked(path)).shortValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default int getBakedInt(String path) {
        try {
            return ((Number)this.getBaked(path)).intValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default long getBakedLong(String path) {
        try {
            return ((Number)this.getBaked(path)).longValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default float getBakedFloat(String path) {
        try {
            return ((Number)this.getBaked(path)).floatValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default double getBakedDouble(String path) {
        try {
            return ((Number)this.getBaked(path)).doubleValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    <V> void setBaked(String var1, V var2);

    default boolean getGUIBoolean(String path) {
        try {
            return (Boolean)this.getGUI(path);
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default char getGUIChar(String path) {
        try {
            return (Character)this.getGUI(path);
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default byte getGUIByte(String path) {
        try {
            return ((Number)this.getGUI(path)).byteValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default short getGUIShort(String path) {
        try {
            return ((Number)this.getGUI(path)).shortValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default int getGUIInt(String path) {
        try {
            return ((Number)this.getGUI(path)).intValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default long getGUILong(String path) {
        try {
            return ((Number)this.getGUI(path)).longValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default float getGUIFloat(String path) {
        try {
            return ((Number)this.getGUI(path)).floatValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default double getGUIDouble(String path) {
        try {
            return ((Number)this.getGUI(path)).doubleValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default boolean getBooleanFromGUI(String path) {
        try {
            return (Boolean)this.getFromGUI(path);
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default byte getByteFromGUI(String path) {
        try {
            return ((Number)this.getFromGUI(path)).byteValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default short getShortFromGUI(String path) {
        try {
            return ((Number)this.getFromGUI(path)).shortValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default int getIntFromGUI(String path) {
        try {
            return ((Number)this.getFromGUI(path)).intValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default long getLongFromGUI(String path) {
        try {
            return ((Number)this.getFromGUI(path)).longValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default float getFloatFromGUI(String path) {
        try {
            return ((Number)this.getFromGUI(path)).floatValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default double getDoubleFromGUI(String path) {
        try {
            return ((Number)this.getFromGUI(path)).doubleValue();
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    default char getCharFromGUI(String path) {
        try {
            return (Character)this.getFromGUI(path);
        } catch (ClassCastException var3) {
            ClassCastException e = var3;
            throw new NekoConfig.InvalidConfigValueTypeException(path, e);
        }
    }

    <G> void setGUI(String var1, G var2);

    void reset();

    void reset(String var1);

    @OnlyIn(Dist.CLIENT)
    boolean resetInGUI(String var1);

    @OnlyIn(Dist.CLIENT)
    boolean restoreInGUI(String var1);
}
