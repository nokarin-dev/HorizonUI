/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or legal entity exercising permissions granted by this license.
 *    - "Background Assets" refers to visual background files (static or animated) used by the Project, whether bundled or provided separately via external resource packs.
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project, excluding Background Assets;
 *    c. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    d. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    e. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    f. Re-publishing, uploading, or making the Project available to the public in any form without following the Attribution and Sharing Guidelines (see Section 13).
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain, except as permitted in Section 13.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    The Project is an independent creation and is not affiliated with, endorsed by, or associated with any third-party game, company, or brand. Any external assets (including custom backgrounds) created or used by users are the sole responsibility of their respective creators.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This License remains in effect as long as You follow all terms stated herein. If You violate any part of this License — including but not limited to modifying or redistributing the Project without permission — Your right to use the Project will be considered terminated. You must then immediately stop using the Project and delete all copies in your possession. Continued use or public distribution of the Project after your rights have been terminated will be considered a violation of copyright law and may result in reporting or legal action. The Author reserves the right to take appropriate action if the License is violated.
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
 * 13. Attribution and Sharing Guidelines:
 *    a. You are allowed to use and display the Project (including in screenshots, videos, and livestreams) for content creation purposes such as YouTube videos, Twitch streams, or similar, as long as the content is not monetizing the Project directly (e.g., charging access to the mod or using the mod as the main revenue driver).
 *    b. Sharing the Project is permitted only if You share the original and official links to the Project (such as the official GitHub, Modrinth, CurseForge, or the official NekoUI website).
 *    c. You are not allowed to share the Project using monetized links (such as ad shorteners or paid download mirrors).
 *    d. Any re-upload or redistribution must include clear attribution to the Author and must not misrepresent the source or author of the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.nekoui.core.config;

import org.nokarin.nekoui.core.config.ConfigData.*;
import org.nokarin.nekoui.core.Constants;
import org.nokarin.nekoui.core.background.BackgroundBuilder;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.util.concurrent.CompletableFuture;

public class Config {
	private static final String CONFIG_FILE_NAME = "nekoui.json";
	private static final String STATS_FILE_NAME = "discord_rpc_stats.json";
	private static Config instance;

	private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

	private ConfigData data = new ConfigData();
	private Statistics statistics = new Statistics();

	private Config() {
		loadConfig();
	}

	public static Config getInstance() {
		if (instance == null) {
			instance = new Config();
			instance.load();
		}
		return instance;
	}

	private void loadConfig() {
		File configDir = new File(Constants.configDir);
		if (!configDir.exists()) {
			configDir.mkdirs();
		}

		File configFile = new File(configDir, CONFIG_FILE_NAME);
		if (!configFile.exists()) {
			createDefaultConfig(configFile);
		}

		try (Reader reader = new FileReader(configFile)) {
			ConfigData loaded = gson.fromJson(reader, ConfigData.class);
			if (loaded != null) {
				this.data = loaded;
			}
		} catch (Throwable e) {
			Constants.LOG.printStackTrace(e, true, "NekoUI Error:", "Config", System.out);
		}
	}

	private void createDefaultConfig(File configFile) {
		try {
			saveToFile(configFile);
		} catch (Throwable e) {
			Constants.LOG.printStackTrace(e, true, "NekoUI Error:", "Config", System.out);
		}
	}

	private void validateConfig() {
		// Ensure all required Discord RPC fields exist
		if (data.discordRpc.display == null) data.discordRpc.display = new DisplayOptions();
		if (data.discordRpc.privacy == null) data.discordRpc.privacy = new PrivacySettings();
		if (data.discordRpc.advanced == null) data.discordRpc.advanced = new AdvancedOptions();
		if (data.discordRpc.customMessages == null) data.discordRpc.customMessages = new java.util.HashMap<>();
		if (data.discordRpc.templates == null) data.discordRpc.templates = new java.util.HashMap<>();

		// Validate ranges
		data.discordRpc.updateInterval = Math.max(1000, Math.min(60000, data.discordRpc.updateInterval));
		data.discordRpc.privacy.coordinatePrecision = Math.max(0, Math.min(3, data.discordRpc.privacy.coordinatePrecision));
	}

	public void load() {
		loadConfig();
		loadStatistics().join();
		save(); // ensure initialized
	}

	public void save() {
		File configDir = new File(Constants.configDir);
		File configFile = new File(configDir, CONFIG_FILE_NAME);

		try {
			saveToFile(configFile);
		} catch (Throwable e) {
			Constants.LOG.printStackTrace(e, true, "NekoUI Error:", "Config", System.out);
		}
	}

	private void saveToFile(File file) throws IOException {
		try (Writer writer = new FileWriter(file)) {
			gson.toJson(this.data, writer);
		}
	}

	public int getBackgroundFrame() {
		return data.backgroundFrame;
	}

	public void setBackgroundFrame(int frame) {
		data.backgroundFrame = frame;
		save();
	}

	public String getBackground() {
		return data.background;
	}

	public void setBackground(String bg) {
		data.background = bg;
		save();
		BackgroundBuilder.selectBackground(bg);
	}

	public boolean hasAgreed() {
		return data.agreedToTerms;
	}

	public void setAgreed() {
		data.agreedToTerms = true;
		save();
	}

	public boolean isLowQualityMode() {
		return data.lowQualityMode;
	}

	public void setLowQualityMode(boolean value) {
		data.lowQualityMode = value;
		save();
	}

	public boolean isAutoDetectPerformance() {
		return data.autoDetectPerformance;
	}

	public DiscordRpcConfig getDiscordRpcConfig() {
		return data.discordRpc;
	}

	public boolean isDiscordRpcEnabled() {
		return data.discordRpc.enabled;
	}

	public void setDiscordRpcEnabled(boolean enabled) {
		data.discordRpc.enabled = enabled;
		save();
	}

	public int getDiscordUpdateInterval() {
		return data.discordRpc.updateInterval;
	}

	public int getAutoDetectionInterval() {
		return data.discordRpc.privacy.autoDetection;
	}

	public void setAutoDetectionInterval(int key) {
		data.discordRpc.privacy.autoDetection = key;
		save();
	}

	public void setDiscordUpdateInterval(int interval) {
		data.discordRpc.updateInterval = Math.max(1000, Math.min(60000, interval));
		save();
	}

	public DisplayOptions getDiscordDisplayOptions() {
		return data.discordRpc.display;
	}

	public PrivacySettings getDiscordPrivacySettings() {
		return data.discordRpc.privacy;
	}

	public AdvancedOptions getDiscordAdvancedOptions() {
		return data.discordRpc.advanced;
	}

	// Template management
	public void applyTemplate(String templateName) {
		PresenceTemplate template = data.discordRpc.templates.get(templateName);
		if (template != null) {
			data.discordRpc.display.activeTemplate = templateName;
			data.discordRpc.display.showHealth = template.showStats;
			data.discordRpc.privacy.showCoordinates = template.showLocation;
			save();
		}
	}

	public void createTemplate(String name, String details, String state) {
		PresenceTemplate template = new PresenceTemplate(name);
		template.details = details;
		template.state = state;
		template.showStats = data.discordRpc.display.showHealth;
		template.showLocation = data.discordRpc.privacy.showCoordinates;

		data.discordRpc.templates.put(name.toLowerCase(), template);
		save();
	}

	public void removeTemplate(String name) {
		data.discordRpc.templates.remove(name.toLowerCase());
		save();
	}

	// Statistics management
	public CompletableFuture<Void> loadStatistics() {
		return CompletableFuture.runAsync(() -> {
			if (!data.discordRpc.trackStatistics) return;

			try {
				File configDir = new File(Constants.configDir);
				File statsFile = new File(configDir, STATS_FILE_NAME);

				if (statsFile.exists()) {
					try (Reader reader = new FileReader(statsFile)) {
						Statistics loaded = gson.fromJson(reader, Statistics.class);
						if (loaded != null) {
							this.statistics = loaded;
						}
					}
				}
			} catch (Exception e) {
				Constants.LOG.printStackTrace(e, true, "NekoUI Error:", "Statistics", System.out);
			}
		});
	}

	public CompletableFuture<Void> saveStatistics() {
		return CompletableFuture.runAsync(() -> {
			if (!data.discordRpc.trackStatistics) return;

			try {
				File configDir = new File(Constants.configDir);
				File statsFile = new File(configDir, STATS_FILE_NAME);

				try (Writer writer = new FileWriter(statsFile)) {
					gson.toJson(this.statistics, writer);
				}
			} catch (Exception e) {
				Constants.LOG.printStackTrace(e, true, "NekoUI Error:", "Statistics", System.out);
			}
		});
	}

	public Statistics getStatistics() {
		return statistics;
	}

	// Privacy utilities
	public String obfuscateCoordinate(int coord) {
		int precision = data.discordRpc.privacy.coordinatePrecision;
		if (precision == 0) return String.valueOf(coord);

		int factor = (int) Math.pow(10, precision);
		int rounded = (coord / factor) * factor;
		return "~" + rounded;
	}

	public boolean shouldHidePresence() {
		return data.discordRpc.privacy.hideWhileAfk;
	}

	// Import/Export configuration
	public void exportConfig(File file) throws IOException {
		JsonObject export = new JsonObject();
		export.add("config", gson.toJsonTree(data));
		export.add("statistics", gson.toJsonTree(statistics));
		export.addProperty("version", "1.0");
		export.addProperty("exportDate", System.currentTimeMillis());

		try (FileWriter writer = new FileWriter(file)) {
			gson.toJson(export, writer);
		}
	}

	public void importConfig(File file) throws IOException {
		try (FileReader reader = new FileReader(file)) {
			JsonObject imported = JsonParser.parseReader(reader).getAsJsonObject();

			if (imported.has("config")) {
				ConfigData imported_config = gson.fromJson(imported.get("config"), ConfigData.class);
				if (imported_config != null) {
					this.data = imported_config;
					validateConfig();
					save();
				}
			}

			if (imported.has("statistics") && data.discordRpc.trackStatistics) {
				Statistics imported_stats = gson.fromJson(imported.get("statistics"), Statistics.class);
				if (imported_stats != null) {
					this.statistics = imported_stats;
					saveStatistics().join();
				}
			}
		}
	}

	// Custom message management
	public void setCustomMessage(String key, String message) {
		data.discordRpc.customMessages.put(key, message);
		save();
	}

	public String getCustomMessage(String key) {
		return data.discordRpc.customMessages.getOrDefault(key, "");
	}

	public void removeCustomMessage(String key) {
		data.discordRpc.customMessages.remove(key);
		save();
	}

	// Activity Detection
	public boolean getAutoDetectActivity() {
		return data.discordRpc.privacy.autoDetectActivity;
	}

	public void setAutoDetectActiviy(boolean key) {
		data.discordRpc.privacy.autoDetectActivity = key;
		save();
	};
}
