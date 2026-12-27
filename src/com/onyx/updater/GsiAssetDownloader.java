package com.onyx.updater;

import android.content.Context;
import android.os.Environment;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;

/** HTTPS image downloader. A file is finalized only after its SHA-256 matches GitHub's digest. */
public final class GsiAssetDownloader {
    public interface Callback {
        void onProgress(int percent,long downloaded,long total);
        void onComplete(File file);
        void onError(Exception error);
    }
    private GsiAssetDownloader() {}

    public static void download(Context context, GitHubGsiReleaseRepository.Asset asset, Callback cb) {
        if(asset==null || !asset.hasTrustedSha256()) {
            cb.onError(new SecurityException("No valid published SHA-256 digest; download blocked.")); return;
        }
        if(!asset.downloadUrl.startsWith("https://github.com/Doze-off/crdroid_gsi_treble/")) {
            cb.onError(new SecurityException("Untrusted download URL.")); return;
        }
        HttpURLConnection c=null; File temp=null;
        try {
            File base=context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if(base==null)base=new File(context.getFilesDir(),"downloads");
            File dir=new File(base,"crdroid-gsi");
            if(!dir.exists()&&!dir.mkdirs())throw new IOException("Cannot create download directory.");
            String name=asset.name.replaceAll("[^A-Za-z0-9._-]","_");
            temp=new File(dir,name+".partial");
            File dest=new File(dir,name);
            c=(HttpURLConnection)new URL(asset.downloadUrl).openConnection();
            c.setInstanceFollowRedirects(true); c.setConnectTimeout(20000); c.setReadTimeout(60000);
            c.setRequestProperty("User-Agent","Onyx-crDroid-GSI-Updater");
            c.setRequestProperty("Accept","application/octet-stream");
            int status=c.getResponseCode();
            if(status<200||status>=300)throw new IOException("Download HTTP "+status);
            if(!"https".equalsIgnoreCase(c.getURL().getProtocol()))throw new SecurityException("Redirect left HTTPS.");
            long total=c.getContentLengthLong(),done=0;
            MessageDigest md=MessageDigest.getInstance("SHA-256");
            byte[] buf=new byte[131072];
            try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(temp)) {
                int n; while((n=in.read(buf))!=-1) {
                    if(Thread.currentThread().isInterrupted())throw new InterruptedException("Download cancelled.");
                    out.write(buf,0,n); md.update(buf,0,n); done+=n;
                    cb.onProgress(total>0?(int)Math.min(99,done*100/total):-1,done,total);
                }
                out.getFD().sync();
            }
            if(asset.sizeBytes>0 && done!=asset.sizeBytes)
                throw new IOException("Downloaded byte count does not match GitHub's published asset size.");
            String actual=hex(md.digest());
            if(!actual.equals(asset.sha256()))throw new SecurityException("SHA-256 mismatch; file rejected.");
            if(dest.exists()&&!dest.delete())throw new IOException("Cannot replace old download.");
            if(!temp.renameTo(dest))throw new IOException("Cannot finalize verified download.");
            cb.onProgress(100,done,total); cb.onComplete(dest);
        } catch(Exception e) {
            if(temp!=null&&temp.exists())temp.delete();
            cb.onError(e);
        } finally {if(c!=null)c.disconnect();}
    }
    private static String hex(byte[] bytes) {
        StringBuilder b=new StringBuilder();
        for(byte v:bytes)b.append(String.format(Locale.US,"%02x",v&255));
        return b.toString();
    }
}
