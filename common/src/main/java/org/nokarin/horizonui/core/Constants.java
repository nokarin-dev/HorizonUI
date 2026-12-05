/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.core;

import org.nokarin.horizonui.logging.ApacheLogger;
import org.nokarin.horizonui.logging.LoggingImpl;
import org.nokarin.horizonui.utils.*;

import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screens.Screen;

import java.io.File;
import java.util.concurrent.ThreadFactory;
import java.util.function.Function;
import java.util.function.Supplier;

public class Constants {
    public static final String MOD_NAME = "HorizonUI";
    public static final String VERSION_ID = "v1.0.0";
    public static final String VERSION_TYPE = "rc.2";
    public static final String FULL_VERSION = VERSION_TYPE.equals("release")
            ? VERSION_ID
            : VERSION_ID + "-" + VERSION_TYPE;
    public static final String MOD_ID = "horizonui";
    public static final String APP_ID = "horizonui";
    public static final String MOD_NAMESPACE = "horizonui";
    public static final String configDir = OSUtils.USER_DIR + File.separator + "config";
    public static final String modsDir = OSUtils.USER_DIR + File.separator + "mods";

    public static final String CLIENT_ID = "1274305909698461789";

    public static final String MCVersion = McCompat.mcVersionName();
    public static final int MCBuildProtocol = StringUtils.getValidInteger("340").getSecond();
    public static String GAME_LOADER = null;
    public static boolean IS_GAME_CLOSING = false;

    public static final LoggingImpl LOG = new ApacheLogger(MOD_NAME);
    public static final LoggingImpl INTEGRITY_LOG = new ApacheLogger(MOD_NAME + "/IntegrityVerifier");
    public static final LoggingImpl UPDATE_LOG = new ApacheLogger(MOD_NAME + "/UpdateChecker");
    public static final LoggingImpl RPC_LOG = new ApacheLogger(MOD_NAME + "/Discord RPC");

    public static Supplier<Integer> MOD_COUNT_SUPPLIER = null;
    public static ModScreenSupplier MOD_SCREEN_SUPPLIER = null;

    public static final TranslationUtils TRANSLATOR = new TranslationUtils(
            MOD_ID, true
    ).setDefaultLanguage(getDefaultLanguage()).build();

    private static int DETECTED_MOD_COUNT = -1;
    private static final Function<Integer, String> DEFAULT_LANGUAGE_SUPPLIER = (protocol) -> protocol >= 315 ? "en_us" : "en_US";
    private static final String DEFAULT_LANGUAGE = getDefaultLanguage(MCBuildProtocol);

    public static int getModCount() {
        if (DETECTED_MOD_COUNT <= 0) {
            DETECTED_MOD_COUNT = MOD_COUNT_SUPPLIER != null ? MOD_COUNT_SUPPLIER.get() : getRawModCount();
        }
        return DETECTED_MOD_COUNT;
    }

    private static int getRawModCount() {
        int modCount = 0;
        final File[] mods = new File(Constants.modsDir).listFiles();

        if (mods != null) {
            for (File modFile : mods) {
                if (FileUtils.getFileExtension(modFile).equals(".jar")) {
                    modCount++;
                }
            }
        }
        return Math.max(1, modCount);
    }

    public static void scheduleTickEvent(final String name, final Runnable event, int delay, int period) {
        if (!IS_GAME_CLOSING) {
            FileUtils.getThreadPool(name).scheduleAtFixedRate(
                    event, delay, period, TimeUtils.getTimeUnitFrom("MILLISECONDS")
            );
        }
    }

    public static ThreadFactory getThreadFactory() {
        return FileUtils.getThreadFactory(MOD_NAME);
    }

    public interface ModScreenSupplier {
        Screen getModListScreen(Screen parentscreen);
    }

    public static String getDefaultLanguage(final int protocol) {
        return DEFAULT_LANGUAGE_SUPPLIER.apply(protocol);
    }

    public static String getDefaultLanguage() {
        return DEFAULT_LANGUAGE;
    }

    public static boolean isDebugging() {
        return Boolean.getBoolean("debug");
    }
}
