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
package org.nokarin.nekoui.updater.downloader;

import net.minecraft.client.Minecraft;
import org.nokarin.nekoui.core.Constants;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;

public class MavenJarDownloader {
    private static final int MAX_RETRY = 3;
    private static final File CACHE_DIR = new File(Minecraft.getInstance().gameDirectory, "nekoui/cache");

    public static void downloadAndLaunch(String jarUrl, String filename, String... args) {
        try {
            if (!CACHE_DIR.exists()) CACHE_DIR.mkdirs();

            File cachedJar = new File(CACHE_DIR, filename);
            if (!cachedJar.exists()) {
                Constants.UPDATE_LOG.info("Downloading: " + filename);
                boolean success = false;

                for (int i = 1; i <= MAX_RETRY && !success; i++) {
                    try {
                        Constants.UPDATE_LOG.info("Attempt " + i + "/" + MAX_RETRY);
                        HttpURLConnection connection = (HttpURLConnection) new URI(jarUrl).toURL().openConnection();
                        connection.setRequestProperty("User-Agent", "Java-Updater");
                        try (InputStream in = connection.getInputStream()) {
                            Files.copy(in, cachedJar.toPath());
                            Constants.UPDATE_LOG.info("Download complete: " + cachedJar.getAbsolutePath());
                            success = true;
                        }
                    } catch (IOException e) {
                        Constants.UPDATE_LOG.warn("Attempt " + i + " failed: " + e.getMessage());
                    }
                }

                if (!cachedJar.exists()) {
                    Constants.UPDATE_LOG.error("Failed to download jar after " + MAX_RETRY + " attempts.");
                    return;
                }
            } else {
                Constants.UPDATE_LOG.info("Using cached JAR: " + cachedJar.getAbsolutePath());
            }

            // Run the JAR in a new process
            ProcessBuilder processBuilder = new ProcessBuilder(buildCommand(cachedJar, args));
            processBuilder.inheritIO(); // show output in console
            processBuilder.start();
        } catch (Exception e) {
            Constants.UPDATE_LOG.error("Failed to launch update notifier: " + e.getMessage(), e);
        }
    }

    private static String[] buildCommand(File jarFile, String... args) {
        String[] base = new String[] { "java", "-jar", jarFile.getAbsolutePath() };
        String[] combined = new String[base.length + args.length];
        System.arraycopy(base, 0, combined, 0, base.length);
        System.arraycopy(args, 0, combined, base.length, args.length);
        return combined;
    }
}