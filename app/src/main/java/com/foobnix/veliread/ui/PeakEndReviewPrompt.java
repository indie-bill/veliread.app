package com.foobnix.veliread.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Peak-End Rule non-intrusive Google Play support prompt.
 *
 * Strictly requires ALL 3 conditions simultaneously before showing:
 * 1. Cumulative valid app opens >= 3;
 * 2. Just completed a peak moment (quote video exported / SM-2 review done / TTS >= 5 min);
 * 3. More than 30 days since last display, AND user has not tapped Support and dismissed <= 2 times.
 *
 * Presents two equal buttons ("Support on Google Play" / "Maybe Later") with zero coercion or rewards.
 */
public final class PeakEndReviewPrompt {

    private static final String PREFS = "veliread_peak_end";
    private static final String KEY_OPEN_COUNT = "open_count";
    private static final String KEY_LAST_SHOWN_MS = "last_shown_ms";
    private static final String KEY_DISMISS_COUNT = "dismiss_count";
    private static final String KEY_SUPPORTED = "supported";

    public static final int MIN_OPENS = 3;
    public static final int MAX_DISMISSALS = 2;
    public static final long COOLDOWN_MS = 30L * 24L * 60L * 60L * 1000L;

    private static final String PLAY_MARKET_URI = "market://details?id=cc.omnishelf.reader";
    private static final String PLAY_WEB_URI = "https://play.google.com/store/apps/details?id=cc.omnishelf.reader";

    private PeakEndReviewPrompt() {
    }

    public static void recordAppOpen(Context ctx) {
        if (ctx == null) return;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_OPEN_COUNT, sp.getInt(KEY_OPEN_COUNT, 0) + 1).apply();
    }

    public static boolean canShowNow(int openCount, boolean supported, int dismissCount, long lastShownMs, long nowMs) {
        if (openCount < MIN_OPENS) return false;
        if (supported) return false;
        if (dismissCount > MAX_DISMISSALS) return false;
        if (lastShownMs > 0L && (nowMs - lastShownMs) < COOLDOWN_MS) return false;
        return true;
    }

    public static boolean shouldShow(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return canShowNow(
                sp.getInt(KEY_OPEN_COUNT, 0),
                sp.getBoolean(KEY_SUPPORTED, false),
                sp.getInt(KEY_DISMISS_COUNT, 0),
                sp.getLong(KEY_LAST_SHOWN_MS, 0L),
                System.currentTimeMillis());
    }

    public static void tryShowAfterPeakMoment(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !shouldShow(activity)) {
            return;
        }
        final SharedPreferences sp = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putLong(KEY_LAST_SHOWN_MS, System.currentTimeMillis()).apply();

        final float d = activity.getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFAF8F3);
        int padH = Math.round(22 * d);
        int padV = Math.round(20 * d);
        root.setPadding(padH, padV, padH, padV);

        TextView kicker = new TextView(activity);
        kicker.setText(com.foobnix.pdf.info.R.string.vr_peak_end_kicker);
        kicker.setTextColor(0xFFB23A2B);
        kicker.setTextSize(11f);
        kicker.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(kicker);

        TextView title = new TextView(activity);
        title.setText(com.foobnix.pdf.info.R.string.vr_peak_end_title);
        title.setTextColor(0xFF1D1B18);
        title.setTextSize(18f);
        title.setTypeface(Typeface.SERIF, Typeface.BOLD);
        title.setPadding(0, Math.round(6 * d), 0, Math.round(8 * d));
        root.addView(title);

        TextView body = new TextView(activity);
        body.setText(com.foobnix.pdf.info.R.string.vr_peak_end_body);
        body.setTextColor(0xFF5A534B);
        body.setTextSize(13.5f);
        body.setLineSpacing(Math.round(3 * d), 1.15f);
        root.addView(body);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Math.round(18 * d);
        root.addView(row, rlp);

        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(root)
                .setCancelable(true)
                .create();

        TextView btnLater = new TextView(activity);
        btnLater.setText(com.foobnix.pdf.info.R.string.vr_peak_end_later);
        btnLater.setTextColor(0xFF1D1B18);
        btnLater.setTextSize(13f);
        btnLater.setTypeface(Typeface.DEFAULT_BOLD);
        btnLater.setGravity(Gravity.CENTER);
        btnLater.setPadding(Math.round(8 * d), Math.round(11 * d), Math.round(8 * d), Math.round(11 * d));
        btnLater.setBackground(pill(0xFFF3EFE6, 0xFFD9D1C3, 10, d));
        LinearLayout.LayoutParams lpLeft = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lpLeft.rightMargin = Math.round(8 * d);
        btnLater.setOnClickListener(v -> {
            sp.edit().putInt(KEY_DISMISS_COUNT, sp.getInt(KEY_DISMISS_COUNT, 0) + 1).apply();
            dialog.dismiss();
        });
        row.addView(btnLater, lpLeft);

        TextView btnSupport = new TextView(activity);
        btnSupport.setText(com.foobnix.pdf.info.R.string.vr_peak_end_support);
        btnSupport.setTextColor(0xFFFAF6EE);
        btnSupport.setTextSize(13f);
        btnSupport.setTypeface(Typeface.DEFAULT_BOLD);
        btnSupport.setGravity(Gravity.CENTER);
        btnSupport.setPadding(Math.round(8 * d), Math.round(11 * d), Math.round(8 * d), Math.round(11 * d));
        btnSupport.setBackground(pill(0xFFB23A2B, 0, 10, d));
        btnSupport.setOnClickListener(v -> {
            sp.edit().putBoolean(KEY_SUPPORTED, true).apply();
            dialog.dismiss();
            openPlayStore(activity);
        });
        row.addView(btnSupport, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        dialog.setOnCancelListener(d1 ->
                sp.edit().putInt(KEY_DISMISS_COUNT, sp.getInt(KEY_DISMISS_COUNT, 0) + 1).apply());
        dialog.show();
    }

    private static GradientDrawable pill(int fill, int stroke, int radiusDp, float d) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(radiusDp * d);
        if (stroke != 0) gd.setStroke(Math.max(1, Math.round(d)), stroke);
        return gd;
    }

    private static void openPlayStore(Activity activity) {
        try {
            Intent market = new Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_MARKET_URI));
            market.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(market);
        } catch (Throwable ignored) {
            try {
                Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_WEB_URI));
                web.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(web);
            } catch (Throwable ignored2) {
            }
        }
    }
}
