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
 * <p>
 * 2. Grant of License:
 *    The Author grants You a personal, non-transferable, non-exclusive, revocable, limited license to use the Project strictly in accordance with the terms of this Agreement. You may use the Project for personal, non-commercial purposes only.
 * <p>
 * 3. Restrictions:
 *    You are explicitly restricted from all of the following:
 *    a. Selling, leasing, renting, licensing, sublicensing, distributing, or otherwise commercializing the Project or any derivative works thereof;
 *    b. Modifying, merging, adapting, translating, making derivative works of, or reverse engineering the Project;
 *    c. Removing, altering, or obscuring any proprietary notices (including copyright or trademark notices) of the Author;
 *    d. Using the Project in any manner that could damage, disable, overburden, or impair the Project or interfere with any other party's use and enjoyment of the Project;
 *    e. Storing, archiving, or keeping copies of the Project, in part or in whole, beyond personal, non-commercial use as outlined above;
 *    f. Re-publishing, uploading, or making the Project available to the public in any form without following the Attribution and Sharing Guidelines (see Section 13).
 * <p>
 * 4. Non-Commercial Use:
 *    The Project is provided for non-commercial use only. You are not allowed to use the Project, or any part thereof, for any commercial purpose or for any financial gain, except as permitted in Section 13.
 * <p>
 * 5. No Affiliation:
 *    The Project is not affiliated, associated, authorized, endorsed by, or in any way officially connected with Nexon, NAT GAMES, Yostar, or any of their subsidiaries or affiliates. The names Nexon, NAT GAMES, Yostar, as well as related names, marks, emblems, and images, are registered trademarks of their respective owners.
 * <p>
 * 6. Ownership:
 *    The Author retains all rights, title, and interest in and to the Project, including all intellectual property rights therein. This Agreement does not convey to You any rights of ownership in or related to the Project, but only a limited right of use as expressly set forth herein.
 * <p>
 * 7. Termination:
 *    This Agreement is effective until terminated. Your rights under this Agreement will terminate automatically without notice from the Author if You fail to comply with any term(s) of this Agreement. Upon termination, You must cease all use of the Project and destroy all copies, full or partial, of the Project.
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

import static org.nokarin.nekoui.core.Constants.CLIENT_ID;

import com.jagrosh.discordipc.entities.ActivityType;
import org.nokarin.nekoui.impl.DiscordStatus;
import org.nokarin.nekoui.core.Constants;

import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.IPCListener;
import com.jagrosh.discordipc.entities.User;
import com.jagrosh.discordipc.entities.DiscordBuild;
import com.jagrosh.discordipc.entities.RichPresence;
import com.jagrosh.discordipc.entities.pipe.PipeStatus;
import com.jagrosh.discordipc.exceptions.NoDiscordClientException;
import org.nokarin.nekoui.utils.GameUtils;

public class DiscordRpc {
    public IPCClient rpc;
    public RichPresence currentPresence;
    public DiscordStatus STATUS = DiscordStatus.Disconnected;
    public String CURRENT_TITLE = "";
    public User CURRENT_USER;

    public void init(IPCListener listener) {
        try {
            rpc = new IPCClient(Long.parseLong(CLIENT_ID));
            rpc.setListener(listener);
            rpc.connect(DiscordBuild.ANY);

            STATUS = DiscordStatus.Connected;
            Constants.LOG.info("NekoUI > Discord RPC connected.");

            setupPresence("Playing on Minecraft " + Constants.MCVersion, "NekoUI " + Constants.VERSION_ID + "-" + Constants.VERSION_TYPE + "+mc" + Constants.SUPPORT_MINECRAFT_VERSION);
        } catch (NoDiscordClientException ex) {
            Constants.LOG.error("NekoUI > No Discord client detected.");
            STATUS = DiscordStatus.Closed;
        } catch (Exception e) {
            Constants.LOG.error("NekoUI > Failed to connect to Discord RPC.");
            Constants.LOG.printStackTrace(e, "Messages:", "Please enable verbose mode to view more details.");
            STATUS = DiscordStatus.Closed;
        }
    }

    public void setupPresence(String state, String details) {
        if (rpc != null && rpc.getStatus() == PipeStatus.CONNECTED) {
            RichPresence.Builder builder = new RichPresence.Builder()
                    .setState(state)
                    .setDetails(details)
                    .setActivityType(ActivityType.Playing)
                    .setStartTimestamp(System.currentTimeMillis() / 1000L)
                    .setLargeImage("nekoui", Constants.MOD_NAME)
                    .setSmallImage("steve-face", GameUtils.getUsername());

            currentPresence = builder.build();
            rpc.sendRichPresence(currentPresence);
            CURRENT_TITLE = details;

            Constants.LOG.info("NekoUI > Presence sent to Discord.");
        } else {
            Constants.LOG.warn("NekoUI > Cannot send presence, not connected to Discord.");
        }
    }

    public void shutDown() {
        if (rpc != null) {
            try {
                rpc.close();
            } catch (Exception ignored) {}
        }

        STATUS = DiscordStatus.Closed;
        CURRENT_TITLE = "";
        CURRENT_USER = null;

        Constants.LOG.info("NekoUI > Discord RPC shut down.");
    }

    public boolean isConnected() {
        return rpc != null && rpc.getStatus() == PipeStatus.CONNECTED;
    }
}
