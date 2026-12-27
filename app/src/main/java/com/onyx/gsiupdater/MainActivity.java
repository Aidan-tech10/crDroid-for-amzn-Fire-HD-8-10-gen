package com.onyx.gsiupdater;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MainActivity extends Activity {
    private static final String API =
            "https://api.github.com/repos/Doze-off/crdroid_gsi_treble/releases?per_page=50";
    private static final String TRUSTED_PREFIX =
            "https://github.com/Doze-off/crdroid_gsi_treble/";
    private static final Pattern LAYOUT = Pattern.compile(
            "(?i)(?:^|[_-])arm64(?:[_-][a-z0-9]+)?[_-](ab|a)(?=[_.-]|$)");

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private LinearLayout releaseList;
    private TextView status;
    private Button refresh;
    private boolean loading;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        buildScreen();
        loadReleases();
    }

    private void buildScreen() {
        int pad = dp(18);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("crDroid GSI Updater");
        title.setTextSize(25);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        page.addView(title);

        TextView device = new TextView(this);
        device.setText("Amazon Fire HD 8 (10th Gen) · KFONWI / Onix\nARM64 · A-only legacy partition layout");
        device.setTextSize(14);
        device.setPadding(0, dp(8), 0, dp(12));
        page.addView(device);

        TextView warning = new TextView(this);
        warning.setText("Important: A/B images do not match this tablet. An A-only filename is only a layout candidate, not proof of compatibility. This app downloads and verifies files only; it never flashes or installs.");
        warning.setTextSize(14);
        warning.setPadding(dp(12), dp(12), dp(12), dp(12));
        warning.setBackgroundColor(0xFFFFE8C2);
        page.addView(warning);

        status = new TextView(this);
        status.setText("Loading releases…");
        status.setTextSize(14);
        status.setPadding(0, dp(12), 0, dp(8));
        page.addView(status);

        refresh = new Button(this);
        refresh.setText("Check for updates");
        refresh.setOnClickListener(v -> loadReleases());
        page.addView(refresh);

        ScrollView scroll = new ScrollView(this);
        releaseList = new LinearLayout(this);
        releaseList.setOrientation(LinearLayout.VERTICAL);
        releaseList.setPadding(0, dp(8), 0, dp(16));
        scroll.addView(releaseList);
        page.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(page);
    }

    private void loadReleases() {
        if (loading) return;
        loading = true;
        status.setText("Contacting GitHub Releases…");
        refresh.setEnabled(false);
        worker.execute(() -> {
            try {
                List<Release> releases = fetchReleases();
                runOnUiThread(() -> {
                    releaseList.removeAllViews();
                    if (releases.isEmpty()) {
                        status.setText("No public releases found.");
                    } else {
                        Release latest = releases.get(0);
                        int candidates = 0;
                        for (Asset a : latest.assets) if (isOnixCandidate(a.name)) candidates++;
                        status.setText("Latest: " + latest.title + " · " + candidates
                                + " ARM64 A-only layout candidate(s). No image is certified for Onix.");
                        for (Release r : releases) addReleaseRow(r);
                    }
                    loading = false;
                    refresh.setEnabled(true);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    status.setText("Could not check releases: " + errorText(e));
                    loading = false;
                    refresh.setEnabled(true);
                });
            }
        });
    }

    private List<Release> fetchReleases() throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(API).openConnection();
        c.setRequestMethod("GET");
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
        c.setRequestProperty("User-Agent", "Onix-crDroid-GSI-Updater");
        try {
            int code = c.getResponseCode();
            InputStream stream = code >= 200 && code < 300 ? c.getInputStream() : c.getErrorStream();
            String body = readText(stream);
            if (code < 200 || code >= 300) throw new Exception("GitHub API HTTP " + code + ": " + body);
            JSONArray array = new JSONArray(body);
            List<Release> out = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                if (item.optBoolean("draft", false)) continue;
                Release r = new Release();
                r.title = item.optString("name", item.optString("tag_name", "Release"));
                r.tag = item.optString("tag_name", "");
                r.date = item.optString("published_at", "");
                r.notes = item.optString("body", "");
                r.url = item.optString("html_url", "https://github.com/Doze-off/crdroid_gsi_treble/releases");
                r.prerelease = item.optBoolean("prerelease", false);
                JSONArray assets = item.optJSONArray("assets");
                if (assets != null) for (int j = 0; j < assets.length(); j++) {
                    JSONObject obj = assets.getJSONObject(j);
                    String name = obj.optString("name", "");
                    String url = obj.optString("browser_download_url", "");
                    if (!isImage(name) || !url.startsWith(TRUSTED_PREFIX)) continue;
                    Asset a = new Asset();
                    a.name = name;
                    a.url = url;
                    a.size = obj.optLong("size", -1);
                    a.digest = obj.optString("digest", "");
                    r.assets.add(a);
                }
                out.add(r);
            }
            return out;
        } finally {
            c.disconnect();
        }
    }

    private void addReleaseRow(Release r) {
        Button row = new Button(this);
        int aOnly = 0;
        for (Asset a : r.assets) if (isOnixCandidate(a.name)) aOnly++;
        row.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        row.setText((r.prerelease ? "PRE-RELEASE · " : "") + r.title + "\n"
                + displayDate(r.date) + " · " + r.assets.size()
                + " image(s) · " + aOnly + " A-only candidate(s)");
        row.setOnClickListener(v -> showRelease(r));
        releaseList.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private void showRelease(Release r) {
        String notes = TextUtils.isEmpty(r.notes) ? "No changelog published." : r.notes;
        new AlertDialog.Builder(this)
                .setTitle(r.title)
                .setMessage("Tag: " + r.tag + "\nPublished: " + displayDate(r.date) + "\n\n" + notes)
                .setPositiveButton("Choose image", (d, w) -> showAssets(r))
                .setNeutralButton("Open GitHub release", (d, w) -> openUrl(r.url))
                .setNegativeButton("Close", null)
                .show();
    }

    private void showAssets(Release r) {
        if (r.assets.isEmpty()) {
            new AlertDialog.Builder(this).setMessage("No supported .img, .img.xz or .img.gz assets.")
                    .setPositiveButton("OK", null).show();
            return;
        }
        String[] labels = new String[r.assets.size()];
        for (int i = 0; i < r.assets.size(); i++) {
            Asset a = r.assets.get(i);
            labels[i] = a.name + "\n" + layoutLabel(a.name) + " · " + flavor(a.name)
                    + " · " + (a.digest.startsWith("sha256:") ? "SHA-256 published" : "NO SHA-256");
        }
        new AlertDialog.Builder(this).setTitle("Release assets")
                .setItems(labels, (d, which) -> confirmDownload(r.assets.get(which)))
                .setNegativeButton("Close", null).show();
    }

    private void confirmDownload(Asset a) {
        String digest = validSha256(a.digest) ? "GitHub SHA-256 is available." :
                "GitHub has not published a valid SHA-256. Download will be blocked.";
        String message = "Variant: " + layoutLabel(a.name)
                + "\nFlavor: " + flavor(a.name)
                + "\nFormat: " + compression(a.name)
                + "\n\n" + onixAssessment(a.name)
                + "\n\n" + digest
                + "\n\nThis downloads for inspection only. It does not install or flash anything.";
        new AlertDialog.Builder(this).setTitle(a.name).setMessage(message)
                .setPositiveButton("Download", (d, w) -> {
                    if (!validSha256(a.digest)) {
                        Toast.makeText(this, "Blocked: no valid SHA-256 digest.", Toast.LENGTH_LONG).show();
                    } else download(a);
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void download(Asset asset) {
        ProgressDialog progress = new ProgressDialog(this);
        progress.setTitle("Downloading GSI");
        progress.setMessage(asset.name);
        progress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progress.setIndeterminate(true);
        progress.setCancelable(false);
        progress.show();
        worker.execute(() -> {
            File temp = null;
            try {
                File base = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                if (base == null) base = new File(getFilesDir(), "downloads");
                File dir = new File(base, "crdroid-gsi");
                if (!dir.exists() && !dir.mkdirs()) throw new Exception("Cannot create download folder.");
                String safe = asset.name.replaceAll("[^A-Za-z0-9._-]", "_");
                temp = new File(dir, safe + ".partial");
                File dest = new File(dir, safe);
                HttpURLConnection c = (HttpURLConnection) new URL(asset.url).openConnection();
                try {
                    c.setInstanceFollowRedirects(true);
                    c.setConnectTimeout(20000);
                    c.setReadTimeout(60000);
                    c.setRequestProperty("User-Agent", "Onix-crDroid-GSI-Updater");
                    c.setRequestProperty("Accept", "application/octet-stream");
                    int code = c.getResponseCode();
                    if (code < 200 || code >= 300) throw new Exception("Download HTTP " + code);
                    if (!"https".equalsIgnoreCase(c.getURL().getProtocol()))
                        throw new SecurityException("Download redirected away from HTTPS.");
                    MessageDigest md = MessageDigest.getInstance("SHA-256");
                    long done = 0;
                    long total = c.getContentLengthLong();
                    byte[] buffer = new byte[131072];
                    try (InputStream in = c.getInputStream(); FileOutputStream out = new FileOutputStream(temp)) {
                        int n;
                        while ((n = in.read(buffer)) != -1) {
                            out.write(buffer, 0, n);
                            md.update(buffer, 0, n);
                            done += n;
                            final long current = done;
                            final long expected = total;
                            runOnUiThread(() -> {
                                if (expected > 0) {
                                    progress.setIndeterminate(false);
                                    progress.setMax(100);
                                    progress.setProgress((int) Math.min(99, current * 100 / expected));
                                    progress.setMessage(android.text.format.Formatter.formatFileSize(this, current)
                                            + " of " + android.text.format.Formatter.formatFileSize(this, expected));
                                }
                            });
                        }
                        out.getFD().sync();
                    }
                    if (asset.size > 0 && done != asset.size)
                        throw new Exception("Downloaded byte count differs from GitHub asset size.");
                    if (asset.size > 0 && done != asset.size)
                        throw new Exception("Downloaded byte count differs from GitHub's published asset size.");
                    if (!hex(md.digest()).equals(aSha(asset.digest)))
                        throw new SecurityException("SHA-256 mismatch. File rejected.");
                    if (dest.exists() && !dest.delete()) throw new Exception("Cannot replace existing download.");
                    if (!temp.renameTo(dest)) throw new Exception("Cannot finalize verified file.");
                    runOnUiThread(() -> {
                        progress.dismiss();
                        new AlertDialog.Builder(this).setTitle("Download verified")
                                .setMessage("SHA-256 and asset size checks passed.\n\nSaved to:\n"
                                        + dest.getAbsolutePath()
                                        + "\n\nThe file remains compressed if it ends in .xz or .gz. It has NOT been installed.")
                                .setPositiveButton("OK", null).show();
                    });
                } finally {
                    c.disconnect();
                }
            } catch (Exception e) {
                if (temp != null && temp.exists()) temp.delete();
                runOnUiThread(() -> {
                    progress.dismiss();
                    new AlertDialog.Builder(this).setTitle("Download failed")
                            .setMessage(errorText(e)).setPositiveButton("OK", null).show();
                });
            }
        });
    }

    private static String readText(InputStream in) throws Exception {
        if (in == null) return "";
        StringBuilder b = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) b.append(line).append('\n');
        }
        return b.toString();
    }

    private static boolean isImage(String n) {
        String s = n.toLowerCase(Locale.ROOT);
        return s.endsWith(".img") || s.endsWith(".img.xz") || s.endsWith(".img.gz");
    }
    private static boolean validSha256(String digest) {
        return digest != null && digest.matches("(?i)sha256:[0-9a-f]{64}");
    }
    private static String aSha(String digest) { return digest.substring(7).toLowerCase(Locale.ROOT); }
    private static String hex(byte[] bytes) {
        StringBuilder b = new StringBuilder();
        for (byte v : bytes) b.append(String.format(Locale.US, "%02x", v & 255));
        return b.toString();
    }
    private static String layoutLabel(String name) {
        Matcher m = LAYOUT.matcher(name);
        if (!m.find()) return "Unknown partition layout";
        return "ab".equalsIgnoreCase(m.group(1)) ? "A/B" : "A-only";
    }
    private static boolean isOnixCandidate(String name) {
        return name.toLowerCase(Locale.ROOT).contains("arm64") && "A-only".equals(layoutLabel(name));
    }
    private static String onixAssessment(String name) {
        if (!name.toLowerCase(Locale.ROOT).contains("arm64"))
            return "Not identified as ARM64; not an Onix candidate.";
        String layout = layoutLabel(name);
        if ("A/B".equals(layout))
            return "NOT A MATCH: this is an A/B image; Onix/KFONWI uses an A-only partition layout.";
        if ("A-only".equals(layout))
            return "PARTITION-LAYOUT CANDIDATE ONLY: this broad layout matches, but the image is not tested or certified on Onix.";
        return "UNKNOWN VARIANT: do not flash.";
    }
    private static String flavor(String name) {
        String n = name.toUpperCase(Locale.ROOT);
        if (n.contains("GAPPS")) return "Google apps";
        if (n.contains("MICROG")) return "microG";
        if (n.contains("VANILLA")) return "Vanilla";
        return "Flavor unspecified";
    }
    private static String compression(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (n.endsWith(".img.xz")) return "XZ-compressed";
        if (n.endsWith(".img.gz")) return "Gzip-compressed";
        if (n.endsWith(".img")) return "Uncompressed .img";
        return "Unknown";
    }
    private static String displayDate(String value) {
        if (TextUtils.isEmpty(value)) return "Date unavailable";
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            f.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date d = f.parse(value);
            return DateFormat.getDateTimeInstance().format(d == null ? new Date() : d);
        } catch (Exception ignored) { return value; }
    }
    private static String errorText(Exception e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }
    private void openUrl(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception ignored) { }
    }
    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
    @Override protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }

    private static final class Release {
        String title, tag, date, notes, url;
        boolean prerelease;
        List<Asset> assets = new ArrayList<>();
    }
    private static final class Asset {
        String name, url, digest;
        long size;
    }
}
