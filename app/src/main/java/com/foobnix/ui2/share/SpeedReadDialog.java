package com.foobnix.ui2.share;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import com.foobnix.android.utils.Dips;
import com.foobnix.android.utils.LOG;
import com.foobnix.android.utils.TxtUtils;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.TintUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Built-in 500 WPM RSVP (Rapid Serial Visual Presentation) Speed Reader with cinnabar ORP
 * (Optimal Recognition Point) focal anchor. Works 100% natively & offline across both
 * Latin/European words and CJK semantic chunks.
 */
public final class SpeedReadDialog {

    private static final String DEFAULT_DEMO_TEXT =
            "You have power over your mind, not outside events. Realize this, and you will find strength. "
            + "Rapid serial visual presentation eliminates eye-movement saccades so your brain absorbs prose "
            + "effortlessly at 300 to 500 words per minute. Adjust the slider below to find your quiet flow.";

    private SpeedReadDialog() {
    }

    public static void show(Activity activity, String text) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            final String source = TxtUtils.isNotEmpty(text) ? text.trim() : DEFAULT_DEMO_TEXT;
            final List<String> tokens = tokenize(source);
            if (tokens.isEmpty()) return;

            final boolean isZh = ShareQuoteCard.activeLocale(activity) != null
                    && "zh".equalsIgnoreCase(ShareQuoteCard.activeLocale(activity).getLanguage());

            final Dialog dialog = new Dialog(activity, R.style.DialogRoundLight);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            int pad = Dips.dpToPx(20);
            root.setPadding(pad, pad, pad, pad);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF161412); // High-contrast museum dark ink stage for laser eye focus
            bg.setCornerRadius(Dips.dpToPx(22));
            bg.setStroke(Math.max(1, Dips.DP_1), 0xFF2E2925);
            root.setBackground(bg);

            // Header row
            LinearLayout head = new LinearLayout(activity);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);

            TextView eyebrow = new TextView(activity);
            eyebrow.setText(isZh ? "极速闪读 · RSVP FOCUS" : "SPEED READ · RSVP FOCUS");
            eyebrow.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            eyebrow.setTextSize(10f);
            eyebrow.setLetterSpacing(0.14f);
            eyebrow.setTextColor(0xFFE05A47);
            head.addView(eyebrow, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView wpmBadge = new TextView(activity);
            wpmBadge.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            wpmBadge.setTextSize(12f);
            wpmBadge.setTextColor(0xFFFAF8F3);
            wpmBadge.setText("350 WPM");
            head.addView(wpmBadge);

            TextView closeX = new TextView(activity);
            closeX.setText("\u2715");
            closeX.setGravity(Gravity.CENTER);
            closeX.setTextSize(15f);
            closeX.setTextColor(0xFFA8A29E);
            closeX.setPadding(Dips.dpToPx(14), 0, 0, 0);
            closeX.setOnClickListener(v -> dialog.dismiss());
            head.addView(closeX);
            root.addView(head);

            // Focal Stage with top/bottom focus guide rails
            LinearLayout stage = new LinearLayout(activity);
            stage.setOrientation(LinearLayout.VERTICAL);
            stage.setGravity(Gravity.CENTER);
            GradientDrawable stageBg = new GradientDrawable();
            stageBg.setColor(0xFF1F1C19);
            stageBg.setCornerRadius(Dips.dpToPx(14));
            stageBg.setStroke(Math.max(1, Dips.DP_1), 0xFF332D28);
            stage.setBackground(stageBg);
            LinearLayout.LayoutParams stageLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, Dips.dpToPx(148));
            stageLp.topMargin = Dips.dpToPx(16);

            View topRail = new View(activity);
            topRail.setBackgroundColor(0x66E05A47);
            stage.addView(topRail, new LinearLayout.LayoutParams(Dips.dpToPx(2), Dips.dpToPx(14)));

            TextView wordView = new TextView(activity);
            TintUtil.setSerif(wordView, true);
            wordView.setTextSize(34f);
            wordView.setGravity(Gravity.CENTER);
            wordView.setSingleLine(true);
            wordView.setTextColor(0xFFFAF8F3);
            wordView.setPadding(Dips.dpToPx(12), Dips.dpToPx(16), Dips.dpToPx(12), Dips.dpToPx(16));
            stage.addView(wordView, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            View botRail = new View(activity);
            botRail.setBackgroundColor(0x66E05A47);
            stage.addView(botRail, new LinearLayout.LayoutParams(Dips.dpToPx(2), Dips.dpToPx(14)));
            root.addView(stage, stageLp);

            // Progress bar + counter
            ProgressBar progress = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
            progress.setMax(Math.max(1, tokens.size() - 1));
            LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, Dips.dpToPx(4));
            prLp.topMargin = Dips.dpToPx(12);
            root.addView(progress, prLp);

            TextView counter = new TextView(activity);
            counter.setTypeface(Typeface.MONOSPACE);
            counter.setTextSize(10f);
            counter.setTextColor(0xFFA8A29E);
            counter.setGravity(Gravity.END);
            counter.setPadding(0, Dips.dpToPx(4), 0, 0);
            root.addView(counter);

            // WPM Slider (150 - 700 WPM)
            SeekBar seek = new SeekBar(activity);
            seek.setMax(550); // 150 + progress
            seek.setProgress(200); // default 350 WPM
            LinearLayout.LayoutParams skLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            skLp.topMargin = Dips.dpToPx(10);
            root.addView(seek, skLp);

            // Preset Speed Chips: 250 / 400 / 500 WPM
            LinearLayout presets = new LinearLayout(activity);
            presets.setOrientation(LinearLayout.HORIZONTAL);
            presets.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams preLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            preLp.topMargin = Dips.dpToPx(8);

            final int[] wpm = {350};
            final int[] idx = {0};
            final boolean[] playing = {true};
            final Handler handler = new Handler(Looper.getMainLooper());

            int[] presetVals = {250, 400, 500};
            for (int pv : presetVals) {
                TextView chip = new TextView(activity);
                chip.setText(pv + " WPM");
                chip.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
                chip.setTextSize(10.5f);
                chip.setTextColor(0xFFFAF8F3);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(Dips.dpToPx(12), Dips.dpToPx(6), Dips.dpToPx(12), Dips.dpToPx(6));
                GradientDrawable cbg = new GradientDrawable();
                cbg.setColor(pv == 500 ? 0xFFB33A2B : 0xFF2B2622);
                cbg.setCornerRadius(Dips.dpToPx(14));
                chip.setBackground(cbg);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                clp.leftMargin = Dips.dpToPx(4);
                clp.rightMargin = Dips.dpToPx(4);
                chip.setOnClickListener(v -> {
                    wpm[0] = pv;
                    seek.setProgress(pv - 150);
                    wpmBadge.setText(pv + " WPM");
                });
                presets.addView(chip, clp);
            }
            root.addView(presets, preLp);

            // Controls: Rewind 10 | Play/Pause
            LinearLayout controls = new LinearLayout(activity);
            controls.setOrientation(LinearLayout.HORIZONTAL);
            controls.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams ctrlLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            ctrlLp.topMargin = Dips.dpToPx(14);

            TextView rewindBtn = makeDarkPill(activity, isZh ? "\u21BA 回退 10 词" : "\u21BA -10 Words", 0xFF2B2622, 0xFFFAF8F3);
            TextView playBtn = makeDarkPill(activity, isZh ? "\u23F8 暂停" : "\u23F8 Pause", 0xFFFAF8F3, 0xFF161412);

            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(0, Dips.dpToPx(42), 1f);
            rLp.rightMargin = Dips.dpToPx(8);
            controls.addView(rewindBtn, rLp);
            controls.addView(playBtn, new LinearLayout.LayoutParams(0, Dips.dpToPx(42), 1.2f));
            root.addView(controls, ctrlLp);

            final Runnable renderWord = () -> {
                if (idx[0] < 0) idx[0] = 0;
                if (idx[0] >= tokens.size()) idx[0] = tokens.size() - 1;
                String w = tokens.get(idx[0]);
                wordView.setText(highlightOrp(w));
                progress.setProgress(idx[0]);
                counter.setText(String.format(Locale.US, "%d / %d", idx[0] + 1, tokens.size()));
            };

            final Runnable[] tickRef = new Runnable[1];
            tickRef[0] = () -> {
                if (!playing[0] || !dialog.isShowing()) return;
                renderWord.run();
                String currentWord = tokens.get(idx[0]);
                if (idx[0] >= tokens.size() - 1) {
                    playing[0] = false;
                    playBtn.setText(isZh ? "\u25B6 重新播放" : "\u25B6 Replay");
                    return;
                }
                idx[0]++;
                long baseMs = Math.max(70L, 60000L / Math.max(150, wpm[0]));
                float mult = 1.0f;
                if (endsWithHeavyPunct(currentWord)) mult = 1.65f;
                else if (endsWithLightPunct(currentWord)) mult = 1.28f;
                else if (currentWord.length() >= 9) mult = 1.18f;
                handler.postDelayed(tickRef[0], (long) (baseMs * mult));
            };

            seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                    wpm[0] = 150 + p;
                    wpmBadge.setText(wpm[0] + " WPM");
                }
                @Override public void onStartTrackingTouch(SeekBar s) {}
                @Override public void onStopTrackingTouch(SeekBar s) {}
            });

            rewindBtn.setOnClickListener(v -> {
                idx[0] = Math.max(0, idx[0] - 10);
                renderWord.run();
            });

            playBtn.setOnClickListener(v -> {
                if (playing[0]) {
                    playing[0] = false;
                    handler.removeCallbacks(tickRef[0]);
                    playBtn.setText(isZh ? "\u25B6 继续" : "\u25B6 Play");
                } else {
                    if (idx[0] >= tokens.size() - 1) idx[0] = 0;
                    playing[0] = true;
                    playBtn.setText(isZh ? "\u23F8 暂停" : "\u23F8 Pause");
                    handler.post(tickRef[0]);
                }
            });

            dialog.setOnDismissListener(d -> {
                playing[0] = false;
                handler.removeCallbacksAndMessages(null);
            });

            dialog.setContentView(root);
            if (dialog.getWindow() != null) {
                WindowManager.LayoutParams wlp = dialog.getWindow().getAttributes();
                wlp.width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.92f);
                dialog.getWindow().setAttributes(wlp);
            }
            renderWord.run();
            dialog.show();
            handler.postDelayed(tickRef[0], 350);
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private static TextView makeDarkPill(Context ctx, String text, int fill, int textColor) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(textColor);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(Dips.dpToPx(21));
        tv.setBackground(gd);
        return tv;
    }

    /** Highlights the Optimal Recognition Point (ORP) character in vibrant cinnabar red. */
    private static SpannableString highlightOrp(String word) {
        SpannableString ss = new SpannableString(word);
        if (word == null || word.isEmpty()) return ss;
        int len = word.length();
        int orp;
        if (len <= 1) orp = 0;
        else if (len <= 5) orp = 1;
        else if (len <= 9) orp = 2;
        else if (len <= 13) orp = 3;
        else orp = 4;
        if (orp < len) {
            ss.setSpan(new ForegroundColorSpan(0xFFE05A47), orp, orp + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return ss;
    }

    private static List<String> tokenize(String text) {
        List<String> out = new ArrayList<>();
        String[] raw = text.split("\\s+");
        for (String w : raw) {
            if (w.isEmpty()) continue;
            if (isMostlyCjk(w) && w.length() > 4) {
                // Chunk long CJK sentences into 3-char semantic units for smooth RSVP flow
                for (int i = 0; i < w.length(); i += 3) {
                    out.add(w.substring(i, Math.min(w.length(), i + 3)));
                }
            } else {
                out.add(w);
            }
        }
        return out;
    }

    private static boolean isMostlyCjk(String s) {
        int cjk = 0;
        for (int i = 0; i < s.length(); i++) {
            Character.UnicodeBlock b = Character.UnicodeBlock.of(s.charAt(i));
            if (b == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                    || b == Character.UnicodeBlock.HIRAGANA
                    || b == Character.UnicodeBlock.KATAKANA
                    || b == Character.UnicodeBlock.HANGUL_SYLLABLES) {
                cjk++;
            }
        }
        return cjk * 2 >= s.length();
    }

    private static boolean endsWithHeavyPunct(String w) {
        if (w == null || w.isEmpty()) return false;
        char c = w.charAt(w.length() - 1);
        return c == '.' || c == '!' || c == '?' || c == ';' || c == '\u3002' || c == '\uFF01' || c == '\uFF1F';
    }

    private static boolean endsWithLightPunct(String w) {
        if (w == null || w.isEmpty()) return false;
        char c = w.charAt(w.length() - 1);
        return c == ',' || c == ':' || c == '\uFF0C' || c == '\u3001' || c == '\uFF1B';
    }
}
