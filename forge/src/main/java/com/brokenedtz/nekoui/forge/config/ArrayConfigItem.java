package com.brokenedtz.nekoui.forge.config;

import java.util.Arrays;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.jetbrains.annotations.Nullable;

public class ArrayConfigItem<T> extends ConfigItem<T[]> {
    public ArrayConfigItem(String name, T[] defaultValue, String details) {
        this(name, defaultValue, details, null);
    }

    public ArrayConfigItem(String name, T[] defaultValue, String details, @Nullable Consumer<ConfigItem<T[]>> onChange) {
        super(name, defaultValue, details, onChange);
        if (defaultValue[0] instanceof ArrayConfigItem) {
            throw new UnsupportedOperationException("ArrayConfigItems cannot be nested");
        }
        this.value = Arrays.copyOf(defaultValue, defaultValue.length);
    }

    @SuppressWarnings("unchecked")
    public void fromJson(JsonElement element) {
        for (int i = 0; i < element.getAsJsonArray().size(); i++) {
            T newValue;
            JsonElement arrayElement = element.getAsJsonArray().get(i);
            switch (defaultValue[0].getClass().isEnum() ? "ENUM" : defaultValue[0].getClass().getSimpleName().toUpperCase()) {
                case "BOOLEAN":
                    newValue = (T) (Object) arrayElement.getAsBoolean();
                    break;

                case "INTEGER":
                    newValue = (T) (Object) arrayElement.getAsInt();
                    break;

                case "DOUBLE":
                    newValue = (T) (Object) arrayElement.getAsDouble();
                    break;

                case "STRING":
                    newValue = (T) arrayElement.getAsString();
                    break;

                case "ENUM":
                    newValue = (T) Arrays.stream(defaultValue[i].getClass().getEnumConstants()).filter(val -> val.toString().equals(arrayElement.getAsString())).findFirst().get();
                    break;

                default:
                    return;
            }
            value[i] = newValue;
        }
        if (value != null) {
            setValue(value);
        }
    }

    @Override
    public void toJson(JsonObject object) {
        JsonArray array = new JsonArray();
        for (T t : value) {
            JsonElement element;
            switch (defaultValue[0].getClass().isEnum() ? "ENUM" : defaultValue[0].getClass().getSimpleName().toUpperCase()) {
                case "BOOLEAN":
                    element = new JsonPrimitive((Boolean) t);
                    break;

                case "INTEGER":
                case "DOUBLE":
                    element = new JsonPrimitive((Number) t);
                    break;

                case "STRING":
                    element = new JsonPrimitive((String) t);
                    break;

                case "ENUM":
                    element = new JsonPrimitive(t.toString());
                    break;

                default:
                    return;
            }

            array.add(element);
        }

        object.add(this.name, array);
    }

    @Override
    public boolean atDefaultValue() {
        return Arrays.equals(defaultValue, value);
    }

    @Override
    public <S> boolean isValidType(Class<S> clazz) {
        return clazz == defaultValue[0].getClass();
    }

    @Override
    public String getCommandValue() {
        return Arrays.stream(this.value).map(Object::toString).collect(Collectors.joining(","));
    }

    @Override
    public String getCommandDefaultValue() {
        return Arrays.stream(this.defaultValue).map(Object::toString).collect(Collectors.joining(","));
    }

    public T getDefaultValue(int position) {
        return this.defaultValue[position];
    }

    public T getValue(int position) {
        return this.value[position];
    }

    public void setValue(T value, int position) {
        this.value[position] = value;
    }
}