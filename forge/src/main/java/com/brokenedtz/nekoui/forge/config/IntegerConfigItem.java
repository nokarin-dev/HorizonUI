package com.brokenedtz.nekoui.forge.config;

import java.util.function.Consumer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.Nullable;

public class IntegerConfigItem extends ConfigItem<Integer> {
    protected int min = Integer.MIN_VALUE;
    protected int max = Integer.MAX_VALUE;

    public IntegerConfigItem(String name, Integer defaultValue, String details) {
        super(name, defaultValue, details);
    }

    public IntegerConfigItem(String name, Integer defaultValue, String details, @Nullable Consumer<ConfigItem<Integer>> onChange) {
        super(name, defaultValue, details, onChange);
    }

    public IntegerConfigItem(String name, Integer defaultValue, String details, @Nullable Consumer<ConfigItem<Integer>> onChange, int max) {
        super(name, defaultValue, details, onChange);
        this.max = max;
    }

    public IntegerConfigItem(String name, Integer defaultValue, String details, @Nullable Consumer<ConfigItem<Integer>> onChange, int min, int max) {
        super(name, defaultValue, details, onChange);
        this.min = min;
        this.max = max;
    }

    @Override
    public void fromJson(JsonElement element) {
        this.value = element.getAsInt();
    }

    @Override
    public void toJson(JsonObject object) {
        object.addProperty(this.name, this.value);
    }

    @Override
    public <T> boolean isValidType(Class<T> clazz) {
        return clazz == Integer.class;
    }

    @Override
    public void setValue(Integer value) {
        super.setValue(Integer.max(Integer.min(value, max), min));
    }

    @Override
    public String getCommandValue() {
        return this.value.toString();
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }
}