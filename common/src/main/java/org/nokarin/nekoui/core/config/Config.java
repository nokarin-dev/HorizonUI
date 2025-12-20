/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * Note: This license is based on common principles of “All Rights Reserved” and designed to be clear and understandable for community modding use. While not written by a legal professional, it outlines specific usage terms intended to protect the integrity of the NekoUI project.
 * <p>
 * ---
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the NekoUI project, including all associated source code, assets, and documentation.
 *    - "You" or "Your" refers to any individual or entity using the Project under this License.
 *    - "Background Assets" refers to visual background files (static or animated) supported by the Project via external resource packs.
 * <p>
 * 2. Grant of License:
 *    You are granted a personal, non-exclusive, non-transferable, and revocable license to use the Project strictly for **non-commercial** and **personal** purposes only, subject to the terms of this License.
 * <p>
 * 3. Restrictions:
 *    You May NOT:
 *    a. Sell, license, rent, or otherwise commercialize the Project or any modifications of it;
 *    b. Modify, decompile, reverse engineer, adapt, or create derivative works based on the Project (excluding Background Assets);
 *    c. Remove or alter any copyright notices;
 *    d. Redistribute the Project in any form except through official links as stated in Section 13;
 *    e. Use monetized links (e.g., ad shorteners, paid mirrors) to distribute the Project;
 *    f. Use the Project in any way that is unlawful, misleading, or harmful to the community or the Author.
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is intended for free, non-commercial use. Monetization (such as ads, subscriptions, or paid access) that relies directly on the Project is not allowed unless explicitly permitted in writing.
 * <p>
 * 5. No Affiliation Disclaimer:
 *    NekoUI is an independent project and is not affiliated with, endorsed by, or associated with any third-party company, game, or brand. Any external background assets used or created by users remain their own responsibility.
 * <p>
 * 6. Ownership:
 *    All rights, title, and interest in the Project remain with the Author. This License grants usage rights only—it does not transfer ownership of the Project or any part thereof.
 * <p>
 * 7. Termination:
 *    This License remains valid only while You comply with its terms. If You violate any part of it (such as by redistributing or modifying the Project without permission), Your license will be considered **revoked immediately**. You must cease all use and delete all copies of the Project. Continued use or distribution after termination may result in takedown requests or legal action via platforms or applicable law. The Author may take appropriate action to enforce this.
 * <p>
 * 8. Disclaimer of Warranties:
 *    The Project is provided "AS IS" without warranty of any kind. The Author makes no guarantees of performance, stability, or fitness for any purpose.
 * <p>
 * 9. Limitation of Liability:
 *    The Author shall not be held liable for any damages (including data loss, system failure, or other consequences) resulting from the use of the Project.
 * <p>
 * 10. Governing Law:
 *    This Agreement is governed by the applicable laws of the Author's country (Indonesia) or the user’s local jurisdiction where appropriate.
 *    Legal disputes may be addressed through the terms of service of the hosting platform (e.g., Modrinth, CurseForge).
 * <p>
 * 11. Entire Agreement:
 *    This document constitutes the entire License agreement between You and the Author regarding the use of the Project.
 * <p>
 * 12. Changes to this Agreement:
 *    The Author reserves the right to update this License. Material changes will be announced at least 30 days in advance on official channels.
 * <p>
 * 13. Attribution and Sharing Guidelines:
 *    a. You may show the Project in videos, livestreams, or screenshots, as long as the Project is not the main monetized content.
 *    b. You may share the Project only by linking to the official pages (GitHub, Modrinth, CurseForge, etc.).
 *    c. Re-uploading the mod is prohibited unless authorized.
 *    d. Clear attribution to the Author ("nokarin") is required in any redistributable or public-facing content involving the Project.
 * <p>
 * 14. Contributor Exception
 *    This section applies only to the repository "NekoUI-Resources".
 * <p>
 *    a. You may contribute original assets to the `assets/` folder, such as translation files or UI variants.
 *    b. All contributions must be:
 *       - Free of third-party rights
 *       - Non-commercial
 *       - Compatible with the format and structure of the repository
 *    c. By submitting content, You agree that:
 *       - The Author has the right to use, modify, and publish your work as part of the Project
 *       - No compensation is owed beyond optional credit
 *    d. This section does **not** apply to the main NekoUI codebase or other repositories.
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
