package com.foobnix.model;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.widget.Toast;

import com.android.installreferrer.api.InstallReferrerClient;
import com.android.installreferrer.api.InstallReferrerStateListener;
import com.android.installreferrer.api.ReferrerDetails;
import com.foobnix.android.utils.LOG;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.search.activity.HorizontalViewActivity;
import com.foobnix.work.SearchAllBooksWorker;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.util.Locale;

/**
 * Records where an install came from, once, without collecting anything else, and supports
 * opt-in deferred deep-linking for public-domain books (`utm_content=book-<slug>`).
 *
 * <p>When a reader clicks "Read it in OmniShelf" on a public-domain book page at omnishelf.cc,
 * Play Install Referrer passes `utm_content=book-<slug>` to the app on first launch. We never
 * open an unconsented background connection: instead we ask the reader if they want to download
 * that free EPUB straight onto their shelf and open Page 1.
 */
public final class InstallAttribution {

    private static final String TAG = "InstallAttribution";
    private static final String MANIFEST_URL = "https://omnishelf.cc/books-manifest.json";

    private InstallAttribution() {
    }

    public static void captureOnce(final Context context) {
        captureInternal(context, null);
    }

    public static void captureAndOfferBook(final Activity activity) {
        captureInternal(activity, activity);
        offerDeferredBookIfPending(activity);
    }

    private static void captureInternal(final Context context, final Activity activityForOffer) {
        final AppState state = AppState.get();
        if (state.installReferrerChecked) {
            return;
        }
        state.installReferrerChecked = true;
        if (!isPlayInstall(context)) {
            LOG.d(TAG, "not a Play install, no referrer to read");
            return;
        }
        try {
            final InstallReferrerClient client = InstallReferrerClient.newBuilder(context).build();
            client.startConnection(new InstallReferrerStateListener() {
                @Override
                public void onInstallReferrerSetupFinished(int responseCode) {
                    try {
                        if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                            ReferrerDetails details = client.getInstallReferrer();
                            String referrer = details == null ? null : details.getInstallReferrer();
                            if (referrer != null && referrer.length() > 0) {
                                state.installReferrer = truncate(referrer);
                                String slug = extractBookSlug(state.installReferrer);
                                if (slug != null && slug.length() > 0) {
                                    state.pendingDeepLinkBookSlug = slug;
                                }
                                if (AppProfile.syncState != null) {
                                    com.foobnix.android.utils.IO.writeObjSync(AppProfile.syncState, state);
                                }
                                LOG.d(TAG, "install referrer", state.installReferrer, "bookSlug:", slug);
                                if (slug != null && activityForOffer != null) {
                                    new Handler(Looper.getMainLooper()).post(() -> offerDeferredBookIfPending(activityForOffer));
                                }
                            }
                        } else {
                            LOG.d(TAG, "referrer unavailable, code " + responseCode);
                        }
                        client.endConnection();
                    } catch (RemoteException | RuntimeException e) {
                        LOG.e(e);
                    }
                }

                @Override
                public void onInstallReferrerServiceDisconnected() {
                    LOG.d(TAG, "referrer service disconnected");
                }
            });
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    public static String extractBookSlug(String referrer) {
        if (referrer == null || referrer.length() == 0) return null;
        try {
            String decoded = referrer.contains("%") ? URLDecoder.decode(referrer, "UTF-8") : referrer;
            for (String part : decoded.split("&")) {
                int eq = part.indexOf('=');
                if (eq <= 0) continue;
                String k = part.substring(0, eq).trim();
                String v = part.substring(eq + 1).trim();
                if ("utm_content".equals(k) && v.startsWith("book-") && v.length() > 5) {
                    String slug = v.substring(5).replaceAll("[^a-zA-Z0-9_-]", "");
                    return slug.length() > 0 ? slug : null;
                }
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
        return null;
    }

    public static void offerDeferredBookIfPending(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final AppState state = AppState.get();
        final String slug = state.pendingDeepLinkBookSlug;
        if (slug == null || slug.length() == 0) return;

        // Clear immediately so the reader is never asked twice.
        state.pendingDeepLinkBookSlug = "";
        if (AppProfile.syncState != null) {
            try {
                com.foobnix.android.utils.IO.writeObjSync(AppProfile.syncState, state);
            } catch (Throwable ignored) {
            }
        }

        final String prettyTitle = humanizeSlug(slug);
        new AlertDialog.Builder(activity)
                .setTitle(prettyTitle)
                .setMessage("Download this free public-domain EPUB directly into your shelf and start reading offline?")
                .setPositiveButton(android.R.string.ok, (d, w) -> downloadAndOpenPublicDomainBook(activity, slug, prettyTitle))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private static void downloadAndOpenPublicDomainBook(final Activity activity, final String slug, final String fallbackTitle) {
        Toast.makeText(activity, "Downloading " + fallbackTitle + "…", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            File outFile = null;
            try {
                String jsonText = httpGetString(MANIFEST_URL);
                JSONObject root = new JSONObject(jsonText);
                if (!root.has(slug)) {
                    throw new IllegalStateException("Book slug not in manifest: " + slug);
                }
                JSONObject item = root.getJSONObject(slug);
                String epubUrl = item.getString("url");
                if (epubUrl.startsWith("/")) {
                    epubUrl = "https://omnishelf.cc" + epubUrl;
                }

                File baseDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "OmniShelf");
                if (!baseDir.exists() && !baseDir.mkdirs()) {
                    baseDir = activity.getExternalFilesDir("Books");
                    if (baseDir != null) baseDir.mkdirs();
                }
                if (baseDir == null) throw new IllegalStateException("No writable directory");

                outFile = new File(baseDir, slug + ".epub");
                httpDownloadFile(epubUrl, outFile);
            } catch (Throwable e) {
                LOG.e(e);
                outFile = null;
            }

            final File readyFile = outFile;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (activity.isFinishing()) return;
                if (readyFile != null && readyFile.isFile() && readyFile.length() > 512) {
                    SearchAllBooksWorker.run(activity);
                    try {
                        Intent open = new Intent(activity, HorizontalViewActivity.class);
                        open.setData(Uri.fromFile(readyFile));
                        activity.startActivity(open);
                    } catch (Throwable e) {
                        LOG.e(e);
                    }
                } else {
                    Toast.makeText(activity, R.string.fail, Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private static String httpGetString(String urlString) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlString).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("User-Agent", "OmniShelf-Android");
        try (InputStream in = conn.getInputStream()) {
            byte[] buf = new byte[8192];
            StringBuilder sb = new StringBuilder();
            int n;
            while ((n = in.read(buf)) > 0) {
                sb.append(new String(buf, 0, n, "UTF-8"));
            }
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

    private static void httpDownloadFile(String urlString, File dest) throws Exception {
        String currentUrl = urlString;
        for (int redirects = 0; redirects < 5; redirects++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(currentUrl).openConnection();
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "OmniShelf-Android");
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM || code == HttpURLConnection.HTTP_MOVED_TEMP || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null) break;
                currentUrl = new URL(new URL(currentUrl), loc).toString();
                continue;
            }
            try (InputStream in = conn.getInputStream(); FileOutputStream out = new FileOutputStream(dest)) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
            } finally {
                conn.disconnect();
            }
            return;
        }
        throw new IllegalStateException("Too many redirects: " + urlString);
    }

    private static String humanizeSlug(String slug) {
        String[] parts = slug.split("-");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.length() == 0) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(p.substring(0, 1).toUpperCase(Locale.ROOT)).append(p.substring(1));
        }
        return sb.toString();
    }

    private static boolean isPlayInstall(Context context) {
        try {
            String installer = context.getPackageManager().getInstallerPackageName(context.getPackageName());
            return "com.android.vending".equals(installer);
        } catch (Throwable e) {
            return false;
        }
    }

    private static String truncate(String referrer) {
        return referrer.length() <= 512 ? referrer : referrer.substring(0, 512);
    }
}
