package com.foobnix.zipmanager;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;

import androidx.core.content.FileProvider;

import com.foobnix.OpenerActivity;
import com.foobnix.android.utils.LOG;
import com.foobnix.android.utils.TxtUtils;
import com.foobnix.model.AppState;
import com.foobnix.opds.OPDS;
import com.foobnix.pdf.info.IMG;
import com.foobnix.pdf.info.model.BookCSS;
import com.foobnix.pdf.search.view.AsyncProgressTask;
import com.foobnix.ui2.MyContextWrapper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.TimeUnit;

import okhttp3.CacheControl;
import okhttp3.Request;
import okhttp3.Response;
import androidx.core.content.IntentCompat;

public class SendReceiveActivity extends androidx.activity.ComponentActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);

        // Fast-path: Global Android text selection (ACTION_PROCESS_TEXT from Chrome/Kindle/X/Reddit)
        // or short plain-text quote shared via ACTION_SEND -> launch 10-Edition Quote Card Studio directly!
        if (tryHandleGlobalQuoteCard(getIntent())) {
            return;
        }

        try {
            new AsyncProgressTask<Object>() {
                @Override public Context getContext() {
                    return SendReceiveActivity.this;
                }

                @Override protected Object doInBackground(Object... objects) {
                    try {
                        updateIntent();
                    } catch (Exception e) {
                        LOG.e(e);
                    }
                    return null;
                }

                @Override protected void onPostExecute(Object result) {
                    super.onPostExecute(result);
                    startShareIntent();
                }
            }.execute();
        } catch (Exception e) {
            LOG.e(e);
            startShareIntent();
        }

    }

    @Override protected void attachBaseContext(Context context) {
        super.attachBaseContext(MyContextWrapper.wrap(context));
    }

    /**
     * Turns VeliRead into a system-wide museum Quote Card studio: selecting a passage in ANY app
     * and tapping "VeliRead" (ACTION_PROCESS_TEXT) or sharing a short non-URL passage opens the
     * 10-Edition Quote Card Studio in 1 tap.
     */
    private boolean tryHandleGlobalQuoteCard(Intent intent) {
        if (intent == null) return false;
        String action = intent.getAction();
        CharSequence raw = null;
        if (Build.VERSION.SDK_INT >= 23 && Intent.ACTION_PROCESS_TEXT.equals(action)) {
            raw = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
        } else if (Intent.ACTION_SEND.equals(action)
                && "text/plain".equals(intent.getType())
                && IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri.class) == null) {
            raw = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
        }
        if (raw == null) return false;
        String text = raw.toString().trim();
        if (text.isEmpty()) return false;
        String lower = text.toLowerCase(java.util.Locale.US);
        boolean looksLikeUrl = lower.startsWith("http://") || lower.startsWith("https://");
        if (looksLikeUrl) {
            return false; // Let Read-Later article extractor handle URLs
        }
        if (Intent.ACTION_PROCESS_TEXT.equals(action) || text.length() <= 1000) {
            String subject = intent.getStringExtra(Intent.EXTRA_SUBJECT);
            Intent main = new Intent(this, com.foobnix.ui2.MainTabs2.class);
            main.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            main.putExtra("EXTRA_OPEN_QUOTE_TEXT", text);
            if (TxtUtils.isNotEmpty(subject)) {
                main.putExtra("EXTRA_OPEN_QUOTE_TITLE", subject.trim());
            }
            startActivity(main);
            finish();
            return true;
        }
        return false;
    }

    private void startShareIntent() {
        try {
            IMG.clearMemoryCache();
            getIntent().setAction(Intent.ACTION_VIEW);
            getIntent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getIntent().setData(getIntent().getData());
            getIntent().setClass(this, OpenerActivity.class);
            startActivity(getIntent());
            finish();
        } catch (Exception e) {
            LOG.e(e);
            finish();
        }
    }

    private void updateIntent() throws Exception {
        Intent intent = getIntent();
        Bundle extras = getIntent().getExtras();
        LOG.d("SendReceiveActivity", "updateIntent()-", getIntent());
        LOG.d("SendReceiveActivity", "updateIntent()-getExtras", getIntent().getExtras());

        try {
            for (String key : getIntent().getExtras()
                                         .keySet()) {
                LOG.d("SendReceiveActivity", "extra:", key, getIntent().getExtras()
                                                                       .get(key));

            }
        } catch (Exception e) {
            LOG.e(e);
        }

        LOG.d("SendReceiveActivity", "updateIntent()-getType", getIntent().getType());
        LOG.d("SendReceiveActivity", "updateIntent()-getScheme", getIntent().getScheme());
        if (getIntent().getClipData() != null) {
            LOG.d("SendReceiveActivity", "updateIntent()-getClipData", getIntent().getClipData()
                                                                                  .getDescription());
            LOG.d("SendReceiveActivity", "updateIntent()-getClipData", getIntent().getClipData()
                                                                                  .getItemCount());
        }

        new File(BookCSS.get().downlodsPath).mkdirs();

        Uri fileUri = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri.class);
        LOG.d("SendReceiveActivity", "fileUri 1", fileUri);

        if (fileUri == null && intent.getExtras() != null) {
            String data = intent.getExtras()
                                .getString(Intent.EXTRA_TEXT);
            if (TxtUtils.isNotEmpty(data)) {
                fileUri = Uri.parse(data);
                LOG.d("SendReceiveActivity", "fileUri 3", fileUri);
            }
        }

        if (fileUri == null && intent.getClipData() != null) {
            fileUri = intent.getClipData()
                            .getItemAt(0)
                            .getUri();
            LOG.d("SendReceiveActivity", "fileUri 2", fileUri);
        }

        LOG.d("SendReceiveActivity", "fileUri final:", fileUri);

        String fileName = "downloaded_file.pdf";
        if (fileUri != null) {
            Cursor cursor = getContentResolver().query(fileUri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                fileName = cursor.getString(nameIndex);
                cursor.close();
            }
        }
        LOG.d("SendReceiveActivity", "fileName", fileName);

        if (fileUri != null) {
            try {
                // Create a local file in your app's internal "files" directory
                File localFile = new File(BookCSS.get().downlodsPath, fileName);

                InputStream inputStream = getContentResolver().openInputStream(fileUri);
                OutputStream outputStream = new FileOutputStream(localFile);

                byte[] buffer = new byte[4096];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }

                outputStream.flush();
                outputStream.close();
                inputStream.close();

                getIntent().setData(Uri.fromFile(localFile));

                return;

                // Success! The file is now at localFile.getAbsolutePath()
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        if (extras != null && getIntent().getData() == null) {
            // Both extras are documented as CharSequence, which is the typed getter that
            // replaces the untyped Bundle.get(String).
            Object res = Build.VERSION.SDK_INT >= 23 ? extras.getCharSequence(Intent.EXTRA_PROCESS_TEXT) : null;
            final Object text = res != null ? res : extras.getCharSequence(Intent.EXTRA_TEXT);

            LOG.d("SendReceiveActivity", "updateIntent res", res);
            LOG.d("SendReceiveActivity", "updateIntent()-text", text);

            if (text == null) {
                return;
            }

            Uri uri = Uri.parse(text.toString());
            LOG.d("SendReceiveActivity", "uri-text", uri);
            if (uri != null && uri.getScheme() != null && uri.getScheme().startsWith("http")) {
                LOG.d("SendReceiveActivity","Uri scheme",uri.getScheme());
                Request request = new Request.Builder().cacheControl(
                                                               new CacheControl.Builder().maxAge(10, TimeUnit.MINUTES)
                                                                                         .build())
                                                       .url(text.toString())
                                                       .build();//

                Response response = OPDS.client//
                                               .newCall(request)//
                                               .execute();
                LOG.d("SendReceiveActivity", "Headers", response.headers());
                //String contentType = response.header("Content-Type");
                String contentDisposition = response.header("content-disposition");
                if (contentDisposition != null && contentDisposition.contains("filename=")) {
                    String filename = contentDisposition.split("filename=")[1].replaceAll("\"", "");

                    File file = new File(BookCSS.get().downlodsPath, filename);
                    file.delete();

                    FileOutputStream fileOutputStream = new FileOutputStream(file);

                    fileOutputStream.write(response.body()
                                                   .bytes());
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    getIntent().setData(Uri.fromFile(file));

                    return;

                }

            }

            if (uri != null && ((String) text).endsWith(".pdf")) {
                LOG.d("SendReceiveActivity", "updateIntent is Uri", uri);

                File file = new File(BookCSS.get().downlodsPath, uri.getLastPathSegment());
                file.delete();

                Request request = new Request.Builder().cacheControl(
                                                               new CacheControl.Builder().maxAge(10, TimeUnit.MINUTES)
                                                                                         .build())
                                                       .url(text.toString())
                                                       .build();//

                Response response = OPDS.client//
                                               .newCall(request)//
                                               .execute();

                FileOutputStream fileOutputStream = new FileOutputStream(file);

                fileOutputStream.write(response.body()
                                               .bytes());
                fileOutputStream.flush();
                fileOutputStream.close();
                getIntent().setData(Uri.fromFile(file));

                return;
            }

            LOG.d("SendReceiveActivity", "updateIntent uri", uri);

            if (text instanceof String && uri != null && uri.getScheme() != null && (uri.getScheme()
                                                                                        .equalsIgnoreCase(
                                                                                                "http") || uri.getScheme()
                                                                                                              .equalsIgnoreCase(
                                                                                                                      "https"))) {

                LOG.d("updateIntent uri getScheme", uri.getScheme());

                final String httpResponse = OPDS.getHttpResponse((String) text, "", "");

                boolean isText = false;
                if (TxtUtils.isNotEmpty(httpResponse) && !httpResponse.contains("<html")) {
                    isText = true;
                }
                LOG.d("updateIntent()-is text", isText);
                //Document document = Jsoup.connect((String) text).userAgent("Mozilla/5.0 (jsoup)").timeout(30000).get();
                if (isText) {
                    new File(BookCSS.get().downlodsPath).mkdirs();
                    String title = TxtUtils.fixFileName(TxtUtils.substringSmart(httpResponse, 30));
                    File file = new File(BookCSS.get().downlodsPath, title + ".txt");
                    file.delete();
                    LOG.d("outerHtml-file", file);
                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                    LOG.d("outerHtml-text", httpResponse);
                    fileOutputStream.write(httpResponse.getBytes());
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    getIntent().setData(Uri.fromFile(file));

                    LOG.d("updateIntent save ready", file, file.getAbsolutePath());
                } else {
                    Document document = Jsoup.parse(httpResponse);
                    // Clean Pocket-style Read Later extraction: strip chrome/ads/navbars, keep article prose
                    document.select("script, style, nav, header, footer, aside, iframe, form, noscript, [role=navigation], [role=banner], .ad, .ads, .cookie, .newsletter").remove();
                    org.jsoup.nodes.Element mainEl = document.selectFirst("article, main, [role=main], .post-content, .article-body");
                    String pageTitle = document.title();
                    if (TxtUtils.isEmpty(pageTitle)) {
                        pageTitle = uri.getHost() != null ? uri.getHost() : "Saved Article";
                    }
                    String safeName = TxtUtils.fixFileName(pageTitle);
                    if (safeName.length() > 48) {
                        safeName = safeName.substring(0, 48).trim();
                    }
                    if (TxtUtils.isEmpty(safeName)) {
                        safeName = "article-" + Math.abs(text.hashCode());
                    }
                    File targetDir = (com.foobnix.model.AppProfile.SYNC_FOLDER_BOOKS != null
                            && (com.foobnix.model.AppProfile.SYNC_FOLDER_BOOKS.exists()
                            || com.foobnix.model.AppProfile.SYNC_FOLDER_BOOKS.mkdirs()))
                            ? com.foobnix.model.AppProfile.SYNC_FOLDER_BOOKS
                            : new File(BookCSS.get().downlodsPath);
                    targetDir.mkdirs();
                    File file = new File(targetDir, safeName + ".html");
                    file.delete();

                    String bodyHtml = mainEl != null ? mainEl.html() : (document.body() != null ? document.body().html() : document.html());
                    String cleaned = Jsoup.clean(bodyHtml, Safelist.relaxed());
                    String escapedTitle = org.jsoup.nodes.Entities.escape(pageTitle);
                    StringBuilder htmlOut = new StringBuilder(cleaned.length() + 512);
                    htmlOut.append("<!DOCTYPE html><html><head><meta charset=\"utf-8\"><title>")
                           .append(escapedTitle)
                           .append("</title><style>body{font-family:serif;line-height:1.75;padding:1.2em;text-align:justify;}h1{font-size:1.4em;line-height:1.3;margin-bottom:0.8em;}img{max-width:100%;height:auto;}</style></head><body><h1>")
                           .append(escapedTitle)
                           .append("</h1>")
                           .append(cleaned)
                           .append("</body></html>");

                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                    fileOutputStream.write(htmlOut.toString().getBytes("UTF-8"));
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    getIntent().setData(Uri.fromFile(file));

                    LOG.d("updateIntent ReadLater saved", file, file.getAbsolutePath());

                }

            } else {

                File root = new File(BookCSS.get().downlodsPath, "temp");
                root.mkdirs();
                try {
                    File file = new File(root, "temp-" + text.hashCode() + ".txt");
                    file.getParentFile()
                        .mkdirs();
                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                    fileOutputStream.write(text.toString()
                                               .getBytes());
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    getIntent().setData(Uri.fromFile(file));
                    LOG.d(" updateIntent setData temp.txt", file);
                } catch (Exception e) {
                    LOG.e(e);
                }

            }
        }

    }

}
