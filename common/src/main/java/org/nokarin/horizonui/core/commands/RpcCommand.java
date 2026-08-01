/**
 * All Rights Reserved
 * <p>
 * Copyright © 2026 by nokarin. All Rights Reserved.
 * <p>
 * Note: This license is based on common principles of “All Rights Reserved” and designed to be clear and understandable for community modding use. While not written by a legal professional, it outlines specific usage terms intended to protect the integrity of the HorizonUI project.
 * <p>
 * TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION
 * <p>
 * 1. Definitions:
 *    - "Author" refers to nokarin.
 *    - "Project" refers to the HorizonUI project, including all associated source code, assets, and documentation.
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
 *    HorizonUI is an independent project and is not affiliated with, endorsed by, or associated with any third-party company, game, or brand. Any external background assets used or created by users remain their own responsibility.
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
 * By using the Project, You acknowledge that You have read this Agreement, understand it, and agree to be bound by its terms and conditions.
 */
package org.nokarin.horizonui.core.commands;

import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.utils.McCompat;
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
                    sendMessage("§cUsage: /horizonui rpc template apply <name>", true);
                    return;
                }
                config.applyTemplate(args[1].toLowerCase());
                sendMessage("§6Applied template: §b" + args[1]);
                break;
            case "create":
                if (args.length < 4) {
                    sendMessage("§cUsage: /horizonui rpc template create <name> <details> <state>", true);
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
                    sendMessage("§cUsage: /horizonui rpc template remove <name>", true);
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
                    sendMessage("§cUsage: /horizonui rpc message set <key> <message>", true);
                    return;
                }
                String key = args[1];
                String message = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                config.setCustomMessage(key, message);
                sendMessage("§6Set custom message for §b" + key + "§6: §f" + message);
                break;
            case "remove":
                if (args.length < 2) {
                    sendMessage("§cUsage: /horizonui rpc message remove <key>", true);
                    return;
                }
                config.removeCustomMessage(args[1]);
                sendMessage("§6Removed custom message: §b" + args[1]);
                break;
            case "get":
                if (args.length < 2) {
                    sendMessage("§cUsage: /horizonui rpc message get <key>", true);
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
            case "verbose":
                boolean verbose = parseBoolean(args[1]);
                advanced.verboseMode = verbose;
                sendMessage("§6Verbose mode " + (verbose ? "§aenabled" : "§cdisabled"));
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
                sendMessage("§6Available options: autoreconnect, maxreconnect, reconnectdelay, debug, verbose, buttons, jointext, spectatetext");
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
        sendMessage("§6Verbose Mode: " + (advanced.verboseMode ? "§aEnabled" : "§cDisabled"));
    }

    private static void handleReload() {
        config.load();
        sendMessage("§6Configuration reloaded!");
    }

    private static void handleExport(String[] args) {
        if (args.length == 0) {
            sendMessage("§cUsage: /horizonui rpc export <filename>", true);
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
            sendMessage("§cUsage: /horizonui rpc import <filename>", true);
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
            sendMessage("§cUsage: /horizonui rpc reset <section>", true);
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
        sendMessage("§6Verbose Mode: " + formatBoolean(advanced.verboseMode));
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
            case "verbose":
                sendMessage("§6Verbose Mode: " + formatBoolean(advanced.verboseMode));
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
        sendMessage("§b/horizonui rpc enable [true/false] §7- Enable/disable RPC");
        sendMessage("§b/horizonui rpc interval [ms] §7- Set update interval (1000-60000ms)");
        sendMessage("§b/horizonui rpc display [option] [value] §7- Configure display options");
        sendMessage("§b/horizonui rpc privacy [option] [value] §7- Configure privacy settings");
        sendMessage("§b/horizonui rpc template [action] §7- Manage presence templates");
        sendMessage("§b/horizonui rpc message [action] §7- Manage custom messages");
        sendMessage("§b/horizonui rpc advanced [option] [value] §7- Configure advanced options");
        sendMessage("§b/horizonui rpc status §7- Show current RPC status");
        sendMessage("§b/horizonui rpc reload §7- Reload configuration");
        sendMessage("§b/horizonui rpc export <filename> §7- Export configuration");
        sendMessage("§b/horizonui rpc import <filename> §7- Import configuration");
        sendMessage("§b/horizonui rpc reset <section> §7- Reset settings to default");
        sendMessage("");
        sendMessage("§7Use commands without values to see current settings");
        sendMessage("§7Examples:");
        sendMessage("§f  /horizonui rpc enable true");
        sendMessage("§f  /horizonui rpc display health false");
        sendMessage("§f  /horizonui rpc privacy coordinates true");
        sendMessage("§f  /horizonui rpc template apply detailed");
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
            McCompat.sendPlayerMessage(client.player, text);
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
                            "debug", "verbose", "buttons", "jointext", "spectatetext");
                } else if (args.length == 4 && (args[1].equals("autoreconnect") ||
                        args[1].equals("debug") ||
                        args[1].equals("verbose") ||
                        args[1].equals("buttons")
                )) {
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
