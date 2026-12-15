package com.foobnix.model;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;

import com.foobnix.android.utils.LOG;
import com.foobnix.ui2.AppDB;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Puts one small guided book on the shelf of a fresh install, so the first screen is a book
 * to open rather than an empty list.
 *
 * <p>The book is a real EPUB in the app's own Books folder, the one the library always reads.
 * It is copied once, only while the shelf is empty, and it is an ordinary file: the reader can
 * delete it from the library like any other book. A copy that cannot be written yet (the build
 * has no storage permission on its first run) is retried on the next start instead of being
 * remembered as done.
 */
public class StarterBook {

    private static final String PREFS = "veliread_starter";
    private static final String KEY_SEEDED = "seeded_v4";
    private static final String ASSET = "demo/veliread-quick-start.epub";
    private static final String FILE_NAME = "VeliRead - Reader's Guide.epub";
    private static final String LEGACY_FILE_NAME = "VeliRead - Quick Start.epub";

    public static void seedIfEmpty(Context context) {
        if (context == null) {
            return;
        }
        try {
            SharedPreferences flags = context.getApplicationContext()
                                             .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            if (flags.getBoolean(KEY_SEEDED, false)) {
                return;
            }
            File books = AppProfile.SYNC_FOLDER_BOOKS;
            if (books == null) {
                return;
            }
            File legacy = new File(books, LEGACY_FILE_NAME);
            File target = new File(books, FILE_NAME);
            boolean upgradingLegacy = (legacy.isFile() && legacy.length() > 0 && legacy.length() < 15000)
                    || (target.isFile() && target.length() > 0 && target.length() < 120000);
            if (!upgradingLegacy && (AppDB.get() == null || AppDB.get().getCount() > 0)) {
                // The shelf already has user books and no older guide; do not clutter it.
                flags.edit().putBoolean(KEY_SEEDED, true).apply();
                return;
            }
            if (!upgradingLegacy && target.isFile() && target.length() > 0) {
                flags.edit().putBoolean(KEY_SEEDED, true).apply();
                return;
            }
            if (!books.exists() && !books.mkdirs()) {
                LOG.d("StarterBook", "no books folder yet", books);
                return;
            }
            copyAsset(context.getAssets(), ASSET, target);
            if (target.isFile() && target.length() > 0) {
                if (upgradingLegacy) {
                    //noinspection ResultOfMethodCallIgnored
                    legacy.delete();
                }
                flags.edit().putBoolean(KEY_SEEDED, true).apply();
                try {
                    com.foobnix.dao2.FileMeta meta = com.foobnix.ui2.FileMetaCore.get().createMetaIfNeed(target.getPath(), false);
                    if (meta != null) {
                        meta.setIsRecent(true);
                        meta.setIsRecentTime(System.currentTimeMillis());
                        if (meta.getIsRecentProgress() == null || meta.getIsRecentProgress() <= 0f) {
                            meta.setIsRecentProgress(0.05f);
                        }
                        AppDB.get().save(meta);
                    }
                    AppData.get().addRecent(new SimpleMeta(target.getPath(), System.currentTimeMillis()));
                } catch (Throwable e) {
                    LOG.e(e);
                }
                LOG.d("StarterBook", "seeded", target, target.length());
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private static void copyAsset(AssetManager assets, String name, File target) {
        InputStream in = null;
        FileOutputStream out = null;
        try {
            in = assets.open(name);
            out = new FileOutputStream(target);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        } catch (Throwable e) {
            LOG.e(e);
            target.delete();
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (Throwable ignored) {
            }
            try {
                if (out != null) {
                    out.close();
                }
            } catch (Throwable ignored) {
            }
        }
    }
}
