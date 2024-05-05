package com.brokenedtz.nekoui.forge.config;

import java.util.function.Consumer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.Nullable;

public class StringConfigItem extends ConfigItem<String> {
    public StringConfigItem(String name, String defaultValue, String details) {
        super(name, defaultValue, details);
    }

    public StringConfigItem(String name, String defaultValue, String details, @Nullable Consumer<ConfigItem<String>> onChange) {
        super(name, defaultValue, details, onChange);
    }

    @Override
    public void fromJson(JsonElement element) {
        this.value = element.getAsString();
    }

    @Override
    public void toJson(JsonObject object) {
        object.addProperty(this.name, this.value);
    }

    @Override
    public <T> boolean isValidType(Class<T> clazz) {
        return clazz == String.class;
    }

    @Override
    public String getCommandValue() {
        return this.value;
    }
}