package com.foobnix.model;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;

import com.foobnix.android.utils.LOG;
import com.foobnix.android.utils.Objects;
import com.foobnix.pdf.info.Android6;
import com.foobnix.pdf.info.Urls;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class AppSP {

    private static AppSP instance = new AppSP();
    public String lastBookPath;

    public int lastBookPage = 0;
    public int lastBookPageCount = 0;
    public int tempBookPage = 0;
    public volatile int lastBookParagraph = 0;
    public String lastBookTitle;
    public int lastBookWidth = 0;
    public int lastBookHeight = 0;
    public int lastFontSize = 0;
    public String lastBookLang = "";
    public boolean isLocked = false;
    public boolean isFirstTimeVertical = true;
    public boolean isFirstTimeHorizontal = true;

    public int readingMode = AppState.READING_MODE_BOOK;
    // the view handed to LibreraX when readingMode is not one, see LibreraX.view
    public int libreraXView = AppState.READING_MODE_BOOK;
    public long syncTime;
    public int syncTimeStatus;
    public String hypenLang = null;
    public boolean isCut = false;
    public boolean isDouble = false;
    public boolean isRTL = Urls.isRtl();
    public boolean isDoubleCoverAlone = false;
    public boolean isCrop = false;
    public boolean isCropSymetry = false;
    public boolean isEnableSync;
    public String syncRootID;

    public String currentProfile = "";
    public String rootPath1 = getRootDir();

    transient SharedPreferences sp;

    /**
     * Set when the old OmniShelf folder could not be moved to the VeliRead name: the app then
     * keeps reading and writing it, so an upgrade can never lose a reader's settings.
     */
    private static String legacyRootDir;

    public long interstitialLoadAdTime = 0;
    public long interstitialAdShowTime = 0;

    public long rewardedAdLoadedTime = 0;
    public long rewardShowTime = 0;


    public static AppSP get() {
        return instance;
    }

    public void init(Context c) {
        sp = c.getSharedPreferences("AppTemp", Context.MODE_PRIVATE);
        load(c);
        migrateRootDir(c);
        getRootPath(c);
    }

    /**
     * One-time move of the shared folder from the old brand name to VeliRead, and of the
     * library database whose name carries the folder's hash. A failed move is not fatal: the
     * old folder is kept in use instead, because a reader's settings matter more than its name.
     */
    private static void migrateRootDir(Context c) {
        try {
            File oldDir = new File(Environment.getExternalStorageDirectory(), "OmniShelf");
            File newDir = new File(Environment.getExternalStorageDirectory(), "VeliRead");
            if (newDir.exists() || !oldDir.isDirectory()) {
                return;
            }
            boolean moved = oldDir.renameTo(newDir);
            if (!moved) {
                moved = copyTree(oldDir, newDir);
                if (!moved) {
                    deleteTree(newDir);
                }
            }
            if (!moved) {
                legacyRootDir = oldDir.getPath();
                instance.rootPath1 = legacyRootDir;
                LOG.d("AppSP", "root folder kept", legacyRootDir);
                return;
            }
            moveDatabase(c, oldDir, newDir);
            instance.rootPath1 = newDir.getPath();
            instance.save();
            LOG.d("AppSP", "root folder moved", newDir.getPath());
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    /** Copies the library database, and its journal, under the new folder hash. */
    private static void moveDatabase(Context c, File oldDir, File newDir) {
        try {
            String profile = instance.currentProfile;
            if (profile == null || profile.isEmpty()) {
                return;
            }
            String from = "db-" + oldDir.getPath().hashCode() + "-" + profile;
            String to = "db-" + newDir.getPath().hashCode() + "-" + profile;
            File fromFile = c.getDatabasePath(from);
            File toFile = c.getDatabasePath(to);
            if (!fromFile.exists() || toFile.exists()) {
                return;
            }
            toFile.getParentFile().mkdirs();
            copyFile(fromFile, toFile);
            copyFile(new File(fromFile.getPath() + "-wal"), new File(toFile.getPath() + "-wal"));
            copyFile(new File(fromFile.getPath() + "-shm"), new File(toFile.getPath() + "-shm"));
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private static boolean copyTree(File from, File to) {
        try {
            if (from.isDirectory()) {
                if (!to.exists() && !to.mkdirs()) {
                    return false;
                }
                File[] children = from.listFiles();
                if (children != null) {
                    for (File child : children) {
                        if (!copyTree(child, new File(to, child.getName()))) {
                            return false;
                        }
                    }
                }
                return true;
            }
            return copyFile(from, to);
        } catch (Throwable e) {
            LOG.e(e);
            return false;
        }
    }

    private static boolean copyFile(File from, File to) {
        if (!from.exists()) {
            return false;
        }
        FileInputStream in = null;
        FileOutputStream out = null;
        try {
            to.getParentFile().mkdirs();
            in = new FileInputStream(from);
            out = new FileOutputStream(to);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
            return true;
        } catch (Throwable e) {
            LOG.e(e);
            return false;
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

    private static void deleteTree(File file) {
        try {
            if (file == null || !file.exists()) {
                return;
            }
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteTree(child);
                }
            }
            file.delete();
        } catch (Throwable ignored) {
        }
    }

    public String getTempDir(Context c){
        return new File(c.getExternalFilesDir(null), "Demo").toString();
    }
    public String getRootDir(){
        if (legacyRootDir != null) {
            return legacyRootDir;
        }
        return new File(Environment.getExternalStorageDirectory(), "VeliRead").toString();
    }
    public File getTempDownloadBooks(Context c){
        return new File(c.getExternalFilesDir(null), "TempDownloads");
    }

    public String getRootPath(Context c){
        LOG.d("rootPath2","getRootPath-1",rootPath1, currentProfile);
        if(instance.currentProfile.isEmpty()) {
            if (!Android6.canWrite(c)) {
                if (LibreraSafSync.isActive(c)) {
                    // the Librera folder handed over: the app's own copy, kept in step with it
                    instance.rootPath1 = getTempDir(c);
                    instance.currentProfile = LibreraSafSync.sharedProfile();
                } else if (LibreraSafSync.isDownloadLibreraUsable(c)) {
                    // the settings in plain sight, in Download/Librera, written there directly
                    instance.rootPath1 = LibreraSafSync.downloadLibrera().getPath();
                    instance.currentProfile = LibreraSafSync.sharedProfile();
                } else {
                    // Download/Librera holds an earlier install's settings, which this one cannot
                    // read until the folder is handed over through the picker
                    instance.rootPath1 = getTempDir(c);
                    instance.currentProfile = "Demo";
                }
            } else {
                instance.rootPath1 =getRootDir();
                instance.currentProfile = LibreraSafSync.sharedProfile();
            }

        }
        LOG.d("rootPath2","getRootPath-2",rootPath1, currentProfile);
        return instance.rootPath1;
    }

    public void load(Context c) {
        Objects.loadFromSp(instance, sp);
        // LibreraX is opened for one book at a time now; a stored one goes back to the view it replaced
        if (instance.readingMode == AppState.READING_MODE_LIBRERAX) {
            instance.readingMode = instance.libreraXView;
        }
    }

    public void save() {
        Objects.saveToSP(instance, sp);
        LOG.d("rootPath2","save-1",rootPath1, currentProfile);
        LOG.d("rootPath2","save-2",get().rootPath1, get().currentProfile);

    }

}
