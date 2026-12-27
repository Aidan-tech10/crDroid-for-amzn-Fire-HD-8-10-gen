package com.onyx.updater;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Read-only client for Doze-off's public GitHub Releases API. */
public final class GitHubGsiReleaseRepository {
    public static final String REPOSITORY = "https://github.com/Doze-off/crdroid_gsi_treble";
    public static final String RELEASES_API = "https://api.github.com/repos/Doze-off/crdroid_gsi_treble/releases?per_page=50";

    public List<Release> fetchReleases() throws IOException, JSONException {
        HttpURLConnection c = (HttpURLConnection) new URL(RELEASES_API).openConnection();
        c.setRequestMethod("GET");
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setRequestProperty("X-GitHub-Api-Version", "2022-11-28");
        c.setRequestProperty("User-Agent", "Onyx-crDroid-GSI-Updater");
        try {
            int status = c.getResponseCode();
            InputStream in = status >= 200 && status < 300 ? c.getInputStream() : c.getErrorStream();
            String body = readFully(in);
            if (status < 200 || status >= 300) throw new IOException("GitHub API HTTP " + status + ": " + body);
            return parseReleases(new JSONArray(body));
        } finally { c.disconnect(); }
    }

    static List<Release> parseReleases(JSONArray json) throws JSONException {
        List<Release> out = new ArrayList<>();
        for (int i=0; i<json.length(); i++) {
            JSONObject item=json.getJSONObject(i);
            if (item.optBoolean("draft", false)) continue;
            List<Asset> assets=new ArrayList<>();
            JSONArray arr=item.optJSONArray("assets");
            if (arr!=null) for (int j=0;j<arr.length();j++) {
                JSONObject a=arr.getJSONObject(j);
                String url=a.optString("browser_download_url","");
                String name=a.optString("name","");
                if (!url.startsWith("https://github.com/Doze-off/crdroid_gsi_treble/") || !isImage(name)) continue;
                assets.add(new Asset(name,url,a.optLong("size",-1),a.optString("digest","")));
            }
            out.add(new Release(item.optString("tag_name",""),
                    item.optString("name",item.optString("tag_name","Release")),
                    item.optString("published_at",item.optString("created_at","")),
                    item.optString("body",""),item.optBoolean("prerelease",false),
                    item.optString("html_url",REPOSITORY),assets));
        }
        return Collections.unmodifiableList(out);
    }

    private static boolean isImage(String n) {
        String s=n.toLowerCase(Locale.ROOT);
        return s.endsWith(".img") || s.endsWith(".img.xz") || s.endsWith(".img.gz");
    }
    private static String readFully(InputStream in) throws IOException {
        if(in==null)return "";
        StringBuilder b=new StringBuilder();
        try(BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){
            String line; while((line=r.readLine())!=null)b.append(line).append('\n');
        }
        return b.toString();
    }

    public static final class Release {
        public final String tag,title,publishedAt,changelog,pageUrl;
        public final boolean prerelease;
        public final List<Asset> assets;
        Release(String t,String n,String d,String c,boolean p,String u,List<Asset> a) {
            tag=t; title=n; publishedAt=d; changelog=c; prerelease=p; pageUrl=u;
            assets=Collections.unmodifiableList(new ArrayList<>(a));
        }
    }
    public static final class Asset {
        public final String name,downloadUrl,digest;
        public final long sizeBytes;
        Asset(String n,String u,long s,String d){name=n;downloadUrl=u;sizeBytes=s;digest=d==null?"":d;}
        public String sha256() {
            if(digest.startsWith("sha256:") && digest.length()==71)
                return digest.substring(7).toLowerCase(Locale.ROOT);
            return "";
        }
        public boolean hasTrustedSha256(){return sha256().matches("[0-9a-f]{64}");}
    }
}