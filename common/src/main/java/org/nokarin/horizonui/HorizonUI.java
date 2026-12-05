/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui;

import org.nokarin.horizonui.core.config.Config;
import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.update.UpdateBootstrap;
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

    public HorizonUI(final Runnable callback) {
        initCallback = callback;
        scheduleTick();
    }

    public HorizonUI() {
        this(null);
    }

    public static void init() {
        UpdateBootstrap.checkAsync(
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
