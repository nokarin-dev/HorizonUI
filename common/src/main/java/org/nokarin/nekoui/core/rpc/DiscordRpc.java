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
package org.nokarin.nekoui.core.rpc;

import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.realms.RealmsScreen;
import org.nokarin.nekoui.impl.DiscordStatus;
import org.nokarin.nekoui.utils.GameUtils;
import org.nokarin.nekoui.core.Constants;

import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.IPCListener;
import com.jagrosh.discordipc.entities.User;
import com.jagrosh.discordipc.entities.ActivityType;
import com.jagrosh.discordipc.entities.DiscordBuild;
import com.jagrosh.discordipc.entities.RichPresence;
import com.jagrosh.discordipc.entities.pipe.PipeStatus;
import com.jagrosh.discordipc.exceptions.NoDiscordClientException;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

public class DiscordRpc {
    public IPCClient rpc;
    public RichPresence currentPresence;
    public DiscordStatus STATUS = DiscordStatus.Disconnected;
    public String CURRENT_TITLE = "";
    public User CURRENT_USER;

    // Cache for current game state to avoid unnecessary updates
    private boolean wasInWorld = false;
    private boolean wasMultiplayer = false;
    private String lastServerIP = null;
    private String lastGameState = "";
    private long lastPresenceUpdate = 0;
    private String lastDimensionKey = null;
    private static final long PRESENCE_UPDATE_COOLDOWN = 1000;
    private final long startTimestamp = System.currentTimeMillis() / 1000L;

    public void init(IPCListener listener) {
        try {
            rpc = new IPCClient(Long.parseLong(Constants.CLIENT_ID));
            rpc.setListener(listener);
            rpc.connect(DiscordBuild.ANY);

            STATUS = DiscordStatus.Connected;
            Constants.LOG.info(Constants.TRANSLATOR.translate("nekoui.rpc.connect"));

            updatePresence();
        } catch (NoDiscordClientException ex) {
            Constants.LOG.error(Constants.TRANSLATOR.translate("nekoui.rpc.error.client"));
            STATUS = DiscordStatus.Closed;
        } catch (Exception e) {
            Constants.LOG.error(Constants.TRANSLATOR.translate("nekoui.rpc.error.connection"));
            Constants.LOG.printStackTrace(e, "RPC:", "Please enable verbose mode to view more details.");
            STATUS = DiscordStatus.Closed;
        }
    }

    public void updatePresence() {
        if (rpc == null || rpc.getStatus() != PipeStatus.CONNECTED) {
            Constants.LOG.warn(Constants.TRANSLATOR.translate("nekoui.rpc.error.update"));
            return;
        }

        try {
            long currentTime = System.currentTimeMillis();
            String currentGameState = getCurrentGameState();
            String smallImageKey = getSmallImageKey();

            // Only update if state changed or enough time has passed
            if (currentGameState.equals(lastGameState) &&
                    (currentTime - lastPresenceUpdate) < PRESENCE_UPDATE_COOLDOWN) {
                return;
            }

            // Checking current activity
            String currentActivity;
            if (smallImageKey.equals("minecraft")) {
                currentActivity = GameUtils.getUsername();
            } else currentActivity = smallImageKey;

            String details = "NekoUI " + Constants.VERSION_ID;

            currentPresence = new RichPresence.Builder()
                    .setState(currentGameState)
                    .setDetails(details)
                    .setActivityType(ActivityType.Playing)
                    .setStartTimestamp(startTimestamp)
                    .setLargeImage("nekoui", "NekoUI")
                    .setSmallImage(smallImageKey.toLowerCase(), currentActivity)
                    .build();

            rpc.sendRichPresence(currentPresence);
            CURRENT_TITLE = details;
            lastGameState = currentGameState;
            lastPresenceUpdate = currentTime;
        } catch (Exception e) {
            Constants.LOG.warn(Constants.TRANSLATOR.translate("nekoui.rpc.error.update") + " " + e.getMessage());
        }
    }

    private String getCurrentGameState() {
        Minecraft mc = GameUtils.getMinecraft();

        if (mc.level == null) {
            if (mc.screen != null) {
                switch (mc.screen) {
                    case RealmsScreen realmsScreen -> {
                        return "Selecting Realms";
                    }
                    case SelectWorldScreen selectWorldScreen -> {
                        return "Selecting World";
                    }
                    case JoinMultiplayerScreen joinMultiplayerScreen -> {
                        return "Selecting Server";
                    }
                    default -> {
                        return "In Menu";
                    }
                }
            }
        }

        String dim = getDimensionName();

        if (mc.hasSingleplayerServer() && mc.getSingleplayerServer() != null) {
            // Single player world
            return "Playing Singleplayer in " + dim;
        } else if (mc.getCurrentServer() != null) {
            // Multiplayer server
            ServerData serverData = mc.getCurrentServer();
            return "Playing on " + serverData.name + " (" + dim + ")";
        }

        return "Playing Minecraft " + Constants.MCVersion;
    }

    private String getDimensionName() {
        Minecraft mc = GameUtils.getMinecraft();
        if (mc.level == null) return null;

        String dimensionKey = mc.level.dimension().location().toString();
        return switch (dimensionKey) {
            case "minecraft:overworld" -> "Overworld";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "The End";
            default -> {
                String[] parts = dimensionKey.split(":");
                yield parts.length == 2 ? parts[1].replace('_', ' ') : "Unknown";
            }
        };
    }

    private String getSmallImageKey() {
        Minecraft mc = GameUtils.getMinecraft();
        if (mc.level == null) {
            return "minecraft"; // Default image key for menu
        }

        // Check the dimension the player is in
        String dimensionKey = mc.level.dimension().location().toString();
        return switch (dimensionKey) {
            case "minecraft:overworld" -> "Overworld";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "The-End";
            default -> "minecraft";
        };
    }

    private String getWorldName() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null && mc.hasSingleplayerServer()) {
                if (mc.getSingleplayerServer() != null) {
                    String worldName = mc.getSingleplayerServer().getWorldData().getLevelName();
                    if (!worldName.trim().isEmpty()) {
                        return worldName;
                    }
                }
            }
        } catch (Exception e) {
            Constants.LOG.warn("Failed to get world name: {}", e.getMessage());
        }
        return null;
    }

    public void tick() {
        if (!isConnected()) return;

        Minecraft mc = GameUtils.getMinecraft();
        boolean isInWorld = mc.level != null;
        boolean isMultiplayer = mc.getCurrentServer() != null;
        String currentServerIP = isMultiplayer ? mc.getCurrentServer().ip : null;
        String currentDimensionKey = null;

        boolean shouldUpdate = false;

        if (wasInWorld != isInWorld) {
            shouldUpdate = true;
            wasInWorld = isInWorld;
        }

        if (isMultiplayer && (lastServerIP == null || !lastServerIP.equals(currentServerIP))) {
            shouldUpdate = true;
            lastServerIP = currentServerIP;
        }

        if (!isMultiplayer && wasMultiplayer) {
            shouldUpdate = true;
            lastServerIP = null;
        }

        if (wasMultiplayer != isMultiplayer) {
            wasMultiplayer = isMultiplayer;
        }

        if (mc.level != null) {
            currentDimensionKey = mc.level.dimension().location().toString();
        }

        if (lastDimensionKey == null || !lastDimensionKey.equals(currentDimensionKey)) {
            lastDimensionKey = currentDimensionKey;
            updatePresence();
        }

        if (shouldUpdate) {
            updatePresence();
        }
    }

    public void shutDown() {
        if (rpc != null) {
            try {
                rpc.close();
            } catch (Exception ignored) { }
        }

        STATUS = DiscordStatus.Closed;
        CURRENT_TITLE = "";
        CURRENT_USER = null;
        lastGameState = "";

        Constants.LOG.info(Constants.TRANSLATOR.translate("nekoui.rpc.close"));
    }

    public boolean isConnected() {
        return rpc != null && rpc.getStatus() == PipeStatus.CONNECTED;
    }
}
