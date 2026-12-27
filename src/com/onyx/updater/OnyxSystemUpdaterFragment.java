package com.onyx.updater;

import android.app.ProgressDialog;
import android.app.settings.SettingsEnums;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.format.Formatter;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.*;
import java.io.File;
import java.text.*;
import java.util.*;
import java.util.concurrent.*;

public class OnyxSystemUpdaterFragment extends com.android.settings.SettingsPreferenceFragment {
    private final ExecutorService executor=Executors.newSingleThreadExecutor();
    private final Handler main=new Handler(Looper.getMainLooper());
    private final GitHubGsiReleaseRepository repository=new GitHubGsiReleaseRepository();
    private Preference status,refresh;
    private PreferenceCategory releases;
    private boolean loading;

    @Override public void onCreatePreferences(Bundle state,String rootKey) {
        PreferenceScreen screen=getPreferenceManager().createPreferenceScreen(requireContext());
        setPreferenceScreen(screen);
        status=new Preference(requireContext());
        status.setTitle("crDroid GSI updater");
        status.setSummary("Checking Doze-off releases…");
        status.setSelectable(false); screen.addPreference(status);
        refresh=new Preference(requireContext());
        refresh.setTitle("Check for updates"); refresh.setSummary("Refresh public GitHub releases");
        refresh.setOnPreferenceClickListener(p->{loadReleases();return true;}); screen.addPreference(refresh);
        Preference device=new Preference(requireContext());
        device.setTitle("Target device: Fire HD 8 (10th Gen) / KFONWI");
        device.setSummary("Onix uses an ARM64 A-only legacy partition layout. A/B images are not matching variants. Even an A-only GSI is only a candidate until separately tested.");
        device.setSelectable(false); screen.addPreference(device);
        Preference safety=new Preference(requireContext());
        safety.setTitle("Installation is disabled");
        safety.setSummary("This updater only downloads and verifies files. It does not flash, install, repartition, or reboot the tablet.");
        safety.setSelectable(false); screen.addPreference(safety);
        releases=new PreferenceCategory(requireContext()); releases.setTitle("Available releases");
        screen.addPreference(releases); loadReleases();
    }

    private void loadReleases() {
        if(loading||!isAdded())return;
        loading=true; status.setSummary("Contacting GitHub…"); refresh.setEnabled(false);
        executor.execute(()->{
            try {
                List<GitHubGsiReleaseRepository.Release> list=repository.fetchReleases();
                main.post(()->{
                    if(!isAdded())return;
                    releases.removeAll();
                    if(list.isEmpty())status.setSummary("No published releases found.");
                    else {
                        GitHubGsiReleaseRepository.Release latest=list.get(0);
                        int aOnly=countOnixLayoutCandidates(latest);
                        status.setSummary("Latest: "+latest.title+" · "+aOnly+" ARM64 A-only layout candidate(s). No image is certified for this device.");
                        for(GitHubGsiReleaseRepository.Release r:list)addRelease(r);
                    }
                    loading=false; refresh.setEnabled(true);
                });
            } catch(Exception e) {
                main.post(()->{if(!isAdded())return;status.setSummary("Check failed: "+message(e));
                    loading=false;refresh.setEnabled(true);});
            }
        });
    }

    private static int countOnixLayoutCandidates(GitHubGsiReleaseRepository.Release r) {
        int count=0;
        for(GitHubGsiReleaseRepository.Asset a:r.assets)
            if(GsiAssetCompatibility.isOnixLayoutCandidate(a.name))count++;
        return count;
    }

    private void addRelease(GitHubGsiReleaseRepository.Release r) {
        Preference p=new Preference(requireContext());
        p.setTitle(r.title.isEmpty()?r.tag:r.title);
        p.setSummary((r.prerelease?"Pre-release · ":"")+date(r.publishedAt)
                +" · "+r.assets.size()+" image asset(s) · "+countOnixLayoutCandidates(r)+" A-only candidate(s)");
        p.setOnPreferenceClickListener(v->{showRelease(r);return true;});
        releases.addPreference(p);
    }

    private void showRelease(GitHubGsiReleaseRepository.Release r) {
        String notes=r.changelog==null||r.changelog.trim().isEmpty()?"No changelog published.":r.changelog;
        String summary="Tag: "+r.tag+"\nPublished: "+date(r.publishedAt)+"\n\n"+notes;
        if(r.assets.isEmpty()) {
            new AlertDialog.Builder(requireContext()).setTitle(r.title)
                    .setMessage(summary+"\n\nNo .img, .img.xz or .img.gz assets found.")
                    .setPositiveButton("Close",null)
                    .setNeutralButton("Open GitHub release",(d,w)->open(r.pageUrl)).show(); return;
        }
        String[] choices=new String[r.assets.size()];
        for(int i=0;i<r.assets.size();i++) {
            GitHubGsiReleaseRepository.Asset a=r.assets.get(i);
            String size=a.sizeBytes>0?Formatter.formatFileSize(requireContext(),a.sizeBytes):"size unknown";
            choices[i]=a.name+" · "+size+" · "+GsiAssetCompatibility.layoutLabel(a.name)
                    +" · "+GsiAssetCompatibility.flavorLabel(a.name)
                    +" · "+(a.hasTrustedSha256()?"SHA-256 available":"NO SHA-256 — blocked");
        }
        new AlertDialog.Builder(requireContext()).setTitle(r.title).setMessage(summary)
                .setItems(choices,(d,w)->confirm(r.assets.get(w)))
                .setNeutralButton("Open GitHub release",(d,w)->open(r.pageUrl))
                .setNegativeButton("Close",null).show();
    }

    private void confirm(GitHubGsiReleaseRepository.Asset a) {
        if(!a.hasTrustedSha256()) {
            new AlertDialog.Builder(requireContext()).setTitle("Download blocked")
                    .setMessage("GitHub has not published a valid SHA-256 digest for this asset.")
                    .setPositiveButton("OK",null).show(); return;
        }
        String message="Variant: "+GsiAssetCompatibility.layoutLabel(a.name)
                +"\nArchitecture: "+(GsiAssetCompatibility.isArm64(a.name)?"ARM64":"not identified as ARM64")
                +"\nFlavor: "+GsiAssetCompatibility.flavorLabel(a.name)
                +"\nFormat: "+GsiAssetCompatibility.compressionLabel(a.name)
                +"\n\n"+GsiAssetCompatibility.onixAssessment(a.name)
                +"\n\nThe file will only be downloaded for inspection. "
                +"Compressed .xz/.gz files remain compressed. Nothing will be installed or flashed.";
        new AlertDialog.Builder(requireContext()).setTitle("Download for inspection?")
                .setMessage(a.name+"\n\n"+message)
                .setPositiveButton("Download",(d,w)->startDownload(a))
                .setNegativeButton("Cancel",null).show();
    }

    private void startDownload(GitHubGsiReleaseRepository.Asset asset) {
        ProgressDialog dialog=new ProgressDialog(requireContext());
        dialog.setTitle("Downloading "+asset.name); dialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        dialog.setIndeterminate(true); dialog.setCancelable(false); dialog.show();
        final android.content.Context appContext=requireContext().getApplicationContext();
        executor.execute(()->GsiAssetDownloader.download(appContext,asset,new GsiAssetDownloader.Callback() {
            @Override public void onProgress(int percent,long done,long total) {
                main.post(()->{if(!isAdded())return;
                    if(percent>=0){dialog.setIndeterminate(false);dialog.setMax(100);dialog.setProgress(percent);}
                    else dialog.setIndeterminate(true);
                    dialog.setMessage(Formatter.formatFileSize(requireContext(),done)
                            +(total>0?" of "+Formatter.formatFileSize(requireContext(),total):""));});
            }
            @Override public void onComplete(File file) {
                main.post(()->{if(!isAdded())return;dialog.dismiss();
                    new AlertDialog.Builder(requireContext()).setTitle("Download verified")
                            .setMessage("GitHub SHA-256 and asset size verification succeeded.\n\nSaved to:\n"
                                    +file.getAbsolutePath()+"\n\nThe file has NOT been decompressed, installed, or flashed.")
                            .setPositiveButton("OK",null).show();});
            }
            @Override public void onError(Exception error) {
                main.post(()->{if(!isAdded())return;dialog.dismiss();
                    new AlertDialog.Builder(requireContext()).setTitle("Download failed")
                            .setMessage(message(error)).setPositiveButton("OK",null).show();});
            }
        }));
    }

    private void open(String url) {
        try { startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(url))); }
        catch(Exception ignored) {}
    }
    private static String date(String value) {
        if(value==null||value.isEmpty())return "Date unavailable";
        try {
            SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'",Locale.US);
            f.setTimeZone(TimeZone.getTimeZone("UTC")); Date d=f.parse(value);
            return DateFormat.getDateTimeInstance().format(d==null?new Date():d);
        } catch(ParseException e) { return value; }
    }
    private static String message(Exception e) {
        return e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();
    }
    @Override public int getMetricsCategory() { return SettingsEnums.SETTINGS_SYSTEM_CATEGORY; }
    @Override public void onDestroy() { executor.shutdownNow(); super.onDestroy(); }
}
