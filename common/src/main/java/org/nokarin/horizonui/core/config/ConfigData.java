/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core.config;

import java.util.HashMap;
import java.util.Map;

public class ConfigData {
    public int backgroundFrame = 20;
    public String background = "default";
    public boolean agreedToTerms = false;
    public boolean autoUpdater = false;

    public DiscordRpcConfig discordRpc = new DiscordRpcConfig();
    public static class DiscordRpcConfig {
        public boolean enabled = true;
        public int updateInterval = 1000;

        public DisplayOptions display = new DisplayOptions();

        public PrivacySettings privacy = new PrivacySettings();

        public Map<String, String> customMessages = new HashMap<>();

        public Map<String, PresenceTemplate> templates = new HashMap<>();

        public boolean trackStatistics = true;

        public AdvancedOptions advanced = new AdvancedOptions();

        public DiscordRpcConfig() {
            initializeDefaults();
        }

        public void initializeDefaults() {
            customMessages.put("menu", "Browsing menus");
            customMessages.put("loading", "Loading world...");
            customMessages.put("paused", "Game paused");

            PresenceTemplate casual = new PresenceTemplate("Casual");
            casual.details = "Playing Minecraft";
            casual.state = "Having fun";
            casual.showStats = false;
            casual.showLocation = false;
            templates.put("casual", casual);

            PresenceTemplate detailed = new PresenceTemplate("Detailed");
            detailed.details = "{gamemode} in {dimension}";
            detailed.state = "{activity} | {stats}";
            detailed.showStats = true;
            detailed.showLocation = true;
            templates.put("detailed", detailed);

            PresenceTemplate streaming = new PresenceTemplate("Streaming");
            streaming.details = "🔴 Live on Twitch";
            streaming.state = "{gamemode} - {dimension}";
            streaming.showStats = false;
            streaming.showLocation = false;
            templates.put("streaming", streaming);
        }
    }

    public static class DisplayOptions {
        public boolean showHealth = true;
        public boolean showArmor = true;
        public boolean showLevel = true;
        public boolean showTime = true;
        public boolean showBiome = true;
        public boolean showDimension = true;
        public boolean showParty = true;
        public boolean showHead = true;
        public boolean dynamicImages = true;
        public boolean useTemplates = false;
        public String activeTemplate = "detailed";

        public enum TimeFormat {
            ELAPSED, REMAINING, NONE
        }
        public TimeFormat timeFormat = TimeFormat.ELAPSED;
    }

    public static class PrivacySettings {
        public boolean showCoordinates = false;
        public boolean showServerIp = false;
        public boolean showServerName = true;
        public boolean showPlayerCount = false;
        public boolean showWorldName = true;
        public boolean obfuscateInHardcore = true;
        public boolean hideWhileAfk = false;
        public boolean autoDetectActivity = true;
        public boolean detectAfk = true;
        public int autoDetection = 1000;
        public int afkTimeout = 300000; // 5 minutes

        public int coordinatePrecision = 2;
    }

    public static class AdvancedOptions {
        public boolean autoReconnect = true;
        public int maxReconnectAttempts = 5;
        public int reconnectDelay = 5000;
        public boolean debugMode = false;
        public boolean verboseMode = false;
        public boolean useButtons = true;
        public String joinButtonText = "Join Server";
        public String spectateButtonText = "Spectate";

        public Map<String, Integer> activityPriorities = new HashMap<>();

        public AdvancedOptions() {
            activityPriorities.put("FIGHTING", 10);
            activityPriorities.put("MINING", 5);
            activityPriorities.put("BUILDING", 4);
            activityPriorities.put("EXPLORING", 3);
            activityPriorities.put("CRAFTING", 2);
            activityPriorities.put("IDLE", 1);
            activityPriorities.put("AFK", 0);
        }
    }

    public static class PresenceTemplate {
        public String name;
        public String details;
        public String state;
        public String largeImageKey;
        public String smallImageKey;
        public boolean showStats;
        public boolean showLocation;

        public PresenceTemplate(String name) {
            this.name = name;
        }
    }

    public static class Statistics {
        public long totalPlayTime = 0;
        public Map<String, Long> dimensionTime = new HashMap<>();
        public Map<String, Long> activityTime = new HashMap<>();
        public long totalMobsKilled = 0;
        public long totalBlocksPlaced = 0;
        public long totalDistanceTraveled = 0;
        public Map<String, Integer> serverPlayCount = new HashMap<>();
    }
}