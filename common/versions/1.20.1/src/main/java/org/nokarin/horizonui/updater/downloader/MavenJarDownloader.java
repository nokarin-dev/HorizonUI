/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.updater.downloader;

import net.minecraft.client.Minecraft;
import org.nokarin.horizonui.core.Constants;
import org.nokarin.horizonui.utils.JavaRuntime;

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

            ProcessBuilder processBuilder = new ProcessBuilder(buildCommand(cachedJar, args));
            processBuilder.inheritIO();
            processBuilder.start();
        } catch (Exception e) {
            Constants.UPDATE_LOG.error("Failed to launch update notifier: " + e.getMessage(), e);
        }
    }

    private static String[] buildCommand(File jarFile, String... args) {
        String[] base = new String[] { JavaRuntime.binary(), "-jar", jarFile.getAbsolutePath() };
        String[] combined = new String[base.length + args.length];
        System.arraycopy(base, 0, combined, 0, base.length);
        System.arraycopy(args, 0, combined, base.length, args.length);
        return combined;
    }
}
