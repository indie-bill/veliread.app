package com.foobnix.sys;

import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import com.foobnix.android.utils.LOG;
import com.foobnix.android.utils.TxtUtils;

import java.io.File;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Single-file crash circuit breaker for background library metadata scans and cover extraction.
 *
 * <p>If a malformed/corrupt PDF, DJVU, MOBI or archive triggers a native C SIGSEGV or fatal OOM
 * while scanning or rendering its cover thumbnail, the synchronous {@link #entering} marker
 * survives on disk. On the next process launch, {@link #reapPreviousCrash} promotes that file's
 * signature ({@code path|size|mtime}) to the poisoned skip-list so future library scans and shelf
 * scrolls render a safe typographic cover instead of crashing in an infinite loop.
 *
 * <p>Keying by {@code size|mtime} ensures a half-downloaded file is automatically retried once
 * its download completes.
 */
public final class ScanCrashGuard {

    private static final String PREFS_ACTIVE = "ScanCrashGuardActive";
    private static final String PREFS_POISON = "ScanCrashGuardPoison";
    private static final String RUN_ID = UUID.randomUUID().toString();
    private static final ConcurrentHashMap<String, Boolean> POISON_CACHE = new ConcurrentHashMap<>();
    private static volatile boolean reaped = false;

    private ScanCrashGuard() {
    }

    private static SharedPreferences activePrefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS_ACTIVE, Context.MODE_PRIVATE);
    }

    private static SharedPreferences poisonPrefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS_POISON, Context.MODE_PRIVATE);
    }

    private static String signature(String path) {
        if (TxtUtils.isEmpty(path)) {
            return "";
        }
        try {
            File f = new File(path);
            if (f.exists()) {
                return path + "|" + f.length() + "|" + f.lastModified();
            }
        } catch (Throwable ignored) {
        }
        return path;
    }

    /** Promotes any active parse marker left behind by an abnormal exit of a previous process run. */
    public static void reapPreviousCrash(Context c) {
        if (c == null || reaped) {
            return;
        }
        synchronized (ScanCrashGuard.class) {
            if (reaped) {
                return;
            }
            reaped = true;
            try {
                SharedPreferences active = activePrefs(c);
                Map<String, ?> leftovers = active.getAll();
                if (leftovers == null || leftovers.isEmpty()) {
                    return;
                }
                boolean abnormalExit = !endedNormally(c);
                SharedPreferences.Editor activeEd = active.edit();
                SharedPreferences.Editor poisonEd = poisonPrefs(c).edit();
                boolean poisonedAny = false;
                for (Map.Entry<String, ?> entry : leftovers.entrySet()) {
                    String sig = entry.getKey();
                    Object val = entry.getValue();
                    if (val instanceof String && ((String) val).startsWith(RUN_ID + "/")) {
                        continue;
                    }
                    activeEd.remove(sig);
                    if (abnormalExit && TxtUtils.isNotEmpty(sig)) {
                        poisonEd.putLong(sig, System.currentTimeMillis());
                        POISON_CACHE.put(sig, Boolean.TRUE);
                        poisonedAny = true;
                        LOG.d("ScanCrashGuard: quarantined crash-inducing file", sig);
                    }
                }
                activeEd.apply();
                if (poisonedAny) {
                    poisonEd.apply();
                }
            } catch (Throwable e) {
                LOG.e(e);
            }
        }
    }

    public static boolean isPoisoned(Context c, String path) {
        if (c == null || TxtUtils.isEmpty(path)) {
            return false;
        }
        reapPreviousCrash(c);
        String sig = signature(path);
        Boolean cached = POISON_CACHE.get(sig);
        if (cached != null) {
            return cached;
        }
        boolean found = poisonPrefs(c).contains(sig);
        POISON_CACHE.put(sig, found);
        return found;
    }

    /** Synchronously records that native/archive parsing is starting for {@code path}. */
    public static String entering(Context c, String path) {
        if (c == null || TxtUtils.isEmpty(path)) {
            return null;
        }
        reapPreviousCrash(c);
        try {
            String sig = signature(path);
            String token = RUN_ID + "/" + Thread.currentThread().getId();
            activePrefs(c).edit().putString(sig, token).commit();
            return sig;
        } catch (Throwable e) {
            LOG.e(e);
            return null;
        }
    }

    /** Clears the active marker once parsing completes (whether it succeeded or threw a handled Java exception). */
    public static void exited(Context c, String sig) {
        if (c == null || TxtUtils.isEmpty(sig)) {
            return;
        }
        try {
            activePrefs(c).edit().remove(sig).apply();
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private static boolean endedNormally(Context c) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return false;
        }
        try {
            ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
            if (am == null) {
                return false;
            }
            for (ApplicationExitInfo info : am.getHistoricalProcessExitReasons(null, 0, 16)) {
                if (c.getPackageName().equals(info.getProcessName())) {
                    int r = info.getReason();
                    return r != ApplicationExitInfo.REASON_CRASH
                            && r != ApplicationExitInfo.REASON_CRASH_NATIVE
                            && r != ApplicationExitInfo.REASON_ANR
                            && r != ApplicationExitInfo.REASON_LOW_MEMORY
                            && r != ApplicationExitInfo.REASON_SIGNALED
                            && r != ApplicationExitInfo.REASON_INITIALIZATION_FAILURE;
                }
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
        return false;
    }
}
