package com.onyx.updater;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Minimal GitHub Releases API client for the Onyx updater integration.
 *
 * This class only discovers release metadata. It does not install or flash
 * downloaded system images. Call it from a background executor, never the UI
 * thread. Adapt networking policy and error handling to the target Settings tree.
 */
public final class GitHubGsiReleaseRepository {
    public static final String RELEASES_API =
            "https://api.github.com/repos/Doze-off/crdroid_gsi_treble/releases";

    private static final int CONNECT_TIMEOUT_MS = 15000;
    private static final int READ_TIMEOUT_MS = 20000;

    public List<Release> fetchReleases() throws IOException, JSONException {
        HttpURLConnection connection = (HttpURLConnection) new URL(RELEASES_API).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
        connection.setRequestProperty("User-Agent", "Onyx-crDroid-System-Updater");

        try {
            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            String body = readFully(stream);
            if (status < 200 || status >= 300) {
                throw new IOException("GitHub Releases API returned HTTP " + status + ": " + body);
            }
            return parseReleases(new JSONArray(body));
        } finally {
            connection.disconnect();
        }
    }

    private static List<Release> parseReleases(JSONArray json) throws JSONException {
        List<Release> releases = new ArrayList<>();
        for (int i = 0; i < json.length(); i++) {
            JSONObject item = json.getJSONObject(i);
            if (item.optBoolean("draft", false)) continue;

            JSONArray assetJson = item.optJSONArray("assets");
            List<Asset> assets = new ArrayList<>();
            if (assetJson != null) {
                for (int j = 0; j < assetJson.length(); j++) {
                    JSONObject asset = assetJson.getJSONObject(j);
                    String url = asset.optString("browser_download_url", "");
                    if (url.isEmpty()) continue;
                    assets.add(new Asset(
                            asset.optString("name", "download"),
                            url,
                            asset.optLong("size", -1L),
                            asset.optString("digest", "")
                    ));
                }
            }

            releases.add(new Release(
                    item.optString("tag_name", ""),
                    item.optString("name", item.optString("tag_name", "Release")),
                    item.optString("published_at", ""),
                    item.optString("body", ""),
                    item.optBoolean("prerelease", false),
                    item.optString("html_url", ""),
                    assets
            ));
        }
        return Collections.unmodifiableList(releases);
    }

    private static String readFully(InputStream input) throws IOException {
        if (input == null) return "";
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) result.append(line).append('\n');
        }
        return result.toString();
    }

    public static final class Release {
        public final String tag;
        public final String title;
        public final String publishedAt;
        public final String changelog;
        public final boolean prerelease;
        public final String pageUrl;
        public final List<Asset> assets;

        Release(String tag, String title, String publishedAt, String changelog,
                boolean prerelease, String pageUrl, List<Asset> assets) {
            this.tag = tag;
            this.title = title;
            this.publishedAt = publishedAt;
            this.changelog = changelog;
            this.prerelease = prerelease;
            this.pageUrl = pageUrl;
            this.assets = Collections.unmodifiableList(new ArrayList<>(assets));
        }
    }

    public static final class Asset {
        public final String name;
        public final String downloadUrl;
        public final long sizeBytes;
        /** GitHub's digest field, e.g. sha256:<hex>; empty means no published digest. */
        public final String digest;

        Asset(String name, String downloadUrl, long sizeBytes, String digest) {
            this.name = name;
            this.downloadUrl = downloadUrl;
            this.sizeBytes = sizeBytes;
            this.digest = digest;
        }

        public boolean hasPublishedSha256() {
            return digest != null && digest.startsWith("sha256:") && digest.length() == 71;
        }
    }
}
