package org.brokenedtz.nekoui.client.background.download;

import org.brokenedtz.nekoui.client.core.Constants;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class BackgroundDownloader {
    private static final String BASE_URL = "https://raw.githubusercontent.com/SITCommunity/NekoUI-Assets/main/background/";
    private static final File BACKGROUND_DIR = new File(System.getProperty("user.home") + "/.minecraft/nekoui/backgrounds/");
    private static final Map<String, File> downloadedFiles = new HashMap<>();

    public static File downloadBackground(String fileName) throws IOException {
        if (!BACKGROUND_DIR.exists()) {
            BACKGROUND_DIR.mkdirs();
        }

        File file = new File(BACKGROUND_DIR, fileName);
        if (file.exists()) {
            downloadedFiles.put(fileName, file);
            return file;
        }

        URL url = new URL(BASE_URL + fileName);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        try (BufferedInputStream in = new BufferedInputStream(connection.getInputStream());
             FileOutputStream out = new FileOutputStream(file)) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer, 0, 1024)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            Constants.LOG.error("Failed to download background: " + e.getMessage());
            throw e;
        }

        downloadedFiles.put(fileName, file);
        return file;
    }

    public static File getFile(String fileName) {
        return downloadedFiles.get(fileName);
    }
}
