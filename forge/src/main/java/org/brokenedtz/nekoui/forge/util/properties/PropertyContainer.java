package org.brokenedtz.nekoui.forge.util.properties;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class PropertyContainer {
    @NotNull
    private String type;
    @NotNull
    private final Map<String, String> entries = new LinkedHashMap<>();

    public PropertyContainer(@NotNull String type) {
        this.type = Objects.requireNonNull(type);
    }

    public void putProperty(@NotNull String name, @Nullable String value) {
        if (value == null) {
            this.removeProperty(name);
            return;
        }
        this.entries.put(Objects.requireNonNull(name), value);
    }

    public void removeProperty(@NotNull String name) {
        this.entries.remove(Objects.requireNonNull(name));
    }

    @Override
    public String toString() {
        return "PropertyContainer{" +
                "type='" + type + '\'' +
                ", entries=" + entries +
                '}';
    }
}
