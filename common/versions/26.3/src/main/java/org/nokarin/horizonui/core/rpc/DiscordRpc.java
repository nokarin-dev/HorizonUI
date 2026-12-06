/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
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

    private static final Minecraft mc = Minecraft.getInstance();
    private static AutoDetector detector;
    private static int tickCounter = 0;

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

    public static boolean isConnected() {
        return ipcClient != null && ipcClient.getStatus() == PipeStatus.CONNECTED;
    }

    public static boolean isClosed() {
        return STATUS != DiscordStatus.Closed;
    }

    public static boolean isAvailable() {
        return STATUS != DiscordStatus.Disconnected && isClosed();
    }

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
            } else if (player.isSwinging()) {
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