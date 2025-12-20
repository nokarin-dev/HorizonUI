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
package org.nokarin.nekoui.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import org.nokarin.nekoui.core.Constants;

public class WindowTitleManager {
    private static final String BASE_TITLE = Constants.MOD_NAME;
    private static String currentTitle = BASE_TITLE;
    private static String lastKnownWorld = "";
    private static boolean isMultiplayer = false;

    // Update window title based on current screen
    public static void updateTitle(Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        String newTitle = BASE_TITLE;

        if (screen == null) {
            // In-game
            if (mc.level != null) {
                newTitle = getInGameTitle(mc);
            }
        } else {
            // In menu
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

        // Check if multiplayer
        boolean isCurrentlyMultiplayer = !mc.isLocalServer();

        if (isCurrentlyMultiplayer) {
            // Multiplayer
            String serverName = getServerName(mc);
            return BASE_TITLE + " - Multiplayer" + (serverName.isEmpty() ? "" : " (" + serverName + ")");
        } else {
            // Singleplayer
            String worldName = getWorldName(mc);
            return BASE_TITLE + " - Singleplayer" + (worldName.isEmpty() ? "" : " (" + worldName + ")");
        }
    }

    private static String getScreenTitle(Screen screen) {
        // Main menu
        if (screen instanceof TitleScreen) {
            return BASE_TITLE + " - Main Menu";
        }

        // World selection
        if (screen instanceof SelectWorldScreen) {
            return BASE_TITLE + " - Select World";
        }

        // Multiplayer
        if (screen instanceof JoinMultiplayerScreen) {
            return BASE_TITLE + " - Multiplayer";
        }

        // Options/Settings
        if (screen instanceof OptionsScreen) {
            return BASE_TITLE + " - Options";
        }

        // Inventory screens
        if (screen instanceof InventoryScreen) {
            return BASE_TITLE + " - Inventory";
        }

        if (screen instanceof CreativeModeInventoryScreen) {
            return BASE_TITLE + " - Creative Inventory";
        }

        // Container screens
        if (screen instanceof AbstractContainerScreen<?>) {
            String containerTitle = getContainerTitle((AbstractContainerScreen<?>) screen);
            return BASE_TITLE + " - " + containerTitle;
        }

        // Pause menu
        if (screen instanceof PauseScreen) {
            return BASE_TITLE + " - Paused";
        }

        // Death screen
        if (screen instanceof DeathScreen) {
            return BASE_TITLE + " - You Died!";
        }

        // Loading screen
        if (screen instanceof LevelLoadingScreen || screen instanceof ReceivingLevelScreen) {
            return BASE_TITLE + " - Loading...";
        }

        // Generic screen
        if (!screen.getTitle().getString().isEmpty()) {
            String screenTitle = screen.getTitle().getString();
            // Avoid duplicating "NekoUI" if already in title
            if (screenTitle.contains("NekoUI")) {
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
            // Try to get level name from level data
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
            // Fallback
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

    // Get current title
    public static String getCurrentTitle() {
        return currentTitle;
    }

    // Get base title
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
