/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.update;

import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.core.config.Config;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UpdateService {
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "horizonui-update-checker");
        t.setDaemon(true);
        t.setUncaughtExceptionHandler((thread, ex) -> {
            Constants.UPDATE_LOG.error("Uncaught exception in update checker: " + ex.getMessage());
            ex.fillInStackTrace();
        });
        return t;
    });

    private static final String UPDATER_PREFIX = "HorizonUI.Updater-";

    public void checkAsync(String currentVersion, String mcVersion, File instancePath) {
        executor.submit(() -> check(currentVersion, mcVersion, instancePath));
    }

    private void check(String currentVersion, String mcVersion, File instancePath) {

        try {
            Constants.UPDATE_LOG.info("Checking for updates (MC " + mcVersion + ")...");

            UpdateMetadata meta = MetadataFetcher.fetch(mcVersion);

            if (meta.latestVersion() == null) {
                Constants.UPDATE_LOG.info("No version info found for MC " + mcVersion);
                return;
            }

            Semver current = new Semver(currentVersion.replaceFirst("^v", ""));
            Semver latest  = new Semver(meta.latestVersion().replaceFirst("^v", ""));

            if (latest.compareTo(current) <= 0) {
                Constants.UPDATE_LOG.info("Already up to date: " + currentVersion);
                return;
            }

            Constants.UPDATE_LOG.warn("Update available: " + meta.latestVersion());
            if (!meta.changelog().isEmpty()) {
                Constants.UPDATE_LOG.info("Changelog: " + meta.changelog());
            }

            if (!Config.getInstance().getAutoUpdater()) {
                Constants.UPDATE_LOG.info("Auto-updater disabled, skipping download.");
                return;
            }

            File updaterJar = findOrDownloadUpdater(instancePath);
            if (updaterJar == null) return;

            UpdateLauncher.launch(
                    updaterJar,
                    currentVersion,
                    mcVersion,
                    Constants.GAME_LOADER,
                    Constants.VERSION_TYPE,
                    instancePath.getAbsolutePath()
            );
        } catch (Exception e) {
            e.fillInStackTrace();
            Constants.UPDATE_LOG.error(e.getMessage());
        }
    }

    private File getDirectory(File gameDir) {
        File dir = new File(gameDir, Constants.MOD_NAMESPACE);
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    private File findOrDownloadUpdater(File gameDir) {
        File horizonUIDir = getDirectory(gameDir);

        File[] existing = horizonUIDir.listFiles((d, name) -> name.startsWith(UPDATER_PREFIX) && name.endsWith(".jar"));

        if (existing != null && existing.length > 0) {
            Constants.UPDATE_LOG.info("Updater found: " + existing[0].getName());
            return existing[0];
        }

        try {
            String assetName = fetchLatestUpdaterAssetName();
            if (assetName == null) {
                Constants.UPDATE_LOG.error("Could not find updater asset on GitHub.");
                return null;
            }

            File target = new File(horizonUIDir, assetName);
            String downloadUrl = "https://github.com/nokarin-dev/HorizonUI/releases/download/updater/" + assetName;

            Constants.UPDATE_LOG.info("Downloading updater to: " + target.getAbsolutePath());
            SecureDownloader.downloadFile(downloadUrl, target);

            return target;

        } catch (Exception e) {
            Constants.UPDATE_LOG.error("Failed to download updater: " + e.getMessage());
            return null;
        }
    }

    private String fetchLatestUpdaterAssetName() throws Exception {
        java.net.HttpURLConnection conn = (java.net.HttpURLConnection)
                new java.net.URI("https://api.github.com/repos/nokarin-dev/HorizonUI/releases/tags/updater").toURL().openConnection();
        conn.setRequestProperty("Accept", "application/vnd.github+json");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);

        if (conn.getResponseCode() != 200) return null;

        StringBuilder sb = new StringBuilder();
        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
        }

        String json = sb.toString();
        int idx = json.indexOf("\"" + UPDATER_PREFIX);
        if (idx == -1) return null;

        int start = idx + 1;
        int end   = json.indexOf("\"", start);
        return json.substring(start, end);
    }
}
