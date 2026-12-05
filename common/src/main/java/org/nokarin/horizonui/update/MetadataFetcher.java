/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.update;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;

public class MetadataFetcher {
    private static final String UPDATE_JSON =
            "https://raw.githubusercontent.com/nokarin-dev/horizonui/main/update/update.json";

    public static UpdateMetadata fetch(String mcVersion) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URI(UPDATE_JSON).toURL().openConnection();

        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);

        if (conn.getResponseCode() != 200) {
            throw new IOException("Failed to fetch update.json: " + conn.getResponseCode());
        }

        String json;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            json = sb.toString();
        }

        return parse(json, mcVersion);
    }

    private static UpdateMetadata parse(String json, String mcVersion) {
        String latestVersion = extractFromPromos(json, mcVersion + "-latest");

        String changelog = "";
        if (latestVersion != null) {
            changelog = extractChangelog(json, mcVersion, latestVersion);
        }

        return new UpdateMetadata(latestVersion, changelog);
    }

    private static String extractFromPromos(String json, String key) {
        int promosIdx = json.indexOf("\"promos\"");
        if (promosIdx == -1) return null;

        String pattern = "\"" + key + "\"";
        int keyIdx = json.indexOf(pattern, promosIdx);
        if (keyIdx == -1) return null;

        int colonIdx = json.indexOf(":", keyIdx);
        int valueStart = json.indexOf("\"", colonIdx) + 1;
        int valueEnd = json.indexOf("\"", valueStart);

        return json.substring(valueStart, valueEnd);
    }

    private static String extractChangelog(String json, String mcVersion, String version) {
        String sectionKey = "\"" + mcVersion + "\"";

        int promosEnd = json.indexOf("}", json.indexOf("\"promos\""));
        int sectionIdx = json.indexOf(sectionKey, promosEnd);
        if (sectionIdx == -1) return "";

        int sectionStart = json.indexOf("{", sectionIdx);
        int sectionEnd   = json.indexOf("}", sectionStart);
        if (sectionStart == -1 || sectionEnd == -1) return "";

        String section = json.substring(sectionStart, sectionEnd + 1);

        String pattern = "\"" + version + "\"";
        int keyIdx = section.indexOf(pattern);
        if (keyIdx == -1) return "";

        int colonIdx   = section.indexOf(":", keyIdx);
        int valueStart = section.indexOf("\"", colonIdx) + 1;
        int valueEnd   = section.indexOf("\"", valueStart);

        return section.substring(valueStart, valueEnd);
    }
}
