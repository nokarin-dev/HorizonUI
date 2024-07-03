/**
 * All Rights Reserved
 * <p>
 * Copyright © 2024 by SIT Community. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to brokenedtz.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Publicly displaying, performing, or broadcasting the Project;
 *    c. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project;
 *    d. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    e. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    f. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    g. Re-publishing, uploading, or making the Project available to the public in any form without the express written permission of the Author.
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain.
 * <p>
 * 5. No Affiliation:
 *    The Project is not affiliated, associated, authorized, endorsed by, or in any way officially connected with Nexon, NAT GAMES, Yostar, or any of their subsidiaries or affiliates. The names Nexon, NAT GAMES, Yostar, as well as related names, marks, emblems, and images, are registered trademarks of their respective owners.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This Agreement is effective until terminated. Your rights under this Agreement will terminate automatically without notice from the Author if You fail to comply with any term(s) of this Agreement. Upon termination, You must cease all use of the Project and destroy all copies, full or partial, of the Project.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" and "AS AVAILABLE" without warranty of any kind, either express or implied, including but not limited to the implied warranties of merchantability, fitness for a particular purpose, or non-infringement. The Author does not warrant that the Project will meet Your requirements, operate without interruption, or be free of errors.
 * <p>
 * 9. Limitation of Liability:
 *    In no event shall the Author be liable for any damages whatsoever (including, without limitation, direct, indirect, incidental, consequential, special, or exemplary damages, or damages for loss of profits, revenue, data, or use) arising out of or in connection with the Project or this Agreement, whether in an action of contract, tort (including negligence), strict liability, or otherwise, even if advised of the possibility of such damages.
 * <p>
 * 10. Governing Law:
 *    This Agreement shall be governed by and construed in accordance with the laws of Indonesia, without regard to its conflict of laws principles. Any legal action or proceeding arising under this Agreement will be brought exclusively in the federal or state courts located in Indonesia.
 * <p>
 * 11. Entire Agreement:
 *    This Agreement constitutes the entire agreement between You and the Author regarding the use of the Project and supersedes all prior and contemporaneous written or oral agreements between You and the Author.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right, at its sole discretion, to modify or replace this Agreement at any time. If a revision is material, the Author will provide at least 30 days' notice prior to any new terms taking effect. What constitutes a material change will be determined at the Author’s sole discretion.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.brokenedtz.nekoui.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.Expose;
import net.minecraft.resources.ResourceLocation;
import org.brokenedtz.nekoui.core.Constants;

import java.io.*;
import java.util.Properties;

public class Config {
    private static final String PROPERTIES_FILE_NAME = "nekoui.properties";
    private static final String JSON_FILE_NAME = "nekoui_config.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Properties properties;
    private static Config instance;

    @Expose
    public Background background = Background.YUUKA;

    @Expose
    public Music music = Music.MIYU;

    private Config() {
        properties = new Properties();
        loadProperties();
    }

    public static Config getInstance() {
        if (instance == null) {
            instance = new Config();
            instance.load();
        }
        return instance;
    }

    private void loadProperties() {
        File configDir = new File(Constants.configDir);
        if (!configDir.exists()) {
            configDir.mkdirs();
        }

        File propertiesFile = new File(configDir, PROPERTIES_FILE_NAME);
        if (!propertiesFile.exists()) {
            createDefaultProperties(propertiesFile);
        }

        try (FileInputStream input = new FileInputStream(propertiesFile)) {
            properties.load(input);
        } catch (IOException e) {
            e.printStackTrace();
        }

        background = Background.valueOf(properties.getProperty("background", Background.MIYU.name()));
        music = Music.valueOf(properties.getProperty("music", Music.MIYU.name()));
    }

    private void createDefaultProperties(File configFile) {
        try (FileOutputStream output = new FileOutputStream(configFile)) {
            properties.setProperty("background", Background.MIYU.name());
            properties.setProperty("music", Music.MIYU.name());
            properties.store(output, "NekoUI Default Configuration");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        loadJsonConfig();
        save();
    }

    private void loadJsonConfig() {
        File configDir = new File(Constants.configDir);
        File jsonFile = new File(configDir, JSON_FILE_NAME);
        if (jsonFile.exists()) {
            try (FileReader reader = new FileReader(jsonFile)) {
                Config config = GSON.fromJson(reader, Config.class);
                this.background = config.background;
                this.music = config.music;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void save() {
        properties.setProperty("background", background.name());
        properties.setProperty("music", music.name());

        File configDir = new File(Constants.configDir);
        File propertiesFile = new File(configDir, PROPERTIES_FILE_NAME);
        File jsonFile = new File(configDir, JSON_FILE_NAME);

        try (FileOutputStream output = new FileOutputStream(propertiesFile)) {
            properties.store(output, "NekoUI Configuration");
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (FileWriter writer = new FileWriter(jsonFile)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public enum Background {
        YUUKA("nekoui:background/yuuka/yuuka1.png", "nekoui:music.yuuka"),
        NOA("nekoui:background/noa/noa1.png", "nekoui:music.noa"),
        MIYU("nekoui:background/miyu/miyu1.png", "nekoui:music.miyu"),
        KOTAMA("nekoui:background/kotama/kotama1.png", "nekoui:music.kotama");

        private final String path;
        private final String musicKey;

        Background(String path, String musicKey) {
            this.path = path;
            this.musicKey = musicKey;
        }

        public String getPath() {
            return path;
        }

        public String getMusicKey() {
            return musicKey;
        }
    }

    public enum Music {
        MIYU(new ResourceLocation("nekoui", "miyu"));

        private final ResourceLocation soundLocation;

        Music(ResourceLocation soundLocation) {
            this.soundLocation = soundLocation;
        }

        public ResourceLocation getSoundLocation() {
            return soundLocation;
        }
    }
}
