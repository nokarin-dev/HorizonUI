package com.brokenedtz.nekoui.forge;

import com.brokenedtz.nekoui.forge.config.*;
import net.minecraftforge.fml.loading.FMLLoader;

import java.io.File;
import java.util.List;

public class LoadConfig extends Config {
    public static final ConfigItemGroup mainGroup = new ConfigGroupLevel1();

    public static final List<ConfigItemGroup> configs = List.of(mainGroup);

    public LoadConfig() {
        super(configs, new File(FMLLoader.getGamePath().resolve("config").toFile(), "oroarmor_config_testmod.json"), "oroarmor_config_testmod");
    }

    public enum EnumTest {
        A, B, C
    }

    public static class ConfigGroupLevel1 extends ConfigItemGroup {
        public static final EnumConfigItem<EnumTest> testEnum = new EnumConfigItem<>("test_enum", EnumTest.A, "test_enum");
        public static final BooleanConfigItem testItem = new BooleanConfigItem("test_boolean", true, "test_boolean");

        public static final ArrayConfigItem<Integer> testArray = new ArrayConfigItem<>("test_array", new Integer[]{1, 2, 3}, "test_array");

        public ConfigGroupLevel1() {
            super(List.of(new NestedGroup(), testItem, testEnum, testArray), "group");
        }

        public static class NestedGroup extends ConfigItemGroup {
            public static final IntegerConfigItem nestedItem = new IntegerConfigItem("test_int", 0, "test_integer");

            public NestedGroup() {
                super(List.of(nestedItem, new TripleNested()), "nested");
            }

            public static class TripleNested extends ConfigItemGroup {
                public static final StringConfigItem testString = new StringConfigItem("test_string", "Default", "test_string");

                public TripleNested() {
                    super(List.of(testString), "triple");
                }
            }
        }
    }
}
