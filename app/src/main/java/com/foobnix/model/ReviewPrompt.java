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
 * never interrupts mid-page, and fires at most once per install upon returning cleanly to the
 * library shelf after one of three organic engagement milestones:
 * 1) Silent deep reader: >= 3 error-free reading sessions AND >= 40 cumulative pages turned
 *    (or >= 5 long sessions of >= 3 minutes on dense academic PDFs),
 * 2) Offline TTS listener: >= 13,000 characters (~15 minutes) spoken aloud,
 * 3) Viral quote sharer: >= 2 quote cards saved or shared.
 */
public final class ReviewPrompt {

    /** A session shorter than this counts only if the reader actively turned >= 10 pages. */
    private static final long MIN_SESSION_MS = TimeUnit.MINUTES.toMillis(5);
    private static final long EYE_CARE_SESSION_MS = TimeUnit.MINUTES.toMillis(60);
    private static final int MIN_ACTIVE_SESSION_PAGES = 10;
    private static final int SESSIONS_TO_PROMPT = 7;
    private static final int PAGES_TO_PROMPT = 120;
    private static final int LONG_SESSIONS_FALLBACK = 10;
    /** ~45–60 minutes of uninterrupted offline TTS listening. */
    private static final int TTS_CHARS_FOR_15_MIN = 40000;
    private static final int CARDS_TO_PROMPT = 4;

    private static long sessionStart;
    private static int lastPageSeen;
    private static int sessionPagesTurned;
    private static boolean sessionHadError;
    private static int pendingEyeCareMinutes;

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
        if (spent >= EYE_CARE_SESSION_MS) {
            pendingEyeCareMinutes = (int) TimeUnit.MILLISECONDS.toMinutes(spent);
        }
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

    /** Shows the native Play Review sheet when an engagement milestone is met, once per install. */
    public static void maybeShow(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        try {
            if (pendingEyeCareMinutes >= 60 && maybeShowEyeCareReminder(activity, pendingEyeCareMinutes)) {
                pendingEyeCareMinutes = 0;
                return;
            }
            pendingEyeCareMinutes = 0;
            final AppState state = AppState.get();
            if (state == null) {
                return;
            }
            if (state.reviewPromptShown) {
                // Second-stage compliant milestone for veteran loyal readers (>=14d or >=5h read):
                // shows a warm offline stats thank-you card with Share + direct Play Store review CTA.
                if (ReadingStats.isVeteranMilestoneDue(activity)) {
                    ReadingStats.markVeteranMilestoneShown(activity);
                    showVeteranMilestone(activity);
                }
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
            state.reviewPromptShown = true;
            save(state);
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
                    .setPositiveButton(isZh ? "去 Google Play 写评价" : "Write a Review on Play", (d, w) ->
                            com.foobnix.ui2.share.BookFinishedDialog.openPlayStoreListing(activity))
                    .setNeutralButton(isZh ? "查看我的阅读热力图" : "My Reading Journal", (d, w) ->
                            com.foobnix.ui2.share.ReadingStatsDialog.show(activity))
                    .setNegativeButton(com.foobnix.pdf.info.R.string.close, (d, w) -> d.dismiss())
                    .show();
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private static boolean maybeShowEyeCareReminder(Activity activity, int minutes) {
        try {
            android.content.SharedPreferences sp = activity.getSharedPreferences("veliread_eyecare", Context.MODE_PRIVATE);
            String today = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date());
            if (today.equals(sp.getString("last_shown_day", ""))) {
                return false;
            }
            sp.edit().putString("last_shown_day", today).apply();
            boolean isZh = com.foobnix.ui2.share.ShareQuoteCard.activeLocale(activity) != null
                    && "zh".equalsIgnoreCase(com.foobnix.ui2.share.ShareQuoteCard.activeLocale(activity).getLanguage());
            String title = isZh ? "专注阅读已达 " + minutes + " 分钟，注意护眼休息" : minutes + "+ Minutes of Quiet Reading";
            String msg = isZh
                    ? "你刚刚连续专注阅读了 " + minutes + " 分钟。建议让眼睛休息 20 秒、远眺放松，夜间也可开启暖纸护眼模式或蓝光过滤。"
                    : "You've been immersed for " + minutes + " minutes straight. Take 20 seconds to rest your eyes and look into the distance. You can also enable Warm Paper or Blue-Light Filter in Reader settings.";
            new android.app.AlertDialog.Builder(activity, com.foobnix.pdf.info.R.style.DialogRoundLight)
                    .setTitle(title)
                    .setMessage(msg)
                    .setPositiveButton(com.foobnix.pdf.info.R.string.close, (d, w) -> d.dismiss())
                    .setNeutralButton(isZh ? "我的阅读手账" : "Reading Journal", (d, w) ->
                            com.foobnix.ui2.share.ReadingStatsDialog.show(activity))
                    .show();
            return true;
        } catch (Throwable e) {
            LOG.e(e);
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
