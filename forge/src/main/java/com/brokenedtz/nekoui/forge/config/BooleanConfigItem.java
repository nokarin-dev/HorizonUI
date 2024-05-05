package com.brokenedtz.nekoui.forge.config;

import java.util.function.Consumer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.Nullable;

public class BooleanConfigItem extends ConfigItem<Boolean> {
    public BooleanConfigItem(String name, Boolean defaultValue, String details) {
        super(name, defaultValue, details);
    }

    public BooleanConfigItem(String name, Boolean defaultValue, String details, @Nullable Consumer<ConfigItem<Boolean>> onChange) {
        super(name, defaultValue, details, onChange);
    }

    @Override
    public void fromJson(JsonElement element) {
        this.value = element.getAsBoolean();
    }

    @Override
    public void toJson(JsonObject object) {
        object.addProperty(this.name, this.value);
    }

    @Override
    public <T> boolean isValidType(Class<T> clazz) {
        return clazz == Boolean.class;
    }

    @Override
    public String getCommandValue() {
        return this.value.toString();
    }
}