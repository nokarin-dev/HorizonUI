package org.nokarin.nekoui.core.rpc;

import org.nokarin.nekoui.core.config.screen.ConfigScreen;
import org.nokarin.nekoui.core.gui.screens.TitleScreen;
import org.nokarin.nekoui.core.Constants;
import org.nokarin.nekoui.core.config.Config;

import de.jcm.discordgamesdk.LogLevel;
import de.jcm.discordgamesdk.activity.ActivityType;
import de.jcm.discordgamesdk.Core;
import de.jcm.discordgamesdk.CreateParams;
import de.jcm.discordgamesdk.activity.Activity;

import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.world.level.GameType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DiscordRpc {
    private static Core core;
    private static final Activity activity = new Activity();

    private static ScheduledExecutorService executor;
    private static boolean running = false;

    public static String details = "";
    public static String worldName = "Singleplayer";
    public static String serverName = "";
    public static String currentState = "";
    public static String currentDimension = "Overworld";

    public static String largeImageKey = "nekoui";
    public static String largeImageText = "NekoUI";
    public static String smallImageKey = "minecraft";
    public static String smallImageText = "Minecraft " + Constants.MCVersion;

    // Auto-detection
    private static final Minecraft mc = Minecraft.getInstance();
    private static AutoDetector detector;

    // Activity tracking
    private static long lastActivityChange = System.currentTimeMillis();
    private static BlockPos lastPos = BlockPos.ZERO;
    private static String lastActivity = "";

    public static void init() {
        try {
            final CreateParams params = new CreateParams();
            params.setClientID(Constants.CLIENT_ID);
            params.setFlags(CreateParams.Flags.NO_REQUIRE_DISCORD);

            core = new Core(params);
            // Set logging level to warm prevent log spamming
            core.setLogHook(LogLevel.WARN, (level, message) -> {
                String color = switch (level) {
                    case ERROR -> "\u001B[31m"; // Red
                    case WARN -> "\u001B[33m"; // Yellow
                    case INFO -> "\u001B[32m"; // Green
                    default -> "\u001B[90m"; // Gray
                };

                String reset = "\u001B[0m";
                Constants.RPC_LOG.info(color + "DiscordSDK [" + level + "] " + message + reset);
            });

            activity.timestamps().setStart(Instant.now());

            // Create thread pool
            executor = Executors.newScheduledThreadPool(2, r -> {
                Thread t = new Thread(r, "Discord-RPC-" + r.hashCode());
                t.setDaemon(true);
                return t;
            });

            // Initialize detector
            detector = new AutoDetector();

            running = true;

            // Schedule Discord callbacks
            executor.scheduleAtFixedRate(() -> {
                if (running && core != null) {
                    core.runCallbacks();
                }
            }, 0, Config.getInstance().getDiscordUpdateInterval(), TimeUnit.MILLISECONDS);

            // Schedule auto-detection
            executor.scheduleAtFixedRate(() -> {
                if (running && Config.getInstance().getAutoDetectActivity()) {
                    detector.detect();
                    updateActivity();
                }
            }, 0, Config.getInstance().getAutoDetectionInterval(), TimeUnit.MILLISECONDS);

            // Initial update
            updateActivity();

            Constants.RPC_LOG.info("Automatic Discord RPC initialized");
        } catch (Exception e) {
            Constants.RPC_LOG.printStackTrace(e, "NekoUI Error: ", "RPC");
        }
    }

    public static void shutdown() {
        try {
            running = false;

            if (executor != null) {
                executor.shutdown();
                executor.awaitTermination(5, TimeUnit.SECONDS);
            }

            if (core != null) {
                core.activityManager().clearActivity();
                core.close();
            }
        } catch (Exception e) {
            Constants.RPC_LOG.printStackTrace(e, "NekoUI Error:", "RPC");
        }
    }

    // Keep for compatibility
    public static void updatePresence(String state, String dimension, String world, String server) {
        currentState = state;
        currentDimension = dimension;
        worldName = world;
        serverName = server;
        updateActivity();
    }

    private static void updateActivity() {
        if (core == null) return;

        try {
            activity.setType(ActivityType.PLAYING);
            activity.setInstance(true);
            activity.setDetails(details);
            activity.setState(currentState);

            // Update images
            updateImages();

            core.activityManager().updateActivity(activity);

        } catch (Exception ignored) { }
    }

    private static void updateImages() {
        // Large image - dimension based
        if (Config.getInstance().getDiscordDisplayOptions().showDimension) {
            activity.assets().setLargeImage(largeImageKey);
            activity.assets().setLargeText(largeImageText);
        } else {
            activity.assets().setLargeImage("nekoui");
            activity.assets().setLargeText("NekoUI");
        }

        // Small image - player head
        if (Config.getInstance().getDiscordDisplayOptions().showHead) {
            assert mc.player != null;

            String playerUUID = mc.getGameProfile().getId().toString();
            String headUrl = "https://api.mineatar.io/head/" + playerUUID + "?scale=3";
            activity.assets().setSmallImage(headUrl);
            activity.assets().setSmallText(mc.getGameProfile().getName());
        } else {
            activity.assets().setSmallImage(smallImageKey);
            activity.assets().setSmallText(smallImageText);
        }
    }

    // Auto-detection inner class
    private static class AutoDetector {
        private int combatTicks = 0;
        private int miningTicks = 0;
        private int buildingTicks = 0;

        public void detect() {
            try {
                if (mc.player == null || mc.level == null) {
                    currentState = "NekoUI " + Constants.VERSION_ID;
                    worldName = "";
                    serverName = "";
                    largeImageKey = "nekoui";
                    largeImageText = "NekoUI";

                    switch(mc.screen) {
                        case TitleScreen titleScreen -> details = "In Menu";
                        case OptionsScreen optionsScreen -> details = "Configurating Minecraft";
                        case OptionsSubScreen optionsScreen -> details = "Configurating Minecraft";
                        case JoinMultiplayerScreen joinMultiplayerScreen -> details = "Searching for servers";
                        case SelectWorldScreen selectWorldScreen -> details = "Selecting world";
                        case RealmsScreen realmsScreen -> details = "Searching realms server";
                        case Constants.ModScreenSupplier modScreenSupplier -> details = "Configurating Mods";
                        case ConfigScreen configScreen -> details = "Configurating NekoUI";
                        case null -> {}
                        default -> details = "Idle";
                    }

                    return;
                } else {
                    details = worldName.equalsIgnoreCase("Multiplayer")
                            ? "Playing on " + serverName
                            : "Exploring " + currentDimension;
                }

                // Update player info
                updatePlayerInfo();

                // Update world info
                updateWorldInfo();

                // Update dimension
                updateDimension();

                // Detect activity
                detectActivity();

            } catch (Exception ignored) { }
        }

        private void updatePlayerInfo() {
            Player player = mc.player;
            assert player != null;

            // Update health and stats
            if ((Config.getInstance().getDiscordDisplayOptions().showHealth || Config.getInstance().getDiscordDisplayOptions().showArmor || Config.getInstance().getDiscordDisplayOptions().showLevel) &&
                    Objects.requireNonNull(mc.gameMode).getPlayerMode() != GameType.CREATIVE &&
                    mc.gameMode.getPlayerMode() != GameType.SPECTATOR) {
                String statsText = getStatsText(player);

                if (!currentState.equals(statsText)) {
                    currentState = statsText;
                }
            } else if (!currentState.equals(lastActivity)) {
                currentState = lastActivity;
            }
        }

        private String getStatsText(Player player) {
            String statsText = lastActivity;

            if (Config.getInstance().getDiscordDisplayOptions().showHealth) {
                int health = (int) player.getHealth();
                int maxHealth = (int) player.getMaxHealth();
                statsText += " | ❤ " + health + "/" + maxHealth;
            }

            if (Config.getInstance().getDiscordDisplayOptions().showArmor) {
                int armor = player.getArmorValue();
                if (armor > 0) statsText += " 🛡 " + armor;
            }

            if (Config.getInstance().getDiscordDisplayOptions().showLevel) {
                int level = player.experienceLevel;
                if (level > 0) statsText += " | Lv." + level;
            }
            return statsText;
        }

        private void updateWorldInfo() {
            if (mc.getCurrentServer() != null) {
                ServerData server = mc.getCurrentServer();
                worldName = "Multiplayer";

                if (Config.getInstance().getDiscordPrivacySettings().showServerName) {
                    serverName = server.name;

                    // Add player count
                    if (Config.getInstance().getDiscordPrivacySettings().showPlayerCount) {
                        int players = Objects.requireNonNull(mc.getConnection()).getOnlinePlayers().size();
                        if (players > 1) {
                            serverName += " (" + players + " players)";
                        }
                    }
                } else {
                    serverName = "Private Server";
                }
            } else if (mc.getSingleplayerServer() != null) {
                if (Config.getInstance().getDiscordPrivacySettings().showWorldName) {
                    worldName = mc.getSingleplayerServer().getWorldData().getLevelName();
                } else {
                    worldName = "Singleplayer";
                }
                serverName = "";
            }
        }

        private void updateDimension() {
            ClientLevel world = mc.level;
            assert world != null;
            ResourceLocation dimId = world.dimension().location();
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
                largeImageText = "NekoUI | " + newDimension;
            }
        }

        private void detectActivity() {
            Player player = mc.player;
            assert player != null;

            String detectedActivity = "Idle";

            // Combat detection
            if (player.getLastHurtByMob() != null || player.getLastHurtMob() != null) {
                combatTicks = 20;
            } else if (combatTicks > 0) {
                combatTicks--;
            }

            if (combatTicks > 0) {
                detectedActivity = "Fighting";
            } else if (player.isSleeping()) {
                detectedActivity = "Sleeping";
            } else if (mc.screen != null) {
                detectedActivity = detectScreenActivity();
            } else if (player.swinging) {
                ItemStack item = player.getMainHandItem();
                String itemName = item.getItem().toString().toLowerCase();

                if (itemName.contains("pickaxe") || itemName.contains("shovel")) {
                    miningTicks = 10;
                } else if (itemName.contains("axe") && !itemName.contains("pick")) {
                    detectedActivity = "Chopping Wood";
                } else if (itemName.contains("sword")) {
                    combatTicks = 10;
                } else if (itemName.contains("fishing")) {
                    detectedActivity = "Fishing";
                } else if (itemName.contains("hoe") || itemName.contains("seeds")) {
                    detectedActivity = "Farming";
                } else if (itemName.contains("block")) {
                    buildingTicks = 10;
                }
            }

            // Check ongoing activities
            if (miningTicks > 0) {
                detectedActivity = "Mining";
                miningTicks--;
            } else if (buildingTicks > 0) {
                detectedActivity = "Building";
                buildingTicks--;
            } else if (detectedActivity.equals("Idle")) {
                // Movement detection
                BlockPos currentPos = player.blockPosition();
                double distance = currentPos.distSqr(lastPos);

                if (distance > 4) {
                    detectedActivity = "Exploring";
                    lastPos = currentPos;
                } else if (Config.getInstance().getDiscordPrivacySettings().detectAfk &&
                        System.currentTimeMillis() - lastActivityChange > Config.getInstance().getDiscordPrivacySettings().afkTimeout * 1000L) {
                    detectedActivity = "AFK";
                }
            }

            if (!detectedActivity.equals(lastActivity)) {
                lastActivity = detectedActivity;
                lastActivityChange = System.currentTimeMillis();
            }

            // Update state with activity
            assert mc.gameMode != null;

            if (mc.gameMode.getPlayerMode() == GameType.CREATIVE ||
                    mc.gameMode.getPlayerMode() == GameType.SPECTATOR) {
                // No stats in creative/spectator
                currentState = detectedActivity;
            } else {
                if (!currentState.startsWith(detectedActivity)) {
                    updatePlayerInfo();
                }
            }
        }

        private String detectScreenActivity() {
            assert mc.screen != null;
            String screenClass = mc.screen.getClass().getSimpleName().toLowerCase();

            if (screenClass.contains("inventory")) {
                return "Managing Inventory";
            } else if (screenClass.contains("crafting") || screenClass.contains("workbench")) {
                return "Crafting";
            } else if (screenClass.contains("enchant")) {
                return "Enchanting";
            } else if (screenClass.contains("brew")) {
                return "Brewing";
            } else if (screenClass.contains("furnace")) {
                return "Smelting";
            } else if (screenClass.contains("chest")) {
                return "Looting";
            } else if (screenClass.contains("merchant") || screenClass.contains("trade")) {
                return "Trading";
            } else if (screenClass.contains("anvil")) {
                return "Repairing";
            } else if (screenClass.contains("beacon")) {
                return "Configuring Beacon";
            } else if (screenClass.contains("book")) {
                return "Reading";
            } else if (mc.screen.isPauseScreen()) {
                return "Paused";
            } else {
                return "Idle";
            }
        }
    }
}
