package com.brokenedtz.nekoui.forge.config;

import java.util.Arrays;
import java.util.function.Consumer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EnumConfigItem<T extends Enum<T>> extends ConfigItem<T> {
    public EnumConfigItem(String name, T defaultValue, String details) {
        super(name, defaultValue, details);
    }

    public EnumConfigItem(String name, T defaultValue, String details, @Nullable Consumer<ConfigItem<T>> onChange) {
        super(name, defaultValue, details, onChange);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void fromJson(JsonElement element) {
        this.value = (T) Arrays.stream(defaultValue.getClass().getEnumConstants()).filter(val -> val.toString().equals(element.getAsString())).findFirst().get();
    }

    @Override
    public void toJson(@NotNull JsonObject object) {
        object.addProperty(this.name, this.value.toString());
    }

    @Override
    public <T1> boolean isValidType(Class<T1> clazz) {
        return clazz == defaultValue.getClass();
    }

    @Override
    public String getCommandValue() {
        return this.value.toString();
    }
}