package com.foobnix.model;

import android.app.Activity;
import android.content.Context;

import com.foobnix.android.utils.IO;
import com.foobnix.android.utils.LOG;

import java.util.concurrent.TimeUnit;

/**
 * Asks for a Play review once, after the reader has had a reason to give one.
 *
 * <p>Play's own rule is that the sheet must not be gated on a question, so nothing here asks
 * whether the reader is happy: the three things that count are things they already did - three
 * reading sessions of at least three minutes, about a quarter of an hour read aloud, or two
 * quote cards saved or shared. The first of them to happen schedules the sheet on the next
 * start of the libraries screen, not in the middle of a page.
 */
public final class ReviewPrompt {

    /** A session shorter than this is a glance, not a read. */
    private static final long MIN_SESSION_MS = TimeUnit.MINUTES.toMillis(3);
    private static final int SESSIONS_TO_PROMPT = 3;
    /** About a quarter of an hour at the rate the engine speaks by default. */
    private static final int TTS_CHARS_FOR_15_MIN = 13000;
    private static final int CARDS_TO_PROMPT = 2;

    private static long sessionStart;

    private ReviewPrompt() {
    }

    /** Called when a reading screen comes to the front. */
    public static void onReaderStart() {
        sessionStart = System.currentTimeMillis();
    }

    /** Called when a reading screen leaves the front; counts sessions past the threshold. */
    public static void onReaderStop(Context context) {
        final long started = sessionStart;
        sessionStart = 0;
        if (started <= 0) {
            return;
        }
        final long spent = System.currentTimeMillis() - started;
        if (spent < MIN_SESSION_MS) {
            return;
        }
        try {
            final AppState state = AppState.get();
            if (state == null) {
                return;
            }
            state.reviewReadingSessions += 1;
            save(state);
            LOG.d("ReviewPrompt", "reading session", state.reviewReadingSessions, spent);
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
            // Do not write to disk on every sentence: only when the next thousand is complete
            // and when the threshold is first crossed.
            if (before / 1000 != state.reviewTtsChars / 1000
                || (before < TTS_CHARS_FOR_15_MIN && state.reviewTtsChars >= TTS_CHARS_FOR_15_MIN)) {
                save(state);
            }
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    /** Shows the sheet when one of the three things has happened, at most once per install. */
    public static void maybeShow(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        try {
            final AppState state = AppState.get();
            if (state == null || state.reviewPromptShown) {
                return;
            }
            final boolean due = state.reviewReadingSessions >= SESSIONS_TO_PROMPT
                                || state.reviewTtsChars >= TTS_CHARS_FOR_15_MIN
                                || state.shareCardExportCount >= CARDS_TO_PROMPT;
            if (!due) {
                return;
            }
            state.reviewPromptShown = true;
            save(state);
            LOG.d("ReviewPrompt", "shown", state.reviewReadingSessions, state.reviewTtsChars,
                  state.shareCardExportCount);
            mobi.librera.libgooglepro.RefiewForm.show(activity, () -> {
            });
        } catch (Throwable e) {
            LOG.e(e);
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
