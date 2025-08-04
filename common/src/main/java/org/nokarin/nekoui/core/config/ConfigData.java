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

import java.util.HashMap;
import java.util.Map;

public class ConfigData {
    // Mods settings
    public int backgroundFrame = 20;
    public String background = "default";
    public boolean agreedToTerms = false;
    public boolean lowQualityMode = false;
    public boolean autoDetectPerformance = true;

    // Discord RPC settings
    public DiscordRpcConfig discordRpc = new DiscordRpcConfig();

    public static class DiscordRpcConfig {
        // Basic settings
        public boolean enabled = true;
        public int updateInterval = 1000;

        // Display options
        public DisplayOptions display = new DisplayOptions();

        // Privacy settings
        public PrivacySettings privacy = new PrivacySettings();

        // Custom messages
        public Map<String, String> customMessages = new HashMap<>();

        // Presence templates
        public Map<String, PresenceTemplate> templates = new HashMap<>();

        // Statistics tracking
        public boolean trackStatistics = true;

        // Advanced options
        public AdvancedOptions advanced = new AdvancedOptions();

        public DiscordRpcConfig() {
            initializeDefaults();
        }

        public void initializeDefaults() {
            // Default custom messages
            customMessages.put("menu", "Browsing menus");
            customMessages.put("loading", "Loading world...");
            customMessages.put("paused", "Game paused");

            // Default templates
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

        // Time format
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

        // Coordinate precision (0 = exact, 1 = 10s, 2 = 100s, 3 = 1000s)
        public int coordinatePrecision = 2;
    }

    public static class AdvancedOptions {
        public boolean autoReconnect = true;
        public int maxReconnectAttempts = 5;
        public int reconnectDelay = 5000;
        public boolean debugMode = false;
        public boolean useButtons = true;
        public String joinButtonText = "Join Server";
        public String spectateButtonText = "Spectate";

        // Rich presence priorities
        public Map<String, Integer> activityPriorities = new HashMap<>();

        public AdvancedOptions() {
            // Default priorities (higher = more important)
            activityPriorities.put("FIGHTING", 10);
            activityPriorities.put("MINING", 5);
            activityPriorities.put("BUILDING", 4);
            activityPriorities.put("EXPLORING", 3);
            activityPriorities.put("CRAFTING", 2);
            activityPriorities.put("IDLE", 1);
            activityPriorities.put("AFK", 0);
        }
    }

    // Presence templates for quick switching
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

    // Statistics tracking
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