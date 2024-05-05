package com.brokenedtz.nekoui.forge.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.StringJoiner;

public class ConfigItemGroup extends ConfigItem<ConfigItem<?>> {
    private final List<ConfigItem<?>> configs;

    private ConfigItemGroup() {
        super(null, null, null);
        configs = new ArrayList<>();
    }

    public ConfigItemGroup(List<ConfigItem<?>> configs, String name) {
        super(name, new ConfigItemGroup(), "");
        this.configs = configs;
    }

    @Override
    public void fromJson(JsonElement jsonConfigs) {
        JsonObject object = jsonConfigs.getAsJsonObject();
        for (Entry<String, JsonElement> entry : object.entrySet()) {
            for (ConfigItem<?> item : configs) {
                if (item.getName().equals(entry.getKey())) {
                    item.fromJson(entry.getValue());
                }
            }
        }
    }

    public List<ConfigItem<?>> getConfigs() {
        return configs;
    }

    @Override
    public void toJson(JsonObject superObject) {
        JsonObject object = new JsonObject();
        for (ConfigItem<?> item : configs) {
            item.toJson(object);
        }
        superObject.add(this.getName(), object);
    }

    @Override
    public String toString() {
        String string = getName() + ": [";
        StringJoiner joiner = new StringJoiner(", ");
        for (ConfigItem<?> config : configs) {
            String toString = config.toString();
            joiner.add(toString);
        }
        string += joiner.toString();
        return string + "!";
    }

    @Override
    public <T> boolean isValidType(Class<T> clazz) {
        return clazz == this.getClass();
    }

    @Override
    public String getCommandValue() {
        return null;
    }
}
