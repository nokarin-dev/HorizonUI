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
package org.nokarin.horizonui.core.rpc;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.config.screen.ConfigScreen;
import org.nokarin.horizonui.core.gui.screens.TitleScreen;
import org.nokarin.horizonui.impl.DiscordStatus;

import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.IPCListener;
import com.jagrosh.discordipc.entities.*;
import com.jagrosh.discordipc.entities.pipe.PipeStatus;
import com.jagrosh.discordipc.exceptions.NoDiscordClientException;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

import com.google.gson.JsonObject;
import org.nokarin.horizonui.utils.McCompat;
import org.nokarin.horizonui.utils.TimeUtils;

public class DiscordRpc {
    // Constants
    private static final int MAX_CONNECTION_ATTEMPTS = 3;
    private static final int TICK_INTERVAL = 20;
    private static IPCClient ipcClient;
    private static DiscordStatus STATUS = DiscordStatus.Disconnected;
    private static User CURRENT_USER;
    private static String CURRENT_TITLE = "";
    private static volatile boolean connectThreadActive = false;
    private static int attemptsRemaining = 0;
    private static long startTimestamp;
    private static RichPresence currentPresence;

    public static String details = "In Menu";
    public static String worldName = "Singleplayer";
    public static String serverName = "";
    public static String currentState = "HorizonUI " + Constants.VERSION_ID;
    public static String currentDimension = "Overworld";

    public static String largeImageKey = "horizonui";
    public static String largeImageText = "HorizonUI";
    public static String smallImageKey = "minecraft";
    public static String smallImageText = "Minecraft " + Constants.MCVersion;

    // Auto-detection
    private static final Minecraft mc = Minecraft.getInstance();
    private static AutoDetector detector;
    private static int tickCounter = 0;

    // Lifecycle
    public void init() {
        Runtime.getRuntime().addShutdownHook(
                Constants.getThreadFactory().newThread(this::shutdown)
        );

        startTimestamp = System.currentTimeMillis() / 1_000L;
        detector = new AutoDetector();

        ipcClient = new IPCClient(
                Long.parseLong(Constants.CLIENT_ID),
                Config.getInstance().getDiscordAdvancedOptions().debugMode,
                Config.getInstance().getDiscordAdvancedOptions().verboseMode,
                true,
                Constants.CLIENT_ID
        );
        ipcClient.setListener(buildListener());

        STATUS = DiscordStatus.Disconnected;
        Constants.RPC_LOG.info(Constants.TRANSLATOR.translate("horizonui.rpc.init"));
    }

    public void tick() {
        if (ipcClient == null || STATUS == DiscordStatus.Closed) return;

        tickCounter++;
        if (tickCounter < TICK_INTERVAL) return;
        tickCounter = 0;

        if (Config.getInstance().getAutoDetectActivity()) {
            detector.detect();
        }

        updatePresence(buildRichPresence());
    }

    public void shutdown(final boolean allowReconnects) {
        if (isAvailable()) {
            try {
                ipcClient.sendRichPresence(null);
                ipcClient.close();
            } catch (Throwable e) {
                Constants.LOG.debugError(e);
            }

            currentPresence = null;
            STATUS = allowReconnects ? DiscordStatus.Disconnected : DiscordStatus.Closed;

            CURRENT_USER = null;
            CURRENT_TITLE = "";

            Constants.RPC_LOG.info(Constants.TRANSLATOR.translate("horizonui.rpc.close"));
        }
    }

    public void shutdown() {
        shutdown(false);
    }

    // Core update + connection logic
    private void updatePresence(RichPresence presence) {
        if (!isConnected() && isClosed() && !connectThreadActive) {
            Constants.getThreadFactory().newThread(() -> {
                attemptsRemaining = MAX_CONNECTION_ATTEMPTS;
                while (!isConnected() && attemptsRemaining > 0) {
                    attemptConnection();
                    attemptsRemaining--;
                }

                if (attemptsRemaining <= 0) {

                    STATUS = DiscordStatus.Closed;
                }
            }).start();
            connectThreadActive = true;
        }

        if (isConnected() && (!Objects.equals(presence, currentPresence))) {
            ipcClient.sendRichPresence(presence);
            currentPresence = presence;
        }
    }

    private static RichPresence buildRichPresence() {
        RichPresence.Builder builder = new RichPresence.Builder()
                .setDetails(sanitize(details, 128))
                .setState(sanitize(currentState, 128))
                .setActivityType(ActivityType.Playing)
                .setStatusDisplayType(StatusDisplayType.Name)
                .setStartTimestamp(startTimestamp);

        if (Config.getInstance().getDiscordDisplayOptions().showDimension) {
            builder.setLargeImage(
                    sanitize(largeImageKey, 256),
                    sanitize(largeImageText, 128),
                    "");
        } else {
            builder.setLargeImage("horizonui", "HorizonUI", "");
        }

        if (Config.getInstance().getDiscordDisplayOptions().showHead && mc.player != null) {
            String uuid = McCompat.gameProfileId(mc.getGameProfile()).toString();
            String headUrl = "https://api.mineatar.io/head/" + uuid + "?scale=3";
            builder.setSmallImage("", sanitize(McCompat.gameProfileName(mc.getGameProfile()), 128), headUrl);
        } else {
            builder.setSmallImage(
                    sanitize(smallImageKey, 256),
                    sanitize(smallImageText, 128),
                    "");
        }

        return builder.build();
    }

    private static String sanitize(String input, int maxBytes) {
        if (input == null || input.length() < 2) return "";
        try {
            byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
            if (bytes.length >= maxBytes) {
                input = new String(bytes, 0, maxBytes - 1, StandardCharsets.UTF_8).trim();
            }
        } catch (Exception ignored) {
        }
        return input.trim();
    }

    public boolean UPDATE_TIMESTAMP;
    private long lastStartTime;

    public void postInit() {
        lastStartTime = !UPDATE_TIMESTAMP && lastStartTime > 0 ?
                lastStartTime : TimeUtils.toEpochMilli();
    }

    private void attemptConnection() {
        try {
            final int attemptCount = (MAX_CONNECTION_ATTEMPTS - attemptsRemaining) + 1;
            Constants.LOG.info(Constants.TRANSLATOR.translate("horizonui.rpc.connect", attemptCount, MAX_CONNECTION_ATTEMPTS));
            ipcClient.connect();

            postInit();
            connectThreadActive = false;
        } catch (Exception ex) {
            if (ex.getClass() != NoDiscordClientException.class) {
                Constants.LOG.error(Constants.TRANSLATOR.translate("horizonui.rpc.error.connection", ex.getMessage()));
                Constants.LOG.printStackTrace(ex, "RPC:", Constants.TRANSLATOR.translate("horizonui.log.error.verbose"));

                STATUS = DiscordStatus.Closed;
                connectThreadActive = false;
            }
        }
    }

    // IPC Listener
    private static IPCListener buildListener() {
        return new IPCListener() {
            @Override
            public void onReady(IPCClient client) {
                STATUS = DiscordStatus.Connected;
                CURRENT_USER = client.getCurrentUser();
                Constants.RPC_LOG.info(
                        Constants.TRANSLATOR.translate("horizonui.rpc.loaded"),
                        CURRENT_USER != null ? CURRENT_USER.getName() : "unknown");
            }

            @Override
            public void onDisconnect(IPCClient client, Throwable t) {
                if (STATUS != DiscordStatus.Disconnected) {
                    STATUS = DiscordStatus.Disconnected;
                    currentPresence = null;
                    Constants.RPC_LOG.warn(
                            Constants.TRANSLATOR.translate("horizonui.rpc.error.ipc"),
                            t != null ? t.getMessage() : "unknown");
                }
            }

            @Override
            public void onClose(IPCClient client, JsonObject json) {
                if (STATUS != DiscordStatus.Closed) {
                    STATUS = DiscordStatus.Disconnected;
                    currentPresence = null;
                    Constants.RPC_LOG.warn("[RPC] Discord IPC connection closed.");
                }
            }

            @Override
            public void onPacketReceived(IPCClient client, Packet packet) {
                try {
                    final JsonObject data = packet.getJson();
                    if (data.has("cmd") &&
                            "SET_ACTIVITY".equals(data.getAsJsonPrimitive("cmd").getAsString())) {
                        final JsonObject inner = data.getAsJsonObject("data");
                        if (inner != null && inner.has("name")) {
                            CURRENT_TITLE = inner.getAsJsonPrimitive("name").getAsString();
                        }
                    }
                } catch (Throwable ex) {
                    Constants.LOG.debugError(ex);
                }
            }

            @Override
            public void onPacketSent(IPCClient client, Packet packet) {
            }

            @Override
            public void onActivityJoin(IPCClient client, String secret) {
            }

            @Override
            public void onActivitySpectate(IPCClient client, String secret) {
            }

            @Override
            public void onActivityJoinRequest(IPCClient client, String secret, User user) {
            }
        };
    }

    // Status helpers
    public static boolean isConnected() {
        return ipcClient != null && ipcClient.getStatus() == PipeStatus.CONNECTED;
    }

    public static boolean isClosed() {
        return STATUS != DiscordStatus.Closed;
    }

    public static boolean isAvailable() {
        return STATUS != DiscordStatus.Disconnected && isClosed();
    }

    // AutoDetector
    private static class AutoDetector {
        private int combatTicks = 0;
        private int miningTicks = 0;
        private int buildingTicks = 0;
        private long lastActivityChange = System.currentTimeMillis();
        private BlockPos lastPos = BlockPos.ZERO;
        private String lastActivity = "";

        public void detect() {
            try {
                if (mc.player == null || mc.level == null) {
                    currentState = "HorizonUI " + Constants.VERSION_ID;
                    worldName = "";
                    serverName = "";
                    largeImageKey = "horizonui";
                    largeImageText = "HorizonUI";

                    switch (mc.gui.screen()) {
                        case TitleScreen ignored -> details = "In Menu";
                        case OptionsScreen ignored -> details = "Configurating Minecraft";
                        case OptionsSubScreen ignored -> details = "Configurating Minecraft";
                        case JoinMultiplayerScreen ignored -> details = "Searching for servers";
                        case SelectWorldScreen ignored -> details = "Selecting world";
                        case RealmsScreen ignored -> details = "Searching realms server";
                        case Constants.ModScreenSupplier ignored -> details = "Configurating Mods";
                        case ConfigScreen ignored -> details = "Configurating HorizonUI";
                        case null -> {
                        }
                        default -> details = "Idle";
                    }
                    return;
                }

                details = worldName.equalsIgnoreCase("Multiplayer")
                        ? "Playing on " + serverName
                        : "Exploring " + currentDimension;

                updatePlayerInfo();
                updateWorldInfo();
                updateDimension();
                detectActivity();

            } catch (Exception ignored) {
            }
        }

        private void updatePlayerInfo() {
            Player player = mc.player;
            assert player != null;

            if ((Config.getInstance().getDiscordDisplayOptions().showHealth
                    || Config.getInstance().getDiscordDisplayOptions().showArmor
                    || Config.getInstance().getDiscordDisplayOptions().showLevel)
                    && Objects.requireNonNull(mc.gameMode).getPlayerMode() != GameType.CREATIVE
                    && mc.gameMode.getPlayerMode() != GameType.SPECTATOR) {

                String statsText = getStatsText(player);
                if (!currentState.equals(statsText)) currentState = statsText;
            } else if (!currentState.equals(lastActivity)) {
                currentState = lastActivity;
            }
        }

        private String getStatsText(Player player) {
            String text = lastActivity;

            if (Config.getInstance().getDiscordDisplayOptions().showHealth) {
                text += " | ❤ " + (int) player.getHealth() + "/" + (int) player.getMaxHealth();
            }
            if (Config.getInstance().getDiscordDisplayOptions().showArmor) {
                int armor = player.getArmorValue();
                if (armor > 0) text += " 🛡 " + armor;
            }
            if (Config.getInstance().getDiscordDisplayOptions().showLevel) {
                int level = player.experienceLevel;
                if (level > 0) text += " | Lv." + level;
            }
            return text;
        }

        private void updateWorldInfo() {
            if (mc.getCurrentServer() != null) {
                ServerData server = mc.getCurrentServer();
                worldName = "Multiplayer";

                if (Config.getInstance().getDiscordPrivacySettings().showServerName) {
                    serverName = server.name;
                    if (Config.getInstance().getDiscordPrivacySettings().showPlayerCount) {
                        int players = Objects.requireNonNull(mc.getConnection())
                                .getOnlinePlayers().size();
                        if (players > 1) serverName += " (" + players + " players)";
                    }
                } else {
                    serverName = "Private Server";
                }
            } else if (mc.getSingleplayerServer() != null) {
                worldName = Config.getInstance().getDiscordPrivacySettings().showWorldName
                        ? mc.getSingleplayerServer().getWorldData().getLevelName()
                        : "Singleplayer";
                serverName = "";
            }
        }

        private void updateDimension() {
            ClientLevel world = mc.level;
            assert world != null;

            Identifier dimId = world.dimension().identifier();
            String newDimension = "Overworld";
            String newImage = "overworld";

            if (dimId.getPath().contains("nether")) {
                newDimension = "The Nether";
                newImage = "nether";
            } else if (dimId.getPath().contains("end")) {
                newDimension = "The End";
                newImage = "the-end";
            }

            if (!currentDimension.equals(newDimension)) {
                currentDimension = newDimension;
                largeImageKey = newImage;
                largeImageText = "HorizonUI | " + newDimension;
            }
        }

        private void detectActivity() {
            Player player = mc.player;
            assert player != null;

            String activity = "Idle";

            // Combat detection
            if (player.getLastHurtByMob() != null || player.getLastHurtMob() != null) {
                combatTicks = 20;
            } else if (combatTicks > 0) {
                combatTicks--;
            }

            if (combatTicks > 0) {
                activity = "Fighting";
            } else if (player.isSleeping()) {
                activity = "Sleeping";
            } else if (mc.gui.screen() != null) {
                activity = detectScreenActivity();
            } else if (player.swinging) {
                String item = player.getMainHandItem().getItem().toString().toLowerCase();
                if (item.contains("pickaxe") || item.contains("shovel")) miningTicks = 10;
                else if (item.contains("axe") && !item.contains("pick")) activity = "Chopping Wood";
                else if (item.contains("sword")) combatTicks = 10;
                else if (item.contains("fishing")) activity = "Fishing";
                else if (item.contains("hoe") || item.contains("seeds")) activity = "Farming";
                else if (item.contains("block")) buildingTicks = 10;
            }

            if (miningTicks > 0) {
                activity = "Mining";
                miningTicks--;
            } else if (buildingTicks > 0) {
                activity = "Building";
                buildingTicks--;
            } else if (activity.equals("Idle")) {
                BlockPos pos = player.blockPosition();
                if (pos.distSqr(lastPos) > 4) {
                    activity = "Exploring";
                    lastPos = pos;
                } else if (Config.getInstance().getDiscordPrivacySettings().detectAfk
                        && System.currentTimeMillis() - lastActivityChange
                        > Config.getInstance().getDiscordPrivacySettings().afkTimeout * 1_000L) {
                    activity = "AFK";
                }
            }

            if (!activity.equals(lastActivity)) {
                lastActivity = activity;
                lastActivityChange = System.currentTimeMillis();
            }

            assert mc.gameMode != null;
            if (mc.gameMode.getPlayerMode() == GameType.CREATIVE
                    || mc.gameMode.getPlayerMode() == GameType.SPECTATOR) {
                currentState = activity;
            } else if (!currentState.startsWith(activity)) {
                updatePlayerInfo();
            }
        }

        private String detectScreenActivity() {
            assert mc.gui.screen() != null;
            String s = mc.gui.screen().getClass().getSimpleName().toLowerCase();

            if (s.contains("inventory")) return "Managing Inventory";
            else if (s.contains("crafting") || s.contains("workbench")) return "Crafting";
            else if (s.contains("enchant")) return "Enchanting";
            else if (s.contains("brew")) return "Brewing";
            else if (s.contains("furnace")) return "Smelting";
            else if (s.contains("chest")) return "Looting";
            else if (s.contains("merchant") || s.contains("trade")) return "Trading";
            else if (s.contains("anvil")) return "Repairing";
            else if (s.contains("beacon")) return "Configuring Beacon";
            else if (s.contains("book")) return "Reading";
            else if (mc.gui.screen().isPauseScreen()) return "Paused";
            else return "Idle";
        }
    }
}