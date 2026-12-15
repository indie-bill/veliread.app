package com.foobnix.model;

import android.content.Context;
import android.content.SharedPreferences;

import com.foobnix.android.utils.LOG;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * 100% local, zero-network, zero-tracking reading journal & habit engine.
 * Stores daily reading minutes, current/best streak, pages read, and finished books count
 * in lightweight SharedPreferences (< 1 ms read/write) to power:
 *  - GitHub-style 10-week Reading Heatmap & Streak (Loss Aversion retention hook)
 *  - Monthly / Wrapped Reading Report share poster (Social Currency viral hook)
 *  - Daily Quote & Streak Home Screen Widget
 *  - 14-day / 5-hour Veteran Reader Milestone thank-you review flywheel
 */
public final class ReadingStats {

    private static final String PREFS = "veliread_reading_stats";
    private static final String KEY_FIRST_SEEN = "first_seen_ms";
    private static final String KEY_TOTAL_SEC = "total_sec";
    private static final String KEY_TOTAL_PAGES = "total_pages";
    private static final String KEY_FINISHED_BOOKS = "finished_books";
    private static final String KEY_BEST_STREAK = "best_streak";
    private static final String KEY_VETERAN_SHOWN = "veteran_milestone_shown";
    private static final String PREFIX_DAY = "day_";

    private ReadingStats() {
    }

    private static SharedPreferences prefs(Context ctx) {
        SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (sp.getLong(KEY_FIRST_SEEN, 0L) == 0L) {
            sp.edit().putLong(KEY_FIRST_SEEN, System.currentTimeMillis()).apply();
        }
        return sp;
    }

    public static String dayKey(Calendar cal) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }

    public static void recordSession(Context ctx, long durationMs, int pagesTurned) {
        if (ctx == null) return;
        long sec = Math.max(0L, durationMs / 1000L);
        if (sec < 5 && pagesTurned <= 0) return;
        try {
            SharedPreferences sp = prefs(ctx);
            Calendar now = Calendar.getInstance();
            String today = PREFIX_DAY + dayKey(now);
            int prevMin = sp.getInt(today, 0);
            int addMin = (int) Math.max(pagesTurned > 0 ? 1 : 0, (sec + 30L) / 60L);
            long newTotalSec = sp.getLong(KEY_TOTAL_SEC, 0L) + sec;
            int newTotalPages = sp.getInt(KEY_TOTAL_PAGES, 0) + Math.max(0, pagesTurned);
            sp.edit()
                    .putInt(today, prevMin + addMin)
                    .putLong(KEY_TOTAL_SEC, newTotalSec)
                    .putInt(KEY_TOTAL_PAGES, newTotalPages)
                    .apply();
            int streak = getCurrentStreak(ctx);
            int best = sp.getInt(KEY_BEST_STREAK, 0);
            if (streak > best) {
                sp.edit().putInt(KEY_BEST_STREAK, streak).apply();
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    public static void recordBookFinished(Context ctx) {
        if (ctx == null) return;
        try {
            SharedPreferences sp = prefs(ctx);
            sp.edit().putInt(KEY_FINISHED_BOOKS, sp.getInt(KEY_FINISHED_BOOKS, 0) + 1).apply();
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    public static int getTotalMinutes(Context ctx) {
        if (ctx == null) return 0;
        return (int) (prefs(ctx).getLong(KEY_TOTAL_SEC, 0L) / 60L);
    }

    public static int getTotalPages(Context ctx) {
        if (ctx == null) return 0;
        return prefs(ctx).getInt(KEY_TOTAL_PAGES, 0);
    }

    public static int getFinishedBooks(Context ctx) {
        if (ctx == null) return 0;
        return prefs(ctx).getInt(KEY_FINISHED_BOOKS, 0);
    }

    public static int getDaysSinceFirstInstall(Context ctx) {
        if (ctx == null) return 0;
        long first = prefs(ctx).getLong(KEY_FIRST_SEEN, System.currentTimeMillis());
        return (int) Math.max(0L, (System.currentTimeMillis() - first) / (24L * 3600L * 1000L));
    }

    public static int getCurrentStreak(Context ctx) {
        if (ctx == null) return 0;
        SharedPreferences sp = prefs(ctx);
        Calendar cal = Calendar.getInstance();
        int streak = 0;
        // Count today if active; if not yet read today, allow yesterday to keep streak alive
        if (sp.getInt(PREFIX_DAY + dayKey(cal), 0) <= 0) {
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }
        for (int i = 0; i < 365; i++) {
            if (sp.getInt(PREFIX_DAY + dayKey(cal), 0) > 0) {
                streak++;
                cal.add(Calendar.DAY_OF_YEAR, -1);
            } else {
                break;
            }
        }
        return streak;
    }

    public static int getBestStreak(Context ctx) {
        if (ctx == null) return 0;
        return Math.max(getCurrentStreak(ctx), prefs(ctx).getInt(KEY_BEST_STREAK, 0));
    }

    /** Returns an array of daily reading minutes for the last N days (oldest -> today). */
    public static int[] getLastNDaysMinutes(Context ctx, int days) {
        int[] out = new int[days];
        if (ctx == null || days <= 0) return out;
        SharedPreferences sp = prefs(ctx);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -(days - 1));
        for (int i = 0; i < days; i++) {
            out[i] = sp.getInt(PREFIX_DAY + dayKey(cal), 0);
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return out;
    }

    public static int getLast30DaysMinutes(Context ctx) {
        int sum = 0;
        for (int m : getLastNDaysMinutes(ctx, 30)) {
            sum += m;
        }
        return sum;
    }

    public static boolean isVeteranMilestoneDue(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences sp = prefs(ctx);
        if (sp.getBoolean(KEY_VETERAN_SHOWN, false)) return false;
        int totalMin = getTotalMinutes(ctx);
        int days = getDaysSinceFirstInstall(ctx);
        return totalMin >= 1200 || (days >= 30 && totalMin >= 360);
    }

    public static void markVeteranMilestoneShown(Context ctx) {
        if (ctx == null) return;
        prefs(ctx).edit().putBoolean(KEY_VETERAN_SHOWN, true).apply();
    }
}
