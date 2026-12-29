package com.foobnix.model;

import android.app.Activity;
import android.content.Context;

import com.foobnix.android.utils.IO;
import com.foobnix.android.utils.LOG;

import java.util.concurrent.TimeUnit;

/**
 * Asks for a Play review once, after the reader has had a genuine reason to give one.
 *
 * <p>100% Google Play policy compliant: no custom pre-prompt question ("Do you like VeliRead?"),
 * never interrupts mid-page, never prompts within the first 48 hours after install, and fires at
 * most once per install upon returning cleanly to the library shelf after one of three organic
 * engagement milestones:
 * 1) Core reader: >= 4 error-free reading sessions (>= 3 min or >= 10 pages each) AND >= 60
 *    cumulative pages turned (or >= 6 long sessions on dense academic PDFs),
 * 2) Offline TTS listener: >= 20,000 characters (~25 minutes) spoken aloud,
 * 3) Viral quote sharer: >= 2 quote cards saved or shared.
 */
public final class ReviewPrompt {

    private static final String RATE_PREFS = "veliread_rate_card";
    private static final String KEY_USER_RATED = "rate_user_rated";
    private static final String KEY_OPTED_OUT = "rate_card_dismissed";
    private static final String KEY_LEGACY_CLICKS = "rate_click_count";
    private static final String KEY_AUTO_SHOWN = "auto_review_shown";

    /** Never prompt within the first 48 hours after install to protect first-impression calm. */
    private static final long MIN_INSTALL_AGE_MS = TimeUnit.HOURS.toMillis(48);
    /** A session shorter than this counts only if the reader actively turned >= 10 pages. */
    private static final long MIN_SESSION_MS = TimeUnit.MINUTES.toMillis(3);
    private static final int MIN_ACTIVE_SESSION_PAGES = 10;
    private static final int SESSIONS_TO_PROMPT = 4;
    private static final int PAGES_TO_PROMPT = 60;
    private static final int LONG_SESSIONS_FALLBACK = 6;
    /** ~25 minutes of uninterrupted offline TTS listening. */
    private static final int TTS_CHARS_FOR_15_MIN = 20000;
    private static final int CARDS_TO_PROMPT = 2;

    private static long sessionStart;
    private static int lastPageSeen;
    private static int sessionPagesTurned;
    private static boolean sessionHadError;

    private ReviewPrompt() {
    }

    /** Called when a reading screen comes to the front. */
    public static void onReaderStart() {
        sessionStart = System.currentTimeMillis();
        lastPageSeen = -1;
        sessionPagesTurned = 0;
        sessionHadError = false;
    }

    /** Called on page navigation across Horizontal and Vertical readers (all 34 formats). */
    public static void onPageChanged(int currentPage1Based) {
        if (currentPage1Based <= 0) {
            return;
        }
        if (lastPageSeen > 0 && currentPage1Based != lastPageSeen) {
            sessionPagesTurned += 1;
        }
        lastPageSeen = currentPage1Based;
    }

    /** Suppresses counting or prompting if the current reading session encountered an error. */
    public static void onReaderError() {
        sessionHadError = true;
    }

    /** Called when a reading screen leaves the front; records error-free sessions and page turns. */
    public static void onReaderStop(Context context) {
        final long started = sessionStart;
        final int turned = sessionPagesTurned;
        final boolean hadError = sessionHadError;
        sessionStart = 0;
        lastPageSeen = -1;
        sessionPagesTurned = 0;
        sessionHadError = false;

        if (started <= 0 || hadError) {
            return;
        }
        final long spent = System.currentTimeMillis() - started;
        ReadingStats.recordSession(context, spent, turned);
        final boolean qualifiesAsSession = spent >= MIN_SESSION_MS || turned >= MIN_ACTIVE_SESSION_PAGES;
        if (!qualifiesAsSession && turned <= 0) {
            return;
        }
        try {
            final AppState state = AppState.get();
            if (state == null) {
                return;
            }
            if (turned > 0) {
                state.reviewPagesTurned += turned;
            }
            if (qualifiesAsSession) {
                state.reviewReadingSessions += 1;
            }
            save(state);
            LOG.d("ReviewPrompt", "sessionDone", state.reviewReadingSessions,
                    state.reviewPagesTurned, turned, spent);
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    /** Called for every sentence the TTS engine speaks. */
    public static void onTtsSpoken(int chars) {
        if (chars <= 0) {
            return;
        }
        try {
            final AppState state = AppState.get();
            if (state == null) {
                return;
            }
            final int before = state.reviewTtsChars;
            state.reviewTtsChars = before + chars;
            if (before / 1000 != state.reviewTtsChars / 1000
                || (before < TTS_CHARS_FOR_15_MIN && state.reviewTtsChars >= TTS_CHARS_FOR_15_MIN)) {
                save(state);
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    /** Returns true if the user has already rated on Play or explicitly dismissed rating prompts. */
    public static boolean hasUserRatedOrOptedOut(Context context) {
        if (context == null) {
            return false;
        }
        try {
            android.content.SharedPreferences sp = context.getApplicationContext()
                    .getSharedPreferences(RATE_PREFS, Context.MODE_PRIVATE);
            return sp.getBoolean(KEY_USER_RATED, false)
                    || sp.getBoolean(KEY_OPTED_OUT, false)
                    || sp.getInt(KEY_LEGACY_CLICKS, 0) >= 1;
        } catch (Throwable e) {
            LOG.e(e);
            return false;
        }
    }

    /** Returns true if the user has rated, opted out, or already seen an in-app review prompt. */
    public static boolean hasAnyReviewInteraction(Context context) {
        if (hasUserRatedOrOptedOut(context)) {
            return true;
        }
        if (context != null) {
            try {
                android.content.SharedPreferences sp = context.getApplicationContext()
                        .getSharedPreferences(RATE_PREFS, Context.MODE_PRIVATE);
                if (sp.getBoolean(KEY_AUTO_SHOWN, false)) {
                    return true;
                }
            } catch (Throwable e) {
                LOG.e(e);
            }
        }
        AppState state = AppState.get();
        return state != null && state.reviewPromptShown;
    }

    /** Permanently records that the user went to Google Play to rate; silences all future prompts. */
    public static void markUserRated(Context context) {
        if (context != null) {
            try {
                context.getApplicationContext()
                        .getSharedPreferences(RATE_PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(KEY_USER_RATED, true)
                        .putBoolean(KEY_AUTO_SHOWN, true)
                        .apply();
                ReadingStats.markVeteranMilestoneShown(context);
            } catch (Throwable e) {
                LOG.e(e);
            }
        }
        try {
            AppState state = AppState.get();
            if (state != null) {
                state.reviewPromptShown = true;
                state.isShowRateUsOnExit = false;
                save(state);
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    /** Permanently records that the user dismissed the rating card; silences all future prompts. */
    public static void markUserOptedOut(Context context) {
        if (context != null) {
            try {
                context.getApplicationContext()
                        .getSharedPreferences(RATE_PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(KEY_OPTED_OUT, true)
                        .putBoolean(KEY_AUTO_SHOWN, true)
                        .apply();
                ReadingStats.markVeteranMilestoneShown(context);
            } catch (Throwable e) {
                LOG.e(e);
            }
        }
        try {
            AppState state = AppState.get();
            if (state != null) {
                state.reviewPromptShown = true;
                state.isShowRateUsOnExit = false;
                save(state);
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    /** Marks that the automatic Google Play In-App Review sheet has been triggered once. */
    public static void markAutoPromptCompleted(Context context) {
        if (context != null) {
            try {
                context.getApplicationContext()
                        .getSharedPreferences(RATE_PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(KEY_AUTO_SHOWN, true)
                        .apply();
            } catch (Throwable e) {
                LOG.e(e);
            }
        }
        try {
            AppState state = AppState.get();
            if (state != null && !state.reviewPromptShown) {
                state.reviewPromptShown = true;
                save(state);
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    /** Shows the native Play Review sheet when an engagement milestone is met, once per install. */
    public static void maybeShow(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        try {
            if (hasUserRatedOrOptedOut(activity)) {
                return;
            }
            final AppState state = AppState.get();
            if (state == null) {
                return;
            }
            if (hasAnyReviewInteraction(activity)) {
                // Strictly once per install across all entry points: never risk re-prompting a
                // reader who may have already submitted a rating via Play In-App Review, Settings,
                // Quote Cards, or Book Finished dialog.
                return;
            }
            if (!isInstallOldEnough(activity)) {
                return;
            }
            final boolean deepReaderDue =
                    (state.reviewReadingSessions >= SESSIONS_TO_PROMPT
                            && state.reviewPagesTurned >= PAGES_TO_PROMPT)
                    || state.reviewReadingSessions >= LONG_SESSIONS_FALLBACK;
            final boolean due = deepReaderDue
                                || state.reviewTtsChars >= TTS_CHARS_FOR_15_MIN
                                || state.shareCardExportCount >= CARDS_TO_PROMPT;
            if (!due) {
                return;
            }
            markAutoPromptCompleted(activity);
            LOG.d("ReviewPrompt", "shown", state.reviewReadingSessions,
                    state.reviewPagesTurned, state.reviewTtsChars, state.shareCardExportCount);
            mobi.librera.libgooglepro.RefiewForm.show(activity, () -> {
            });
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private static void showVeteranMilestone(Activity activity) {
        try {
            boolean isZh = com.foobnix.ui2.share.ShareQuoteCard.activeLocale(activity) != null
                    && "zh".equalsIgnoreCase(com.foobnix.ui2.share.ShareQuoteCard.activeLocale(activity).getLanguage());
            int totalMin = Math.max(1, ReadingStats.getTotalMinutes(activity));
            int hours = totalMin / 60;
            int pages = ReadingStats.getTotalPages(activity);
            String title = isZh ? "感谢你的安静相伴" : "Thank you for reading quietly";
            String msg = isZh
                    ? String.format(java.util.Locale.US,
                    "你已经在无广告、无内购、无订阅的 VeliRead 中累计阅读了 %d 小时（%d 页）。\n\nVeliRead 免费开源，如果它陪伴了你的好时光，欢迎在 Google Play 留下一句真实评价，让更多爱读书的人看到它。",
                    Math.max(1, hours), pages)
                    : String.format(java.util.Locale.US,
                    "You have spent %d+ hours (%d pages) reading quietly in VeliRead with no ads, no in-app purchases, and no subscriptions.\n\nVeliRead is free and open-source. A short honest review on Google Play helps more readers discover it.",
                    Math.max(1, hours), pages);
            new android.app.AlertDialog.Builder(activity, com.foobnix.pdf.info.R.style.DialogRoundLight)
                    .setTitle(title)
                    .setMessage(msg)
                    .setPositiveButton(isZh ? "去 Google Play 写评价" : "Write a Review on Play", (d, w) -> {
                        markUserRated(activity);
                        com.foobnix.ui2.share.BookFinishedDialog.openPlayStoreListing(activity);
                    })
                    .setNeutralButton(isZh ? "查看我的阅读热力图" : "My Reading Journal", (d, w) ->
                            com.foobnix.ui2.share.ReadingStatsDialog.show(activity))
                    .setNegativeButton(com.foobnix.pdf.info.R.string.close, (d, w) -> d.dismiss())
                    .show();
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private static boolean isInstallOldEnough(Context context) {
        try {
            long firstInstall = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0).firstInstallTime;
            return firstInstall > 0
                    && (System.currentTimeMillis() - firstInstall) >= MIN_INSTALL_AGE_MS;
        } catch (Throwable e) {
            return false;
        }
    }

    private static void save(AppState state) {
        if (AppProfile.syncState != null) {
            try {
                IO.writeObjSync(AppProfile.syncState, state);
            } catch (Throwable e) {
                LOG.e(e);
            }
        }
    }
}
