/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.updater;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.updater.downloader.MavenJarDownloader;
import org.nokarin.horizonui.utils.FileUtils;
import org.nokarin.horizonui.utils.StringUtils;
import org.nokarin.horizonui.utils.UrlUtils;

import net.minecraft.client.Minecraft;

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