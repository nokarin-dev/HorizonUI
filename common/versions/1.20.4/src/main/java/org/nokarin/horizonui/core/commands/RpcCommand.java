/**
 * All Rights Reserved
 * <p>
 * Copyright © 2025 by nokarin. All Rights Reserved.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the HorizonUI project, including all associated source code, assets, and documentation.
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
 *    b. Sharing the Project is permitted only if You share the original and official links to the Project (such as the official GitHub, Modrinth, CurseForge, or the official HorizonUI website).
 *    c. You are not allowed to share the Project using monetized links (such as ad shorteners or paid download mirrors).
 *    d. Any re-upload or redistribution must include clear attribution to the Author and must not misrepresent the source or author of the Project.
 * <p>
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.horizonui.core.commands;

import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.config.ConfigData.*;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class RpcCommand {
    private static final Config config = Config.getInstance();

    public static void execute(String[] args) {
        if (args.length == 0) {
            showHelp();
            return;
        }

        String subCommand = args[0].toLowerCase();
        String[] subArgs = Arrays.copyOfRange(args, 1, args.length);

        switch (subCommand) {
            case "enable":
                handleEnable(subArgs);
                break;
            case "interval":
                handleInterval(subArgs);
                break;
            case "display":
                handleDisplay(subArgs);
                break;
            case "privacy":
                handlePrivacy(subArgs);
                break;
            case "template":
                handleTemplate(subArgs);
                break;
            case "message":
                handleMessage(subArgs);
                break;
            case "advanced":
                handleAdvanced(subArgs);
                break;
            case "status":
                showStatus();
                break;
            case "reload":
                handleReload();
                break;
            case "export":
                handleExport(subArgs);
                break;
            case "import":
                handleImport(subArgs);
                break;
            case "reset":
                handleReset(subArgs);
                break;
            default:
                sendMessage("§cUnknown subcommand: " + subCommand, true);
                showHelp();
        }
    }

    private static void handleEnable(String[] args) {
        if (args.length == 0) {
            boolean current = config.isDiscordRpcEnabled();
            sendMessage("§6Discord RPC is currently: " + (current ? "§aEnabled" : "§cDisabled"));
            return;
        }

        boolean enable = parseBoolean(args[0]);
        config.setDiscordRpcEnabled(enable);
        sendMessage("§6Discord RPC " + (enable ? "§aenabled" : "§cdisabled"));
    }

    private static void handleInterval(String[] args) {
        if (args.length == 0) {
            int current = config.getDiscordUpdateInterval();
            sendMessage("§6Update interval: §b" + current + "ms");
            return;
        }

        try {
            int interval = Integer.parseInt(args[0]);
            if (interval < 1000 || interval > 60000) {
                sendMessage("§cInterval must be between 1000ms and 60000ms", true);
                return;
            }

            config.setDiscordUpdateInterval(interval);
            sendMessage("§6Update interval set to: §b" + interval + "ms");
        } catch (NumberFormatException e) {
            sendMessage("§cInvalid number: " + args[0], true);
        }
    }

    private static void handleDisplay(String[] args) {
        if (args.length == 0) {
            showDisplayStatus();
            return;
        }

        String option = args[0].toLowerCase();
        DisplayOptions display = config.getDiscordDisplayOptions();

        if (args.length == 1) {
            // Show current value
            showDisplayOption(option, display);
            return;
        }

        boolean value = parseBoolean(args[1]);

        switch (option) {
            case "health":
                display.showHealth = value;
                break;
            case "armor":
                display.showArmor = value;
                break;
            case "level":
                display.showLevel = value;
                break;
            case "time":
                display.showTime = value;
                break;
            case "biome":
                display.showBiome = value;
                break;
            case "dimension":
                display.showDimension = value;
                break;
            case "party":
                display.showParty = value;
                break;
            case "head":
                display.showHead = value;
                break;
            case "dynamic":
                display.dynamicImages = value;
                break;
            case "templates":
                display.useTemplates = value;
                break;
            case "timeformat":
                try {
                    DisplayOptions.TimeFormat format = DisplayOptions.TimeFormat.valueOf(args[1].toUpperCase());
                    display.timeFormat = format;
                    sendMessage("§6Time format set to: §b" + format.name());
                    config.save();
                    return;
                } catch (IllegalArgumentException e) {
                    sendMessage("§cValid time formats: ELAPSED, REMAINING, NONE", true);
                    return;
                }
            default:
                sendMessage("§cUnknown display option: " + option, true);
                sendMessage("§6Available options: health, armor, level, time, biome, dimension, party, head, dynamic, templates, timeformat");
                return;
        }

        config.save();
        sendMessage("§6Display option §b" + option + " §6set to: " + (value ? "§aEnabled" : "§cDisabled"));
    }

    private static void handlePrivacy(String[] args) {
        if (args.length == 0) {
            showPrivacyStatus();
            return;
        }

        String option = args[0].toLowerCase();
        PrivacySettings privacy = config.getDiscordPrivacySettings();

        if (args.length == 1) {
            showPrivacyOption(option, privacy);
            return;
        }

        switch (option) {
            case "coordinates":
                boolean coords = parseBoolean(args[1]);
                privacy.showCoordinates = coords;
                sendMessage("§6Coordinates " + (coords ? "§aenabled" : "§cdisabled"));
                break;
            case "serverip":
                boolean ip = parseBoolean(args[1]);
                privacy.showServerIp = ip;
                sendMessage("§6Server IP " + (ip ? "§aenabled" : "§cdisabled"));
                break;
            case "servername":
                boolean name = parseBoolean(args[1]);
                privacy.showServerName = name;
                sendMessage("§6Server name " + (name ? "§aenabled" : "§cdisabled"));
                break;
            case "playercount":
                boolean count = parseBoolean(args[1]);
                privacy.showPlayerCount = count;
                sendMessage("§6Player count " + (count ? "§aenabled" : "§cdisabled"));
                break;
            case "worldname":
                boolean world = parseBoolean(args[1]);
                privacy.showWorldName = world;
                sendMessage("§6World name " + (world ? "§aenabled" : "§cdisabled"));
                break;
            case "hideafk":
                boolean hideAfk = parseBoolean(args[1]);
                privacy.hideWhileAfk = hideAfk;
                sendMessage("§6Hide while AFK " + (hideAfk ? "§aenabled" : "§cdisabled"));
                break;
            case "autodetect":
                boolean autoDetect = parseBoolean(args[1]);
                privacy.autoDetectActivity = autoDetect;
                sendMessage("§6Auto detect activity " + (autoDetect ? "§aenabled" : "§cdisabled"));
                break;
            case "detectafk":
                boolean detectAfk = parseBoolean(args[1]);
                privacy.detectAfk = detectAfk;
                sendMessage("§6Detect AFK " + (detectAfk ? "§aenabled" : "§cdisabled"));
                break;
            case "precision":
                try {
                    int precision = Integer.parseInt(args[1]);
                    if (precision < 0 || precision > 3) {
                        sendMessage("§cPrecision must be between 0 and 3", true);
                        return;
                    }
                    privacy.coordinatePrecision = precision;
                    sendMessage("§6Coordinate precision set to: §b" + precision);
                } catch (NumberFormatException e) {
                    sendMessage("§cInvalid number: " + args[1], true);
                    return;
                }
                break;
            case "afktimeout":
                try {
                    int timeout = Integer.parseInt(args[1]) * 1000; // Convert seconds to milliseconds
                    privacy.afkTimeout = timeout;
                    sendMessage("§6AFK timeout set to: §b" + (timeout / 1000) + " seconds");
                } catch (NumberFormatException e) {
                    sendMessage("§cInvalid number: " + args[1], true);
                    return;
                }
                break;
            default:
                sendMessage("§cUnknown privacy option: " + option, true);
                sendMessage("§6Available options: coordinates, serverip, servername, playercount, worldname, hideafk, autodetect, detectafk, precision, afktimeout");
                return;
        }

        config.save();
    }

    private static void handleTemplate(String[] args) {
        if (args.length == 0) {
            showTemplates();
            return;
        }

        String action = args[0].toLowerCase();

        switch (action) {
            case "list":
                showTemplates();
                break;
            case "apply":
                if (args.length < 2) {
                    sendMessage("§cUsage: /nekoui rpc template apply <name>", true);
                    return;
                }
                config.applyTemplate(args[1].toLowerCase());
                sendMessage("§6Applied template: §b" + args[1]);
                break;
            case "create":
                if (args.length < 4) {
                    sendMessage("§cUsage: /nekoui rpc template create <name> <details> <state>", true);
                    return;
                }
                String name = args[1];
                String details = String.join(" ", Arrays.copyOfRange(args, 2, args.length - 1));
                String state = args[args.length - 1];
                config.createTemplate(name, details, state);
                sendMessage("§6Created template: §b" + name);
                break;
            case "remove":
                if (args.length < 2) {
                    sendMessage("§cUsage: /nekoui rpc template remove <name>", true);
                    return;
                }
                config.removeTemplate(args[1].toLowerCase());
                sendMessage("§6Removed template: §b" + args[1]);
                break;
            default:
                sendMessage("§cUnknown template action: " + action, true);
                sendMessage("§6Available actions: list, apply, create, remove");
        }
    }

    private static void handleMessage(String[] args) {
        if (args.length == 0) {
            showCustomMessages();
            return;
        }

        String action = args[0].toLowerCase();

        switch (action) {
            case "list":
                showCustomMessages();
                break;
            case "set":
                if (args.length < 3) {
                    sendMessage("§cUsage: /nekoui rpc message set <key> <message>", true);
                    return;
                }
                String key = args[1];
                String message = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                config.setCustomMessage(key, message);
                sendMessage("§6Set custom message for §b" + key + "§6: §f" + message);
                break;
            case "remove":
                if (args.length < 2) {
                    sendMessage("§cUsage: /nekoui rpc message remove <key>", true);
                    return;
                }
                config.removeCustomMessage(args[1]);
                sendMessage("§6Removed custom message: §b" + args[1]);
                break;
            case "get":
                if (args.length < 2) {
                    sendMessage("§cUsage: /nekoui rpc message get <key>", true);
                    return;
                }
                String msg = config.getCustomMessage(args[1]);
                sendMessage("§6Message for §b" + args[1] + "§6: §f" + (msg.isEmpty() ? "§c(not set)" : msg));
                break;
            default:
                sendMessage("§cUnknown message action: " + action, true);
                sendMessage("§6Available actions: list, set, remove, get");
        }
    }

    private static void handleAdvanced(String[] args) {
        if (args.length == 0) {
            showAdvancedStatus();
            return;
        }

        String option = args[0].toLowerCase();
        AdvancedOptions advanced = config.getDiscordAdvancedOptions();

        if (args.length == 1) {
            showAdvancedOption(option, advanced);
            return;
        }

        switch (option) {
            case "autoreconnect":
                boolean reconnect = parseBoolean(args[1]);
                advanced.autoReconnect = reconnect;
                sendMessage("§6Auto reconnect " + (reconnect ? "§aenabled" : "§cdisabled"));
                break;
            case "maxreconnect":
                try {
                    int max = Integer.parseInt(args[1]);
                    advanced.maxReconnectAttempts = max;
                    sendMessage("§6Max reconnect attempts set to: §b" + max);
                } catch (NumberFormatException e) {
                    sendMessage("§cInvalid number: " + args[1], true);
                    return;
                }
                break;
            case "reconnectdelay":
                try {
                    int delay = Integer.parseInt(args[1]);
                    advanced.reconnectDelay = delay;
                    sendMessage("§6Reconnect delay set to: §b" + delay + "ms");
                } catch (NumberFormatException e) {
                    sendMessage("§cInvalid number: " + args[1], true);
                    return;
                }
                break;
            case "debug":
                boolean debug = parseBoolean(args[1]);
                advanced.debugMode = debug;
                sendMessage("§6Debug mode " + (debug ? "§aenabled" : "§cdisabled"));
                break;
            case "buttons":
                boolean buttons = parseBoolean(args[1]);
                advanced.useButtons = buttons;
                sendMessage("§6Buttons " + (buttons ? "§aenabled" : "§cdisabled"));
                break;
            case "jointext":
                String joinText = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
                advanced.joinButtonText = joinText;
                sendMessage("§6Join button text set to: §f" + joinText);
                break;
            case "spectatetext":
                String spectateText = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
                advanced.spectateButtonText = spectateText;
                sendMessage("§6Spectate button text set to: §f" + spectateText);
                break;
            default:
                sendMessage("§cUnknown advanced option: " + option, true);
                sendMessage("§6Available options: autoreconnect, maxreconnect, reconnectdelay, debug, buttons, jointext, spectatetext");
                return;
        }

        config.save();
    }

    private static void showStatus() {
        sendMessage("§6=== HorizonUI Discord RPC Status ===");
        sendMessage("§6Enabled: " + (config.isDiscordRpcEnabled() ? "§aYes" : "§cNo"));
        sendMessage("§6Update Interval: §b" + config.getDiscordUpdateInterval() + "ms");

        DisplayOptions display = config.getDiscordDisplayOptions();
        sendMessage("§6Active Template: §b" + display.activeTemplate);
        sendMessage("§6Time Format: §b" + display.timeFormat.name());

        PrivacySettings privacy = config.getDiscordPrivacySettings();
        sendMessage("§6Coordinates: " + (privacy.showCoordinates ? "§aShown" : "§cHidden"));
        sendMessage("§6Auto Detect: " + (privacy.autoDetectActivity ? "§aEnabled" : "§cDisabled"));

        AdvancedOptions advanced = config.getDiscordAdvancedOptions();
        sendMessage("§6Debug Mode: " + (advanced.debugMode ? "§aEnabled" : "§cDisabled"));
    }

    private static void handleReload() {
        config.load();
        sendMessage("§6Configuration reloaded!");
    }

    private static void handleExport(String[] args) {
        if (args.length == 0) {
            sendMessage("§cUsage: /nekoui rpc export <filename>", true);
            return;
        }

        try {
            java.io.File file = new java.io.File(args[0] + ".json");
            config.exportConfig(file);
            sendMessage("§6Configuration exported to: §b" + file.getAbsolutePath());
        } catch (Exception e) {
            sendMessage("§cFailed to export configuration: " + e.getMessage(), true);
        }
    }

    private static void handleImport(String[] args) {
        if (args.length == 0) {
            sendMessage("§cUsage: /nekoui rpc import <filename>", true);
            return;
        }

        try {
            java.io.File file = new java.io.File(args[0] + ".json");
            if (!file.exists()) {
                sendMessage("§cFile not found: " + file.getAbsolutePath(), true);
                return;
            }

            config.importConfig(file);
            sendMessage("§6Configuration imported from: §b" + file.getAbsolutePath());
        } catch (Exception e) {
            sendMessage("§cFailed to import configuration: " + e.getMessage(), true);
        }
    }

    private static void handleReset(String[] args) {
        if (args.length == 0) {
            sendMessage("§cUsage: /nekoui rpc reset <section>", true);
            sendMessage("§6Available sections: display, privacy, advanced, templates, messages, all");
            return;
        }

        String section = args[0].toLowerCase();

        switch (section) {
            case "display":
                config.getDiscordRpcConfig().display = new DisplayOptions();
                sendMessage("§6Display settings reset to default");
                break;
            case "privacy":
                config.getDiscordRpcConfig().privacy = new PrivacySettings();
                sendMessage("§6Privacy settings reset to default");
                break;
            case "advanced":
                config.getDiscordRpcConfig().advanced = new AdvancedOptions();
                sendMessage("§6Advanced settings reset to default");
                break;
            case "templates":
                config.getDiscordRpcConfig().templates.clear();
                config.getDiscordRpcConfig().initializeDefaults();
                sendMessage("§6Templates reset to default");
                break;
            case "messages":
                config.getDiscordRpcConfig().customMessages.clear();
                sendMessage("§6Custom messages cleared");
                break;
            case "all":
                config.getDiscordRpcConfig().display = new DisplayOptions();
                config.getDiscordRpcConfig().privacy = new PrivacySettings();
                config.getDiscordRpcConfig().advanced = new AdvancedOptions();
                config.getDiscordRpcConfig().templates.clear();
                config.getDiscordRpcConfig().customMessages.clear();
                config.getDiscordRpcConfig().initializeDefaults();
                sendMessage("§6All RPC settings reset to default");
                break;
            default:
                sendMessage("§cUnknown section: " + section, true);
                sendMessage("§6Available sections: display, privacy, advanced, templates, messages, all");
                return;
        }

        config.save();
    }

    // Helper methods for showing status
    private static void showDisplayStatus() {
        DisplayOptions display = config.getDiscordDisplayOptions();
        sendMessage("§6=== Display Options ===");
        sendMessage("§6Health: " + formatBoolean(display.showHealth));
        sendMessage("§6Armor: " + formatBoolean(display.showArmor));
        sendMessage("§6Level: " + formatBoolean(display.showLevel));
        sendMessage("§6Time: " + formatBoolean(display.showTime));
        sendMessage("§6Biome: " + formatBoolean(display.showBiome));
        sendMessage("§6Dimension: " + formatBoolean(display.showDimension));
        sendMessage("§6Party: " + formatBoolean(display.showParty));
        sendMessage("§6Head: " + formatBoolean(display.showHead));
        sendMessage("§6Dynamic Images: " + formatBoolean(display.dynamicImages));
        sendMessage("§6Use Templates: " + formatBoolean(display.useTemplates));
        sendMessage("§6Time Format: §b" + display.timeFormat.name());
        sendMessage("§6Active Template: §b" + display.activeTemplate);
    }

    private static void showPrivacyStatus() {
        PrivacySettings privacy = config.getDiscordPrivacySettings();
        sendMessage("§6=== Privacy Settings ===");
        sendMessage("§6Show Coordinates: " + formatBoolean(privacy.showCoordinates));
        sendMessage("§6Show Server IP: " + formatBoolean(privacy.showServerIp));
        sendMessage("§6Show Server Name: " + formatBoolean(privacy.showServerName));
        sendMessage("§6Show Player Count: " + formatBoolean(privacy.showPlayerCount));
        sendMessage("§6Show World Name: " + formatBoolean(privacy.showWorldName));
        sendMessage("§6Hide While AFK: " + formatBoolean(privacy.hideWhileAfk));
        sendMessage("§6Auto Detect Activity: " + formatBoolean(privacy.autoDetectActivity));
        sendMessage("§6Detect AFK: " + formatBoolean(privacy.detectAfk));
        sendMessage("§6Coordinate Precision: §b" + privacy.coordinatePrecision);
        sendMessage("§6AFK Timeout: §b" + (privacy.afkTimeout / 1000) + " seconds");
    }

    private static void showAdvancedStatus() {
        AdvancedOptions advanced = config.getDiscordAdvancedOptions();
        sendMessage("§6=== Advanced Options ===");
        sendMessage("§6Auto Reconnect: " + formatBoolean(advanced.autoReconnect));
        sendMessage("§6Max Reconnect Attempts: §b" + advanced.maxReconnectAttempts);
        sendMessage("§6Reconnect Delay: §b" + advanced.reconnectDelay + "ms");
        sendMessage("§6Debug Mode: " + formatBoolean(advanced.debugMode));
        sendMessage("§6Use Buttons: " + formatBoolean(advanced.useButtons));
        sendMessage("§6Join Button Text: §f" + advanced.joinButtonText);
        sendMessage("§6Spectate Button Text: §f" + advanced.spectateButtonText);
    }

    private static void showTemplates() {
        Map<String, PresenceTemplate> templates = config.getDiscordRpcConfig().templates;
        sendMessage("§6=== Available Templates ===");
        if (templates.isEmpty()) {
            sendMessage("§cNo templates available");
            return;
        }

        for (Map.Entry<String, PresenceTemplate> entry : templates.entrySet()) {
            PresenceTemplate template = entry.getValue();
            sendMessage("§b" + entry.getKey() + "§6: §f" + template.details + " | " + template.state);
        }
    }

    private static void showCustomMessages() {
        Map<String, String> messages = config.getDiscordRpcConfig().customMessages;
        sendMessage("§6=== Custom Messages ===");
        if (messages.isEmpty()) {
            sendMessage("§cNo custom messages set");
            return;
        }

        for (Map.Entry<String, String> entry : messages.entrySet()) {
            sendMessage("§b" + entry.getKey() + "§6: §f" + entry.getValue());
        }
    }

    private static void showDisplayOption(String option, DisplayOptions display) {
        switch (option) {
            case "health":
                sendMessage("§6Health: " + formatBoolean(display.showHealth));
                break;
            case "armor":
                sendMessage("§6Armor: " + formatBoolean(display.showArmor));
                break;
            case "level":
                sendMessage("§6Level: " + formatBoolean(display.showLevel));
                break;
            case "time":
                sendMessage("§6Time: " + formatBoolean(display.showTime));
                break;
            case "biome":
                sendMessage("§6Biome: " + formatBoolean(display.showBiome));
                break;
            case "dimension":
                sendMessage("§6Dimension: " + formatBoolean(display.showDimension));
                break;
            case "party":
                sendMessage("§6Party: " + formatBoolean(display.showParty));
                break;
            case "head":
                sendMessage("§6Head: " + formatBoolean(display.showHead));
                break;
            case "dynamic":
                sendMessage("§6Dynamic Images: " + formatBoolean(display.dynamicImages));
                break;
            case "templates":
                sendMessage("§6Use Templates: " + formatBoolean(display.useTemplates));
                break;
            case "timeformat":
                sendMessage("§6Time Format: §b" + display.timeFormat.name());
                break;
            default:
                sendMessage("§cUnknown display option: " + option, true);
        }
    }

    private static void showPrivacyOption(String option, PrivacySettings privacy) {
        switch (option) {
            case "coordinates":
                sendMessage("§6Coordinates: " + formatBoolean(privacy.showCoordinates));
                break;
            case "serverip":
                sendMessage("§6Server IP: " + formatBoolean(privacy.showServerIp));
                break;
            case "servername":
                sendMessage("§6Server Name: " + formatBoolean(privacy.showServerName));
                break;
            case "playercount":
                sendMessage("§6Player Count: " + formatBoolean(privacy.showPlayerCount));
                break;
            case "worldname":
                sendMessage("§6World Name: " + formatBoolean(privacy.showWorldName));
                break;
            case "hideafk":
                sendMessage("§6Hide While AFK: " + formatBoolean(privacy.hideWhileAfk));
                break;
            case "autodetect":
                sendMessage("§6Auto Detect Activity: " + formatBoolean(privacy.autoDetectActivity));
                break;
            case "detectafk":
                sendMessage("§6Detect AFK: " + formatBoolean(privacy.detectAfk));
                break;
            case "precision":
                sendMessage("§6Coordinate Precision: §b" + privacy.coordinatePrecision);
                break;
            case "afktimeout":
                sendMessage("§6AFK Timeout: §b" + (privacy.afkTimeout / 1000) + " seconds");
                break;
            default:
                sendMessage("§cUnknown privacy option: " + option, true);
        }
    }

    private static void showAdvancedOption(String option, AdvancedOptions advanced) {
        switch (option) {
            case "autoreconnect":
                sendMessage("§6Auto Reconnect: " + formatBoolean(advanced.autoReconnect));
                break;
            case "maxreconnect":
                sendMessage("§6Max Reconnect Attempts: §b" + advanced.maxReconnectAttempts);
                break;
            case "reconnectdelay":
                sendMessage("§6Reconnect Delay: §b" + advanced.reconnectDelay + "ms");
                break;
            case "debug":
                sendMessage("§6Debug Mode: " + formatBoolean(advanced.debugMode));
                break;
            case "buttons":
                sendMessage("§6Use Buttons: " + formatBoolean(advanced.useButtons));
                break;
            case "jointext":
                sendMessage("§6Join Button Text: §f" + advanced.joinButtonText);
                break;
            case "spectatetext":
                sendMessage("§6Spectate Button Text: §f" + advanced.spectateButtonText);
                break;
            default:
                sendMessage("§cUnknown advanced option: " + option, true);
        }
    }

    private static void showHelp() {
        sendMessage("§6=== HorizonUI RPC Commands ===");
        sendMessage("§b/nekoui rpc enable [true/false] §7- Enable/disable RPC");
        sendMessage("§b/nekoui rpc interval [ms] §7- Set update interval (1000-60000ms)");
        sendMessage("§b/nekoui rpc display [option] [value] §7- Configure display options");
        sendMessage("§b/nekoui rpc privacy [option] [value] §7- Configure privacy settings");
        sendMessage("§b/nekoui rpc template [action] §7- Manage presence templates");
        sendMessage("§b/nekoui rpc message [action] §7- Manage custom messages");
        sendMessage("§b/nekoui rpc advanced [option] [value] §7- Configure advanced options");
        sendMessage("§b/nekoui rpc status §7- Show current RPC status");
        sendMessage("§b/nekoui rpc reload §7- Reload configuration");
        sendMessage("§b/nekoui rpc export <filename> §7- Export configuration");
        sendMessage("§b/nekoui rpc import <filename> §7- Import configuration");
        sendMessage("§b/nekoui rpc reset <section> §7- Reset settings to default");
        sendMessage("");
        sendMessage("§7Use commands without values to see current settings");
        sendMessage("§7Examples:");
        sendMessage("§f  /nekoui rpc enable true");
        sendMessage("§f  /nekoui rpc display health false");
        sendMessage("§f  /nekoui rpc privacy coordinates true");
        sendMessage("§f  /nekoui rpc template apply detailed");
    }

    // Utility methods
    private static boolean parseBoolean(String value) {
        return value.equalsIgnoreCase("true") ||
                value.equalsIgnoreCase("yes") ||
                value.equalsIgnoreCase("on") ||
                value.equalsIgnoreCase("1");
    }

    private static String formatBoolean(boolean value) {
        return value ? "§aEnabled" : "§cDisabled";
    }

    private static void sendMessage(String message) {
        sendMessage(message, false);
    }

    private static void sendMessage(String message, boolean isError) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            Component text = Component.literal(message);
            if (isError) {
                text = text.copy().withStyle(Style.EMPTY.withColor(ChatFormatting.RED));
            }
            client.player.sendSystemMessage(text);
        }
    }

    // Tab completion support
    public static List<String> getTabCompletions(String[] args) {
        if (args.length == 0) {
            return Arrays.asList("enable", "interval", "display", "privacy", "template",
                    "message", "advanced", "status", "reload", "export", "import", "reset");
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "enable":
                if (args.length == 2) {
                    return Arrays.asList("true", "false");
                }
                break;

            case "display":
                if (args.length == 2) {
                    return Arrays.asList("health", "armor", "level", "time", "biome",
                            "dimension", "party", "head", "dynamic", "templates", "timeformat");
                } else if (args.length == 3 && !args[1].equals("timeformat")) {
                    return Arrays.asList("true", "false");
                } else if (args.length == 3) {
                    return Arrays.asList("ELAPSED", "REMAINING", "NONE");
                }
                break;

            case "privacy":
                if (args.length == 2) {
                    return Arrays.asList("coordinates", "serverip", "servername", "playercount",
                            "worldname", "hideafk", "autodetect", "detectafk", "precision", "afktimeout");
                } else if (args.length == 3 && !args[1].equals("precision") && !args[1].equals("afktimeout")) {
                    return Arrays.asList("true", "false");
                }
                break;

            case "template":
                if (args.length == 2) {
                    return Arrays.asList("list", "apply", "create", "remove");
                } else if (args.length == 3 && (args[1].equals("apply") || args[1].equals("remove"))) {
                    return config.getDiscordRpcConfig().templates.keySet().stream().toList();
                }
                break;

            case "message":
                if (args.length == 2) {
                    return Arrays.asList("list", "set", "remove", "get");
                } else if (args.length == 3 && (args[1].equals("remove") || args[1].equals("get"))) {
                    return config.getDiscordRpcConfig().customMessages.keySet().stream().toList();
                }
                break;

            case "advanced":
                if (args.length == 2) {
                    return Arrays.asList("autoreconnect", "maxreconnect", "reconnectdelay",
                            "debug", "buttons", "jointext", "spectatetext");
                } else if (args.length == 3 && (args[1].equals("autoreconnect") ||
                        args[1].equals("debug") || args[1].equals("buttons"))) {
                    return Arrays.asList("true", "false");
                }
                break;

            case "reset":
                if (args.length == 2) {
                    return Arrays.asList("display", "privacy", "advanced", "templates", "messages", "all");
                }
                break;
        }

        return List.of();
    }
}
