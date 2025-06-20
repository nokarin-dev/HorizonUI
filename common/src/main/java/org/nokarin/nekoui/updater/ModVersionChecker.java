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
package org.nokarin.nekoui.updater;

import net.minecraft.client.Minecraft;
import org.nokarin.nekoui.core.Constants;
import org.nokarin.nekoui.utils.FileUtils;
import org.nokarin.nekoui.utils.StringUtils;
import org.nokarin.nekoui.utils.UrlUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class ModVersionChecker {
    private final String modID;
    private final String updateUrl;
    private final String currentVersion;
    private final String currentGameVersion;
    private String targetLatestVersion;
    private String targetRecommendedVersion;

    public static UpdateState currentState = UpdateState.PENDING;
    public static String targetVersion;
    public String downloadUrl;

    public ModVersionChecker(final String modID, final String updateUrl, final String currentVersion, final String versionLabel, final String currentGameVersion) {
        this.modID = modID;
        this.updateUrl = updateUrl;
        this.currentGameVersion = currentGameVersion;
        this.currentVersion = currentVersion + "-" + versionLabel + "+mc" + currentGameVersion;
    }

    public void flushData() {
        currentState = UpdateState.PENDING;
        targetRecommendedVersion = "";
        targetLatestVersion = "";
        targetVersion = "";
        downloadUrl = "";
    }

    public void checkForUpdates(final Runnable callback) {
        Constants.getThreadFactory().newThread(() -> process(callback)).start();
    }

    private void process(final Runnable callback) {
        try {
            flushData();

            if (StringUtils.isNullOrEmpty(updateUrl)) return;
            Constants.LOG.info(
                    "Starting version check for \"%s\" (MC %s) at \"%s\"",
                    modID, currentGameVersion, updateUrl
            );

            final String data = UrlUtils.getURLText(updateUrl, "UTF-8");
            Constants.LOG.debugInfo("Received update data:\n%s", data);

            @SuppressWarnings("unchecked")
            final Map<String, Object> json = FileUtils.getJsonData(data, Map.class);

            @SuppressWarnings("unchecked")
            final Map<String, String> promos = (Map<String, String>) json.get("promos");
            downloadUrl = (String) json.get("homepage");

            targetRecommendedVersion = promos.get(currentGameVersion + "-recommended");
            targetLatestVersion = promos.get(currentGameVersion + "-latest");

            VersionComparator comparator = new VersionComparator();
            boolean hasRecommended = !StringUtils.isNullOrEmpty(targetRecommendedVersion);
            boolean hasLatest = !StringUtils.isNullOrEmpty(targetLatestVersion);

            if (hasRecommended) {
                handleUpdateState(comparator, targetRecommendedVersion, targetLatestVersion, hasLatest);
            } else if (hasLatest) {
                handleBetaState(comparator, targetLatestVersion);
            } else {
                currentState = UpdateState.BETA;
            }

            logUpdateStatus();
            if(currentState == UpdateState.OUTDATED || currentState == UpdateState.BETA_OUTDATED) {
                launchUpdateNotifier(targetVersion);
            };
        } catch (Throwable ex) {
            Constants.LOG.error("Failed to check for updates", ex);
            currentState = UpdateState.FAILED;
        } finally {
            if (callback != null) {
                callback.run();
            }
        }
    }

    private void handleUpdateState(VersionComparator comparator, String targetRecommendedVersion, String targetLatestVersion, boolean hasLatest) {
        int diff = comparator.compare(targetRecommendedVersion, currentVersion);

        if (diff == 0) {
            currentState = UpdateState.UP_TO_DATE;
        } else if (diff < 0) {
            currentState = UpdateState.AHEAD;
            if (hasLatest && comparator.compare(currentVersion, targetLatestVersion) < 0) {
                currentState = UpdateState.OUTDATED;
                targetVersion = targetLatestVersion;
            }
        } else {
            currentState = UpdateState.OUTDATED;
            targetVersion = targetRecommendedVersion;
        }
    }

    private void handleBetaState(VersionComparator comparator, String targetLatestVersion) {
        if (comparator.compare(currentVersion, targetLatestVersion) < 0) {
            currentState = UpdateState.BETA_OUTDATED;
        } else {
            currentState = UpdateState.BETA;
        }
        targetVersion = targetLatestVersion;
    }

    private void logUpdateStatus() {
        if (currentState == UpdateState.OUTDATED) {
            Constants.LOG.warn(
                    "Current version: \"%s\" is \"%s\" | Latest version: \"%s\"",
                    currentVersion, currentState.getDisplayName(), targetVersion
            );
        } else {
            Constants.LOG.info(
                    "Current version: \"%s\" is \"%s\"",
                    currentVersion, currentState.getDisplayName()
            );
        }
    }

    public static void launchUpdateNotifier(String version) {
        try {
            // Extract JAR from resources
            InputStream in = ModVersionChecker.class.getResourceAsStream("/assets/nekoui/update-notifier.jar");
            if (in == null) {
                Constants.LOG.error("update-notifier.jar not found in resources.");
                return;
            }

            File modsPath = Minecraft.getInstance().gameDirectory;

            File tempJar = File.createTempFile("update-notifier", ".jar");
            tempJar.deleteOnExit();

            try (FileOutputStream out = new FileOutputStream(tempJar)) {
                in.transferTo(out);
            }

            // Launch update notifier jar
            new ProcessBuilder(
                    "java",
                    "-jar",
                    tempJar.getAbsolutePath(),
                    version,
                    Constants.GAME_LOADER,
                    Constants.MCVersion,
                    modsPath + "/mods"
            ).inheritIO().start();
        } catch (IOException e) {
            Constants.LOG.printStackTrace(e, "Update Notifier: ", "Failed to launch update notifier.");
        }
    }

    public enum UpdateState {
        FAILED,
        UP_TO_DATE("Latest"),
        AHEAD,
        OUTDATED,
        BETA_OUTDATED("Beta (Outdated)"),
        BETA,
        PENDING;

        private final String displayName;

        UpdateState() {
            displayName = StringUtils.formatWord(name().toLowerCase());
        }

        UpdateState(final String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}