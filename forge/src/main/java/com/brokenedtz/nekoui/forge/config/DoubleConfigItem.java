package com.brokenedtz.nekoui.forge.config;

import java.util.function.Consumer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.Nullable;

public class DoubleConfigItem extends ConfigItem<Double> {
    protected double min = Double.MIN_VALUE;
    protected double max = Double.MAX_VALUE;

    public DoubleConfigItem(String name, Double defaultValue, String details) {
        super(name, defaultValue, details);
    }

    public DoubleConfigItem(String name, Double defaultValue, String details, @Nullable Consumer<ConfigItem<Double>> onChange) {
        super(name, defaultValue, details, onChange);
    }

    public DoubleConfigItem(String name, Double defaultValue, String details, @Nullable Consumer<ConfigItem<Double>> onChange, double max) {
        super(name, defaultValue, details, onChange);
        this.max = max;
    }

    public DoubleConfigItem(String name, Double defaultValue, String details, @Nullable Consumer<ConfigItem<Double>> onChange, double min, double max) {
        super(name, defaultValue, details, onChange);
        this.min = min;
        this.max = max;
    }

    @Override
    public void fromJson(JsonElement element) {
        this.value = element.getAsDouble();
    }

    @Override
    public void toJson(JsonObject object) {
        object.addProperty(this.name, this.value);
    }

    @Override
    public <T> boolean isValidType(Class<T> clazz) {
        return clazz == Double.class;
    }

    @Override
    public void setValue(Double value) {
        super.setValue(Double.max(Double.min(value, max), min));
    }

    @Override
    public String getCommandValue() {
        return this.value.toString();
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }
}