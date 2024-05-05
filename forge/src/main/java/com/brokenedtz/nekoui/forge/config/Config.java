package com.brokenedtz.nekoui.forge.config;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.List;

public class Config {
    private final String id;
    private final List<ConfigItemGroup> configs;
    private final File configFile;
    private static final Logger logger = LoggerFactory.getLogger(Config.class);

    public Config(List<ConfigItemGroup> configs, File configFile, String id) {
        this.configs = configs;
        this.configFile = configFile;
        this.id = id;
    }

    public List<ConfigItemGroup> getConfigs() {
        return configs;
    }

    public void readConfigFromFile() {
        try (FileInputStream stream = new FileInputStream(configFile)) {
            byte[] bytes = new byte[stream.available()];
            stream.read(bytes);
            String file = new String(bytes);
            JsonObject parsed = new JsonParser().parse(file).getAsJsonObject();
            for (ConfigItemGroup cig : configs) {
                cig.fromJson(parsed.get(cig.getName()));
            }
        } catch (FileNotFoundException e) {
            saveConfig();
        } catch (Exception e) {
            logger.error("Error reading config file", e);
        }
    }

    public void saveConfig() {
        JsonObject object = new JsonObject();
        for (ConfigItemGroup c : configs) {
            c.toJson(object);
        }

        try (FileOutputStream stream = new FileOutputStream(configFile)) {
            Gson GSON = new Gson();
            stream.write(GSON.toJson(object).getBytes());
        } catch (Exception e) {
            logger.error("Error while saving config", e);
        }
    }

    public String getID() {
        return id;
    }
}
