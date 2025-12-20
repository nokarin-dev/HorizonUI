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
package org.nokarin.nekoui.updater;

import net.minecraft.client.Minecraft;
import org.nokarin.nekoui.core.Constants;
import org.nokarin.nekoui.updater.downloader.MavenJarDownloader;
import org.nokarin.nekoui.utils.FileUtils;
import org.nokarin.nekoui.utils.StringUtils;
import org.nokarin.nekoui.utils.UrlUtils;

import java.util.Map;

public class ModVersionChecker {
    private final String modID;
    private final String updateUrl;
    private final String currentGameVersion;
    private String targetLatestVersion;
    private String targetRecommendedVersion;
    private final String normalizedCurrentVersion;

    public static UpdateState currentState = UpdateState.PENDING;
    public static String targetVersion;
    public String downloadUrl;

    public ModVersionChecker(final String modID, final String updateUrl, final String currentVersion, final String versionLabel, final String currentGameVersion) {
        this.modID = modID;
        this.updateUrl = updateUrl;
        this.currentGameVersion = currentGameVersion;
        String currentVersionRaw = currentVersion + "-" + versionLabel + "+mc" + currentGameVersion;
        this.normalizedCurrentVersion = normalizeVersion(currentVersionRaw);
    }

    private String normalizeVersion(String version) {
        int plusIndex = version.indexOf('+');
        if (plusIndex != -1) version = version.substring(0, plusIndex);
        int dashIndex = version.indexOf('-');
        if (dashIndex != -1) version = version.substring(0, dashIndex);
        return version;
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
            Constants.UPDATE_LOG.info(
                    "Starting version check for \"%s\" (MC %s) at \"%s\"",
                    modID, currentGameVersion, updateUrl
            );

            final String data = UrlUtils.getURLText(updateUrl, "UTF-8");
            Constants.UPDATE_LOG.debugInfo("Received update data:\n%s", data);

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
                // Launch update notifier
                MavenJarDownloader.downloadAndLaunch(
                        "https://github.com/nokarin-dev/update-notifier/releases/download/v1.1/update-notifier.jar",
                        "update-notifier-1.1.jar",
                        targetVersion,
                        Constants.GAME_LOADER,
                        Constants.MCVersion,
                        Minecraft.getInstance().gameDirectory.getAbsolutePath() + "/mods"
                );
            }
        } catch (Throwable ex) {
            Constants.UPDATE_LOG.error("Failed to check for updates", ex);
            currentState = UpdateState.FAILED;
        } finally {
            if (callback != null) {
                callback.run();
            }
        }
    }

    private void handleUpdateState(VersionComparator comparator, String targetRecommendedVersion, String targetLatestVersion, boolean hasLatest) {
        int diff = comparator.compare(targetRecommendedVersion, normalizedCurrentVersion);

        if (diff == 0) {
            currentState = UpdateState.UP_TO_DATE;
        } else if (diff < 0) {
            currentState = UpdateState.AHEAD;
            if (hasLatest && comparator.compare(normalizedCurrentVersion, targetLatestVersion) < 0) {
                currentState = UpdateState.OUTDATED;
                targetVersion = targetLatestVersion;
            }
        } else {
            currentState = UpdateState.OUTDATED;
            targetVersion = targetRecommendedVersion;
        }
    }

    private void handleBetaState(VersionComparator comparator, String targetLatestVersion) {
        if (comparator.compare(normalizedCurrentVersion, targetLatestVersion) < 0) {
            currentState = UpdateState.BETA_OUTDATED;
        } else {
            currentState = UpdateState.BETA;
        }
        targetVersion = targetLatestVersion;
    }

    private void logUpdateStatus() {
        if (currentState == UpdateState.OUTDATED) {
            Constants.UPDATE_LOG.warn(
                    "Current version: \"%s\" is \"%s\" | Latest version: \"%s\"",
                    normalizedCurrentVersion, currentState.getDisplayName(), targetVersion
            );
        } else {
            Constants.UPDATE_LOG.info(
                    "Current version: \"%s\" is \"%s\"",
                    normalizedCurrentVersion, currentState.getDisplayName()
            );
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