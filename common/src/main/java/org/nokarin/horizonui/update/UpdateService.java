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
        System.out.println("[DEBUG] UpdateService.check() called: " + currentVersion + " MC:" + mcVersion);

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
