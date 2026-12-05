/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.utils;

import org.nokarin.horizonui.core.Constants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ClientLevel;

public class WindowTitleManager {
    private static final String BASE_TITLE = Constants.MOD_NAME;
    private static String currentTitle = BASE_TITLE;
    private static String lastKnownWorld = "";
    private static boolean isMultiplayer = false;

    public static void updateTitle(Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        String newTitle = BASE_TITLE;

        if (screen == null) {
            if (mc.level != null) {
                newTitle = getInGameTitle(mc);
            }
        } else {
            newTitle = getScreenTitle(screen);
        }

        setTitle(newTitle);
    }

    /**
     * Update title when in-game (called from tick)
     */
    public static void updateInGameTitle() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.screen == null) {
            String newTitle = getInGameTitle(mc);
            setTitle(newTitle);
        }
    }

    /**
     * Force update title
     */
    public static void forceUpdate() {
        Minecraft mc = Minecraft.getInstance();
        updateTitle(mc.screen);
    }

    /**
     * Reset to base title
     */
    public static void reset() {
        setTitle(BASE_TITLE);
    }

    private static String getInGameTitle(Minecraft mc) {
        ClientLevel level = mc.level;

        if (level == null) {
            return BASE_TITLE;
        }

        boolean isCurrentlyMultiplayer = !mc.isLocalServer();

        if (isCurrentlyMultiplayer) {
            String serverName = getServerName(mc);
            return BASE_TITLE + " - Multiplayer" + (serverName.isEmpty() ? "" : " (" + serverName + ")");
        } else {
            String worldName = getWorldName(mc);
            return BASE_TITLE + " - Singleplayer" + (worldName.isEmpty() ? "" : " (" + worldName + ")");
        }
    }

    private static String getScreenTitle(Screen screen) {
        if (screen instanceof TitleScreen) {
            return BASE_TITLE + " - Main Menu";
        }

        if (screen instanceof SelectWorldScreen) {
            return BASE_TITLE + " - Select World";
        }

        if (screen instanceof JoinMultiplayerScreen) {
            return BASE_TITLE + " - Multiplayer";
        }

        if (screen instanceof OptionsScreen) {
            return BASE_TITLE + " - Options";
        }

        if (screen instanceof InventoryScreen) {
            return BASE_TITLE + " - Inventory";
        }

        if (screen instanceof CreativeModeInventoryScreen) {
            return BASE_TITLE + " - Creative Inventory";
        }

        if (screen instanceof AbstractContainerScreen<?>) {
            String containerTitle = getContainerTitle((AbstractContainerScreen<?>) screen);
            return BASE_TITLE + " - " + containerTitle;
        }

        if (screen instanceof PauseScreen) {
            return BASE_TITLE + " - Paused";
        }

        if (screen instanceof DeathScreen) {
            return BASE_TITLE + " - You Died!";
        }

        if (screen instanceof LevelLoadingScreen || screen instanceof ReceivingLevelScreen) {
            return BASE_TITLE + " - Loading...";
        }

        if (!screen.getTitle().getString().isEmpty()) {
            String screenTitle = screen.getTitle().getString();
            if (screenTitle.contains("HorizonUI")) {
                return screenTitle;
            }
            return BASE_TITLE + " - " + screenTitle;
        }

        return BASE_TITLE;
    }

    private static String getContainerTitle(AbstractContainerScreen<?> screen) {
        return screen.getTitle().getString();
    }

    private static String getWorldName(Minecraft mc) {
        try {
            assert mc.getSingleplayerServer() != null;

            String levelName = mc.getSingleplayerServer().getWorldData().getLevelName();
            if (!levelName.isEmpty()) {
                lastKnownWorld = levelName;
                return levelName;
            }
        } catch (Exception e) {
            // Fallback to last known
        }

        return lastKnownWorld;
    }

    private static String getServerName(Minecraft mc) {
        try {
            if (mc.getCurrentServer() != null) {
                String name = mc.getCurrentServer().name;
                if (!name.isEmpty()) {
                    return name;
                }

                // Fallback to IP
                String ip = mc.getCurrentServer().ip;
                if (!ip.isEmpty()) {
                    return ip;
                }
            }
        } catch (Exception e) {
        }

        return "";
    }

    private static void setTitle(String title) {
        if (title != null && !title.equals(currentTitle)) {
            currentTitle = title;
            Minecraft mc = Minecraft.getInstance();
            mc.getWindow().setTitle(title);
        }
    }

    public static String getCurrentTitle() {
        return currentTitle;
    }

    public static String getBaseTitle() {
        return BASE_TITLE;
    }

    public static boolean isIsMultiplayer() {
        return isMultiplayer;
    }

    public static void setIsMultiplayer(boolean isMultiplayer) {
        WindowTitleManager.isMultiplayer = isMultiplayer;
    }
}
