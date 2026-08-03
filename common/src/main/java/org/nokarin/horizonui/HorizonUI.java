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
package org.nokarin.horizonui;

import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.update.UpdateService;
import org.nokarin.horizonui.core.rpc.DiscordRpc;
import org.nokarin.horizonui.utils.GameUtils;
import org.nokarin.horizonui.utils.ModUtils;
import org.nokarin.horizonui.utils.OSUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.world.entity.player.Player;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

@SuppressFBWarnings("MS_CANNOT_BE_FINAL")
public final class HorizonUI {
    private static boolean initialized = false;
    private static Runnable initCallback;

    public static final DiscordRpc DISCORD_RPC = new DiscordRpc();
    public static boolean isDataLoaded = false;
    public static Minecraft instance;
    public static User session;
    public static Player player;
    public static String username;
    public static String uuid;

    public static final UpdateService UPDATER = new UpdateService();

    public HorizonUI(final Runnable callback) {
        initCallback = callback;
        scheduleTick();
    }

    public HorizonUI() {
        this(null);
    }

    public static void init() {
        UPDATER.checkAsync(
                Constants.FULL_VERSION,
                Constants.MCVersion,
                Minecraft.getInstance().gameDirectory.getAbsoluteFile()
        );

        if (Constants.isDebugging()) {
            Constants.LOG.setDebugMode(true);
        }

        Constants.LOG.debugWarn("You are running in a debugging environment, some features may not function properly!");
        Constants.LOG.debugInfo("Detected OS: %1$s (Architecture: %2$s, Is 64-Bit: %3$s)", OSUtils.OS_NAME, OSUtils.OS_ARCH, OSUtils.IS_64_BIT);

        if (initCallback != null) {
            initCallback.run();
        }

        isDataLoaded = true;

        DISCORD_RPC.init();
        Config.getInstance();
        initialized = true;
    }

    private void scheduleTick() {
        Constants.scheduleTickEvent(Constants.MOD_NAME, this::clientTick, 0 ,50);
    }

    private void clientTick() {
        if (!Constants.IS_GAME_CLOSING) {
            instance = ModUtils.getMinecraft();
            if(initialized || instance != null) {
                session = GameUtils.getSession(instance);
                if (initialized) {
                    player = GameUtils.getPlayer();

                    username = GameUtils.getUsername();
                    uuid = GameUtils.getUuid();

                    DISCORD_RPC.tick();
                } else if (session != null) {
                    init();
                }
            }
        }
    }
}
