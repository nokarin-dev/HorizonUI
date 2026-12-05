/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.config;

import org.nokarin.horizonui.core.config.ConfigData.*;
import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.background.BackgroundBuilder;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.util.concurrent.CompletableFuture;

public class Config {
	private static final String CONFIG_FILE_NAME = "horizonui.json";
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
			Constants.LOG.printStackTrace(e, true, "HorizonUI Error:", "Config", System.out);
		}
	}

	private void createDefaultConfig(File configFile) {
		try {
			saveToFile(configFile);
		} catch (Throwable e) {
			Constants.LOG.printStackTrace(e, true, "HorizonUI Error:", "Config", System.out);
		}
	}

	private void validateConfig() {
		if (data.discordRpc.display == null) data.discordRpc.display = new DisplayOptions();
		if (data.discordRpc.privacy == null) data.discordRpc.privacy = new PrivacySettings();
		if (data.discordRpc.advanced == null) data.discordRpc.advanced = new AdvancedOptions();
		if (data.discordRpc.customMessages == null) data.discordRpc.customMessages = new java.util.HashMap<>();
		if (data.discordRpc.templates == null) data.discordRpc.templates = new java.util.HashMap<>();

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
			Constants.LOG.printStackTrace(e, true, "HorizonUI Error:", "Config", System.out);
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

	public boolean getAutoUpdater() {
		return data.autoUpdater;
	}

	public void setAutoUpdater(boolean autoUpdater) {
		data.autoUpdater = autoUpdater;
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
				Constants.LOG.printStackTrace(e, true, "HorizonUI Error:", "Statistics", System.out);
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
				Constants.LOG.printStackTrace(e, true, "HorizonUI Error:", "Statistics", System.out);
			}
		});
	}

	public Statistics getStatistics() {
		return statistics;
	}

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

	public boolean getAutoDetectActivity() {
		return data.discordRpc.privacy.autoDetectActivity;
	}

	public void setAutoDetectActiviy(boolean key) {
		data.discordRpc.privacy.autoDetectActivity = key;
		save();
	};
}
