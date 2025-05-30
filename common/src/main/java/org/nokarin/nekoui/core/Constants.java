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
package org.nokarin.nekoui.core;

import org.nokarin.nekoui.logging.ApacheLogger;
import org.nokarin.nekoui.logging.LoggingImpl;
import org.nokarin.nekoui.utils.*;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.screens.Screen;

import java.io.File;
import java.util.concurrent.ThreadFactory;
import java.util.function.Function;
import java.util.function.Supplier;

public class Constants {
    // Mod Information
    public static final String MOD_NAME = "NekoUI";
    public static final String VERSION_ID = "v1.0";
    public static final String VERSION_TYPE = "beta";
    public static final String SUPPORT_MINECRAFT_VERSION = "1.21";
    public static final String MOD_ID = "nekoui";
    public static final String APP_ID = "nekoui";
    public static final String configDir = OSUtils.USER_DIR + File.separator + "config";
    public static final String modsDir = OSUtils.USER_DIR + File.separator + "mods";
    public static final String MOD_NAMESPACE = "nekoui";

    // RPC
    public static final String CLIENT_ID = "1323688954679267489";

    // Minecraft Information
    public static final String MCBuildVersion = Minecraft.getInstance().getLaunchedVersion();
    public static final String MCVersion = SharedConstants.getCurrentVersion().getName();
    public static final int MCBuildProtocol = StringUtils.getValidInteger("340").getSecond();
    public static final String resourceDir = OSUtils.USER_DIR + File.separator + "resources";
    public static String GAME_LOADER = null;
    public static boolean IS_GAME_CLOSING = false;
    public static final LoggingImpl LOG = new ApacheLogger(MOD_ID);
    public static Supplier<Integer> MOD_COUNT_SUPPLIER = null;
    public static ModScreenSupplier MOD_SCREEN_SUPPLIER = null;

    // Update URL
    public static final String UPDATE_JSON = "https://raw.githubusercontent.com/SITCommunity/NekoUI-Download/main/update.json";

    // Test Update URL
    // public static final String UPDATE_JSON = "https://raw.githubusercontent.com/SITCommunity/NekoUI-Download/refs/heads/main/update-test.json";

    public static final TranslationUtils TRANSLATOR = new TranslationUtils(
            MOD_ID, true
    )
            .setDefaultLanguage(getDefaultLanguage())
            .build();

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

    public static void scheduleTickEvent(final String name, final Runnable event) {
        if (!IS_GAME_CLOSING) {
            FileUtils.getThreadPool(name).scheduleAtFixedRate(
                    event, 0, 50, TimeUtils.getTimeUnitFrom("MILLISECONDS")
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

    public enum Background {
        STATIC(createFramePaths("background/static/static", 1), false),
        KOTAMA(createFramePaths("background/kotama/kotama", 68), true),
        MIKA(createFramePaths("background/mika/mika", 98), true),
        MINA(createFramePaths("background/mina/mina", 68), true),
        MIYU(createFramePaths("background/miyu/miyu", 68), true),
        NOA(createFramePaths("background/noa/noa", 66), true),
        REISA(createFramePaths("background/reisa/reisa", 146), true);

        private final String[] framePaths;
        private final boolean external;

        Background(String[] framePaths, boolean external) {
            this.framePaths = framePaths;
            this.external = external;
        }

        public String[] getFramePaths() {
            return framePaths;
        }

        public boolean isExternal() {
            return external;
        }

        private static String[] createFramePaths(String basePath, int frameCount) {
            String[] paths = new String[frameCount];
            for (int i = 1; i <= frameCount; i++) {
                paths[i - 1] = basePath + i + ".png";
            }
            return paths;
        }
    }

    public static boolean isDebugging() {
        return Boolean.getBoolean("debug");
    }
}
