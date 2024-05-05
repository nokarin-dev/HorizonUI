package com.brokenedtz.nekoui.forge.config;

import arc.util.Nullable;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.function.Consumer;

public abstract class ConfigItem<T> {
    protected final String name;
    protected final String details;
    protected final T defaultValue;

    @Nullable
    protected final Consumer<ConfigItem<T>> onChange;
    protected T value;

    public ConfigItem(String name, T defaultValue, String details) {
        this(name, defaultValue, details, null);
    }

    public ConfigItem(String name, T defaultValue, String details, @Nullable Consumer<ConfigItem<T>> onChange) {
        this.name = name;
        this.details = details;
        this.onChange = onChange;
        this.defaultValue = defaultValue;
    }

    public abstract void fromJson(JsonElement element);

    public abstract void toJson(JsonObject object);

    public String getName() {
        return name;
    }

    public String getDetails() {
        return details;
    }

    public T getValue() {
        return value;
    }

    public T getDefaultValue() {
        return defaultValue;
    }

    public void setValue(T value) {
        this.value = value;
        if (this.onChange != null) {
            this.onChange.accept(this);
        }
    }

    @Override
    public String toString() {
        return name + ":" + value;
    }

    public abstract <T1> boolean isValidType(Class<T1> clazz);

    public String getCommandValue() {
        return this.value.toString();
    }

    public boolean atDefaultValue() {
        return this.value.equals(this.defaultValue);
    }

    public String getCommandDefaultValue() {
        return this.defaultValue.toString();
    }
}
