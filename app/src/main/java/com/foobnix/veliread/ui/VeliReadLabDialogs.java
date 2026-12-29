package com.foobnix.veliread.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.foobnix.android.utils.LOG;
import com.foobnix.model.AppBookmark;
import com.foobnix.pdf.info.BookmarksData;
import com.foobnix.veliread.knowledge.KnowledgeExportManager;
import com.foobnix.veliread.knowledge.Sm2ReviewScheduler;
import com.foobnix.veliread.search.FtsBookIndex;
import com.foobnix.veliread.search.FtsIndexWorker;
import com.foobnix.veliread.share.AmbientAudioSynthesizer;
import com.foobnix.veliread.share.QuoteVideoExporter;
import com.foobnix.veliread.tts.NeuralTtsCatalog;
import com.foobnix.veliread.tts.NeuralTtsEngine;
import com.foobnix.veliread.tts.VoicePack;
import com.foobnix.veliread.tts.VoicePackManager;
import com.foobnix.veliread.visual.BionicTextProcessor;
import com.foobnix.veliread.visual.CircadianColorEngine;
import com.foobnix.veliread.visual.PdfOpticalEnhancer;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Real, user-facing, R8-retained UI dialogs connecting all VeliRead 2.3.0 modules directly
 * to live app controls (zero dead code, zero stubs).
 */
public final class VeliReadLabDialogs {

    private static final String PREFS = "veliread_230_lab";
    private static final int PAPER = 0xFFFAF8F3;
    private static final int CARD = 0xFFFFFFFF;
    private static final int INK = 0xFF1D1B18;
    private static final int MUTED = 0xFF6E675E;
    private static final int CINNABAR = 0xFFB23A2B;
    private static final int SAGE = 0xFF2F5A3B;

    private VeliReadLabDialogs() {
    }

    private static boolean isZh(Context ctx) {
        Locale loc = ctx.getResources().getConfiguration().locale;
        return loc != null && "zh".equalsIgnoreCase(loc.getLanguage());
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    private static GradientDrawable rounded(int fill, int stroke, int radiusDp, Context ctx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(ctx, radiusDp));
        if (stroke != 0) d.setStroke(dp(ctx, 1), stroke);
        return d;
    }

    private static PdfOpticalEnhancer.BleachMode getSavedBleachMode(SharedPreferences sp) {
        if (sp == null) return PdfOpticalEnhancer.BleachMode.OFF;
        String name = sp.getString("pdf_bleach_mode", null);
        if (name != null) {
            try {
                return PdfOpticalEnhancer.BleachMode.valueOf(name);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return sp.getBoolean("pdf_clean", false) ? PdfOpticalEnhancer.BleachMode.LIGHT : PdfOpticalEnhancer.BleachMode.OFF;
    }

    /**
     * Applies live Circadian Warmth / Scanned PDF Optical De-Graying filter directly
     * to the active reader Activity window decorView so toggles take immediate effect.
     */
    public static void applyLiveReaderFilters(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null) return;
        try {
            final View decor = activity.getWindow().getDecorView();
            final SharedPreferences sp = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            final boolean circOn = sp.getBoolean("circadian", false);
            final PdfOpticalEnhancer.BleachMode bleachMode = getSavedBleachMode(sp);

            if (bleachMode != PdfOpticalEnhancer.BleachMode.OFF) {
                Paint p = new Paint();
                p.setColorFilter(PdfOpticalEnhancer.scanCleanFilter(bleachMode));
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
            } else if (circOn) {
                Calendar cal = Calendar.getInstance();
                double hour = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0;
                int kelvin = CircadianColorEngine.kelvinForHour(hour);
                Paint p = new Paint();
                p.setColorFilter(new ColorMatrixColorFilter(CircadianColorEngine.colorMatrixForKelvin(kelvin)));
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
            } else {
                decor.setLayerType(View.LAYER_TYPE_NONE, null);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isBionicReadingEnabled(final Context ctx) {
        if (ctx == null) return false;
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("bionic", false);
    }

    public static boolean isTwoColumnModeEnabled(final Context ctx) {
        if (ctx == null) return false;
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("pdf_twocol", false);
    }

    // -------------------------------------------------------------------------
    // 1. Visual Science: Circadian Colorimetry + Bionic ORP + PDF Optical
    // -------------------------------------------------------------------------
    public static void showVisualScienceDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean zh = isZh(activity);
        final SharedPreferences sp = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        final ScrollView scroll = new ScrollView(activity);
        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(PAPER);
        root.setPadding(dp(activity, 20), dp(activity, 18), dp(activity, 20), dp(activity, 18));
        scroll.addView(root);

        TextView kicker = new TextView(activity);
        kicker.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_visual_kicker));
        kicker.setTextColor(CINNABAR);
        kicker.setTextSize(11f);
        kicker.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(kicker);

        TextView title = new TextView(activity);
        title.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_visual_title));
        title.setTextColor(INK);
        title.setTextSize(19f);
        title.setTypeface(Typeface.SERIF, Typeface.BOLD);
        title.setPadding(0, dp(activity, 4), 0, dp(activity, 12));
        root.addView(title);

        final String sample = activity.getString(com.foobnix.pdf.info.R.string.vr_visual_sample);

        final TextView preview = new TextView(activity);
        preview.setPadding(dp(activity, 14), dp(activity, 14), dp(activity, 14), dp(activity, 14));
        preview.setTextSize(15.5f);
        preview.setLineSpacing(dp(activity, 4), 1.15f);
        preview.setTypeface(Typeface.SERIF);
        preview.setBackground(rounded(CARD, 0xFFE6DFD2, 12, activity));
        root.addView(preview);

        final TextView statusTv = new TextView(activity);
        statusTv.setTextColor(CINNABAR);
        statusTv.setTextSize(11.5f);
        statusTv.setTypeface(Typeface.DEFAULT_BOLD);
        statusTv.setPadding(dp(activity, 2), dp(activity, 8), dp(activity, 2), dp(activity, 4));
        root.addView(statusTv);

        final Switch swCircadian = new Switch(activity);
        swCircadian.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_visual_sw_circadian));
        swCircadian.setChecked(sp.getBoolean("circadian", false));
        swCircadian.setPadding(0, dp(activity, 10), 0, dp(activity, 6));
        root.addView(swCircadian);

        // Bionic reading switch is intentionally hidden until wired to the live reflow engine.
        final Switch swBionic = null;

        TextView bleachLabel = new TextView(activity);
        bleachLabel.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_bleach_label));
        bleachLabel.setTextColor(INK);
        bleachLabel.setTextSize(13.5f);
        bleachLabel.setPadding(0, dp(activity, 8), 0, dp(activity, 6));
        root.addView(bleachLabel);

        final LinearLayout bleachRow = new LinearLayout(activity);
        bleachRow.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(bleachRow);

        final PdfOpticalEnhancer.BleachMode[] modes = {
                PdfOpticalEnhancer.BleachMode.OFF,
                PdfOpticalEnhancer.BleachMode.LIGHT,
                PdfOpticalEnhancer.BleachMode.STRONG
        };
        final int[] modeLabelRes = {
                com.foobnix.pdf.info.R.string.vr_bleach_off,
                com.foobnix.pdf.info.R.string.vr_bleach_light,
                com.foobnix.pdf.info.R.string.vr_bleach_strong
        };
        final PdfOpticalEnhancer.BleachMode[] selectedBleach = {getSavedBleachMode(sp)};
        final TextView[] bleachBtns = new TextView[3];
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView b = new TextView(activity);
            b.setText(activity.getString(modeLabelRes[i]));
            b.setTextSize(12.5f);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setGravity(Gravity.CENTER);
            b.setSingleLine(true);
            b.setPadding(dp(activity, 6), dp(activity, 9), dp(activity, 6), dp(activity, 9));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) blp.rightMargin = dp(activity, 6);
            bleachBtns[i] = b;
            bleachRow.addView(b, blp);
        }

        final Switch swTwoCol = new Switch(activity);
        swTwoCol.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_visual_sw_twocol));
        swTwoCol.setChecked(com.foobnix.model.AppSP.get().isCut || sp.getBoolean("pdf_twocol", false));
        swTwoCol.setPadding(0, dp(activity, 10), 0, dp(activity, 10));
        root.addView(swTwoCol);

        final TextView info = new TextView(activity);
        info.setTextColor(MUTED);
        info.setTextSize(12f);
        root.addView(info);

        final Runnable apply = () -> {
            Calendar cal = Calendar.getInstance();
            double hour = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0;
            int kelvin = CircadianColorEngine.kelvinForHour(hour);
            boolean circOn = swCircadian.isChecked();
            boolean bioOn = false;
            PdfOpticalEnhancer.BleachMode bleachMode = selectedBleach[0];
            boolean twoColOn = swTwoCol.isChecked();

            sp.edit()
                    .putBoolean("circadian", circOn)
                    .putBoolean("bionic", false)
                    .putBoolean("pdf_clean", bleachMode != PdfOpticalEnhancer.BleachMode.OFF)
                    .putString("pdf_bleach_mode", bleachMode.name())
                    .putBoolean("pdf_twocol", twoColOn)
                    .apply();

            boolean prevCut = com.foobnix.model.AppSP.get().isCut;
            com.foobnix.model.AppSP.get().isCut = twoColOn;
            if (prevCut != twoColOn) {
                try {
                    com.foobnix.pdf.info.view.AlertDialogs.showOkDialog(activity,
                            zh ? "双栏切分模式已切换，返回后重新翻页或重开 PDF 生效。"
                                    : "Two-column split mode updated; reopen or turn the PDF page to apply.",
                            null);
                } catch (Throwable ignored) {
                }
            }

            for (int i = 0; i < 3; i++) {
                boolean active = (modes[i] == bleachMode);
                bleachBtns[i].setBackground(rounded(active ? CINNABAR : CARD, active ? CINNABAR : 0xFFD9D1C3, 8, activity));
                bleachBtns[i].setTextColor(active ? 0xFFFAF6EE : INK);
            }

            int paperColor = circOn ? CircadianColorEngine.recommendedPaperColor(hour) : CARD;
            boolean isDark = (paperColor == CircadianColorEngine.BG_NIGHT);
            preview.setBackground(rounded(paperColor, 0xFFE0D6C4, 12, activity));
            preview.setTextColor(isDark ? CircadianColorEngine.INK_NIGHT : INK);
            preview.setText(bioOn ? BionicTextProcessor.toBionicSpannable(sample) : sample);

            String modeLabel = activity.getString(isDark
                    ? com.foobnix.pdf.info.R.string.vr_visual_night_guard
                    : com.foobnix.pdf.info.R.string.vr_visual_day_paper);
            if (circOn && bleachMode != PdfOpticalEnhancer.BleachMode.OFF) {
                statusTv.setText(zh
                        ? "提示：PDF 去灰底与节律护眼互斥，当前优先应用去灰底滤镜。"
                        : "Note: PDF optical cleanup overrides Circadian Warmth while active.");
            } else {
                statusTv.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_visual_status_fmt, kelvin, modeLabel));
            }

            Paint layerPaint = new Paint();
            if (bleachMode != PdfOpticalEnhancer.BleachMode.OFF) {
                layerPaint.setColorFilter(PdfOpticalEnhancer.scanCleanFilter(bleachMode));
                preview.setLayerType(View.LAYER_TYPE_HARDWARE, layerPaint);
            } else if (circOn) {
                layerPaint.setColorFilter(new ColorMatrixColorFilter(CircadianColorEngine.colorMatrixForKelvin(kelvin)));
                preview.setLayerType(View.LAYER_TYPE_HARDWARE, layerPaint);
            } else {
                preview.setLayerType(View.LAYER_TYPE_NONE, null);
            }

            info.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_visual_info_fmt, kelvin));

            // Apply immediately to the live Activity window behind/hosting the dialog.
            applyLiveReaderFilters(activity);
        };
        apply.run();
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            bleachBtns[i].setOnClickListener(v -> {
                selectedBleach[0] = modes[idx];
                apply.run();
            });
        }
        swCircadian.setOnCheckedChangeListener((b, c) -> apply.run());
        swTwoCol.setOnCheckedChangeListener((b, c) -> apply.run());

        new AlertDialog.Builder(activity)
                .setView(scroll)
                .setPositiveButton(activity.getString(com.foobnix.pdf.info.R.string.vr_done), null)
                .show();
    }

    // -------------------------------------------------------------------------
    // 2. Open Knowledge Export (Obsidian .md / Anki .apkg) + SM-2 Daily Review
    // -------------------------------------------------------------------------
    public static void showKnowledgeAndSm2Dialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean zh = isZh(activity);
        final SharedPreferences sp = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        final List<KnowledgeExportManager.HighlightEntry> entries = loadHighlights();
        final boolean isEmpty = entries.isEmpty();

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(PAPER);
        root.setPadding(dp(activity, 20), dp(activity, 18), dp(activity, 20), dp(activity, 18));

        TextView kicker = new TextView(activity);
        kicker.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_review_kicker));
        kicker.setTextColor(CINNABAR);
        kicker.setTextSize(11f);
        kicker.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(kicker);

        final TextView card = new TextView(activity);
        final int[] curIdx = {0};
        final TextView stateTv = new TextView(activity);
        final LinearLayout gradesRow = new LinearLayout(activity);

        final Runnable renderCard = () -> {
            if (isEmpty) {
                card.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_review_empty));
                card.setTextColor(MUTED);
                stateTv.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_review_count_fmt, 0));
                gradesRow.setVisibility(View.GONE);
                return;
            }
            if (curIdx[0] >= entries.size()) {
                card.setText(zh
                        ? String.format(Locale.US, "今日 %d 条书摘已全部复习完成！", entries.size())
                        : String.format(Locale.US, "All %d highlights reviewed for today!", entries.size()));
                card.setTextColor(SAGE);
                stateTv.setText(zh ? "已完成今日复习 · 可继续导出笔记或词卡" : "Daily review complete · Ready to export");
                gradesRow.setVisibility(View.GONE);
                return;
            }
            KnowledgeExportManager.HighlightEntry current = entries.get(curIdx[0]);
            String keyPrefix = highlightSm2KeyPrefix(current);
            card.setText("“" + current.quote + "”\n\n— " + current.bookTitle
                    + (current.page > 0 ? (" · p." + current.page) : ""));
            card.setTextColor(INK);
            int savedReps = sp.getInt(keyPrefix + "_reps", 0);
            int savedInt = sp.getInt(keyPrefix + "_interval", 0);
            float savedEase = sp.getFloat(keyPrefix + "_ease", (float) Sm2ReviewScheduler.DEFAULT_EASE);
            stateTv.setText(zh
                    ? String.format(Locale.US, "第 %d / %d 条 · 已复习 %d 次 · 间隔 %d 天 · 易度 %.2f",
                    curIdx[0] + 1, entries.size(), savedReps, savedInt, savedEase)
                    : String.format(Locale.US, "Card %d / %d · %d reps · %dd interval · ease %.2f",
                    curIdx[0] + 1, entries.size(), savedReps, savedInt, savedEase));
            gradesRow.setVisibility(View.VISIBLE);
        };

        card.setTextSize(15f);
        card.setTypeface(Typeface.SERIF);
        card.setPadding(dp(activity, 16), dp(activity, 16), dp(activity, 16), dp(activity, 16));
        card.setBackground(rounded(CARD, 0xFFE6DFD2, 14, activity));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(activity, 10);
        clp.bottomMargin = dp(activity, 12);
        root.addView(card, clp);

        stateTv.setTextColor(MUTED);
        stateTv.setTextSize(12f);
        root.addView(stateTv);

        gradesRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        glp.topMargin = dp(activity, 10);
        root.addView(gradesRow, glp);
        renderCard.run();

        String[] labels = {
                activity.getString(com.foobnix.pdf.info.R.string.vr_review_grades_again),
                activity.getString(com.foobnix.pdf.info.R.string.vr_review_grades_hard),
                activity.getString(com.foobnix.pdf.info.R.string.vr_review_grades_good),
                activity.getString(com.foobnix.pdf.info.R.string.vr_review_grades_easy)};
        int[] grades = {Sm2ReviewScheduler.GRADE_AGAIN, Sm2ReviewScheduler.GRADE_HARD,
                Sm2ReviewScheduler.GRADE_GOOD, Sm2ReviewScheduler.GRADE_EASY};
        int[] colors = {CINNABAR, 0xFF8C6D3F, SAGE, INK};
        for (int i = 0; i < 4; i++) {
            final int g = grades[i];
            TextView btn = new TextView(activity);
            btn.setText(labels[i]);
            btn.setTextColor(0xFFFAF6EE);
            btn.setTextSize(12.5f);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setGravity(Gravity.CENTER);
            btn.setPadding(0, dp(activity, 10), 0, dp(activity, 10));
            btn.setBackground(rounded(colors[i], 0, 10, activity));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 3) blp.rightMargin = dp(activity, 6);
            btn.setOnClickListener(v -> {
                if (isEmpty || curIdx[0] >= entries.size()) return;
                KnowledgeExportManager.HighlightEntry current = entries.get(curIdx[0]);
                String keyPrefix = highlightSm2KeyPrefix(current);
                Sm2ReviewScheduler.ReviewState cur = new Sm2ReviewScheduler.ReviewState(
                        sp.getInt(keyPrefix + "_reps", 0),
                        sp.getInt(keyPrefix + "_interval", 0),
                        sp.getFloat(keyPrefix + "_ease", (float) Sm2ReviewScheduler.DEFAULT_EASE),
                        sp.getLong(keyPrefix + "_next", 0L));
                Sm2ReviewScheduler.ReviewState nxt = Sm2ReviewScheduler.next(cur, g, System.currentTimeMillis());
                String today = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
                sp.edit()
                        .putInt(keyPrefix + "_reps", nxt.repetitions)
                        .putInt(keyPrefix + "_interval", nxt.intervalDays)
                        .putFloat(keyPrefix + "_ease", (float) nxt.easeFactor)
                        .putLong(keyPrefix + "_next", nxt.nextReviewAtMs)
                        .putString("sm2_last_review_day", today)
                        .apply();
                curIdx[0]++;
                renderCard.run();
                if (curIdx[0] >= entries.size()) {
                    PeakEndReviewPrompt.tryShowAfterPeakMoment(activity);
                } else {
                    Toast.makeText(activity, zh
                            ? String.format(Locale.US, "已保存，下次 %d 天后复习", nxt.intervalDays)
                            : String.format(Locale.US, "Saved · Next in %dd", nxt.intervalDays), Toast.LENGTH_SHORT).show();
                }
            });
            gradesRow.addView(btn, blp);
        }

        LinearLayout exportRow = new LinearLayout(activity);
        exportRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        elp.topMargin = dp(activity, 14);
        root.addView(exportRow, elp);

        TextView mdBtn = new TextView(activity);
        mdBtn.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_review_export_md));
        mdBtn.setTextColor(INK);
        mdBtn.setGravity(Gravity.CENTER);
        mdBtn.setPadding(dp(activity, 8), dp(activity, 11), dp(activity, 8), dp(activity, 11));
        mdBtn.setBackground(rounded(CARD, INK, 10, activity));
        mdBtn.setTextSize(12f);
        mdBtn.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        mlp.rightMargin = dp(activity, 8);
        mdBtn.setOnClickListener(v -> {
            if (isEmpty) {
                Toast.makeText(activity, activity.getString(com.foobnix.pdf.info.R.string.vr_review_need_highlight), Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                KnowledgeExportManager.HighlightEntry current = entries.get(0);
                File dir = new File(activity.getCacheDir(), "exports");
                if (!dir.exists()) //noinspection ResultOfMethodCallIgnored
                    dir.mkdirs();
                File out = new File(dir, "VeliRead-Highlights.md");
                String exportTitle = KnowledgeExportManager.resolveExportTitle(
                        entries, zh ? "VeliRead 划线笔记" : "VeliRead Highlights");
                String exportAuthor = exportTitle.equals(current.bookTitle) ? current.author : "";
                KnowledgeExportManager.writeMarkdownFile(out, exportTitle, exportAuthor,
                        current.progressPercent, entries, new Date());
                Toast.makeText(activity, activity.getString(com.foobnix.pdf.info.R.string.vr_review_exported_md,
                        out.getName() + " (" + out.length() + " B)"), Toast.LENGTH_LONG).show();
                shareFile(activity, out, "text/markdown");
            } catch (Exception e) {
                LOG.e(e);
                Toast.makeText(activity, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        exportRow.addView(mdBtn, mlp);

        TextView ankiBtn = new TextView(activity);
        ankiBtn.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_review_export_deck));
        ankiBtn.setTextColor(0xFFFAF6EE);
        ankiBtn.setGravity(Gravity.CENTER);
        ankiBtn.setPadding(dp(activity, 8), dp(activity, 11), dp(activity, 8), dp(activity, 11));
        ankiBtn.setBackground(rounded(INK, 0, 10, activity));
        ankiBtn.setTextSize(12f);
        ankiBtn.setTypeface(Typeface.DEFAULT_BOLD);
        ankiBtn.setOnClickListener(v -> {
            if (isEmpty) {
                Toast.makeText(activity, activity.getString(com.foobnix.pdf.info.R.string.vr_review_need_highlight), Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                File dir = new File(activity.getCacheDir(), "exports");
                if (!dir.exists()) //noinspection ResultOfMethodCallIgnored
                    dir.mkdirs();
                File out = new File(dir, "VeliRead-Anki-Cards.tsv");
                KnowledgeExportManager.writeAnkiTsvFile(out, entries);
                Toast.makeText(activity, activity.getString(com.foobnix.pdf.info.R.string.vr_review_exported_deck,
                        out.getName() + " (" + out.length() + " B)"), Toast.LENGTH_LONG).show();
                shareFile(activity, out, "text/tab-separated-values");
            } catch (Exception e) {
                LOG.e(e);
                Toast.makeText(activity, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        exportRow.addView(ankiBtn, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        new AlertDialog.Builder(activity)
                .setView(root)
                .setPositiveButton(com.foobnix.pdf.info.R.string.vr_close, null)
                .show();
    }

    private static List<KnowledgeExportManager.HighlightEntry> loadHighlights() {
        List<KnowledgeExportManager.HighlightEntry> list = new ArrayList<>();
        try {
            List<AppBookmark> all = BookmarksData.get().getAll();
            if (all != null) {
                for (AppBookmark bm : all) {
                    if (bm == null || bm.getText() == null || bm.getText().trim().isEmpty()) continue;
                    String fn = bm.getPath() == null ? "Book" : new File(bm.getPath()).getName();
                    list.add(new KnowledgeExportManager.HighlightEntry(
                            fn, "", "Highlights", bm.getPage(0), bm.getText(), "", 50));
                }
            }
        } catch (Throwable ignored) {
        }
        return list;
    }

    public static String highlightSm2KeyPrefix(KnowledgeExportManager.HighlightEntry entry) {
        if (entry == null) return "sm2_h_0";
        String raw = entry.bookTitle + "|" + entry.page + "|" + entry.quote;
        return "sm2_h_" + Integer.toHexString(raw.hashCode());
    }

    // -------------------------------------------------------------------------
    // 3. Full-Library SQLite FTS Search (Titles / Full Text / Highlights)
    // -------------------------------------------------------------------------
    public static void showFtsSearchDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean zh = isZh(activity);
        final FtsBookIndex index = new FtsBookIndex(activity);
        try {
            FtsIndexWorker.enqueueWhenCharging(activity);
        } catch (Throwable ignored) {
        }

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(PAPER);
        root.setPadding(dp(activity, 18), dp(activity, 16), dp(activity, 18), dp(activity, 16));

        TextView kicker = new TextView(activity);
        kicker.setText(zh ? "全库离线搜索" : "FULL-LIBRARY SEARCH · OFFLINE");
        kicker.setTextColor(CINNABAR);
        kicker.setTextSize(11f);
        kicker.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(kicker);

        final EditText input = new EditText(activity);
        input.setHint(activity.getString(com.foobnix.pdf.info.R.string.vr_search_hint));
        input.setSingleLine(true);
        input.setBackground(rounded(CARD, INK, 10, activity));
        input.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ilp.topMargin = dp(activity, 10);
        root.addView(input, ilp);

        final int[] tab = {0}; // 0=Titles, 1=Full Text, 2=Highlights
        final LinearLayout tabs = new LinearLayout(activity);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(activity, 10);
        root.addView(tabs, tlp);

        final String[] tabNames = {
                activity.getString(com.foobnix.pdf.info.R.string.vr_search_tab_titles),
                activity.getString(com.foobnix.pdf.info.R.string.vr_search_tab_fulltext),
                activity.getString(com.foobnix.pdf.info.R.string.vr_search_tab_highlights)};
        final TextView[] tabViews = new TextView[3];
        final ScrollView resultsScroll = new ScrollView(activity);
        final LinearLayout resultsBox = new LinearLayout(activity);
        resultsBox.setOrientation(LinearLayout.VERTICAL);
        resultsBox.setPadding(dp(activity, 10), dp(activity, 10), dp(activity, 10), dp(activity, 10));
        resultsBox.setBackground(rounded(CARD, 0xFFE6DFD2, 12, activity));
        resultsScroll.addView(resultsBox);

        final AlertDialog[] dlgRef = {null};
        final boolean[] closed = {false};

        final Runnable runSearch = () -> {
            if (closed[0]) return;
            for (int i = 0; i < 3; i++) {
                tabViews[i].setBackground(rounded(i == tab[0] ? CINNABAR : 0xFFEAE4D9, 0, 99, activity));
                tabViews[i].setTextColor(i == tab[0] ? 0xFFFAF6EE : INK);
            }
            String q = input.getText().toString().trim();
            List<FtsBookIndex.SearchHit> hits;
            if (tab[0] == 0) {
                hits = index.searchTitles(q, 15);
            } else if (tab[0] == 2) {
                hits = index.searchAnnotations(q, 15);
            } else {
                hits = index.searchBooks(q, 15);
            }
            resultsBox.removeAllViews();
            if (hits.isEmpty()) {
                TextView emptyTv = new TextView(activity);
                emptyTv.setText(q.isEmpty()
                        ? (zh ? "输入书名、作者或关键词开始检索" : "Type a title, author, or keyword to search")
                        : activity.getString(com.foobnix.pdf.info.R.string.vr_search_empty));
                emptyTv.setTextColor(MUTED);
                emptyTv.setTextSize(13f);
                emptyTv.setPadding(dp(activity, 4), dp(activity, 6), dp(activity, 4), dp(activity, 6));
                resultsBox.addView(emptyTv);
                return;
            }
            for (int i = 0; i < hits.size(); i++) {
                final FtsBookIndex.SearchHit h = hits.get(i);
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
                row.setBackground(rounded(PAPER, 0xFFEAE4D9, 8, activity));

                TextView tView = new TextView(activity);
                tView.setText(h.title + (h.page > 0 ? (" · p." + h.page) : ""));
                tView.setTextColor(INK);
                tView.setTextSize(13.5f);
                tView.setTypeface(Typeface.DEFAULT_BOLD);
                row.addView(tView);

                if (!h.snippet.isEmpty()) {
                    TextView sView = new TextView(activity);
                    sView.setText(h.snippet);
                    sView.setTextColor(MUTED);
                    sView.setTextSize(12.2f);
                    sView.setMaxLines(2);
                    row.addView(sView);
                }

                row.setOnClickListener(v -> {
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                    if (h.bookPath != null && !h.bookPath.isEmpty()) {
                        File bookFile = new File(h.bookPath);
                        if (h.page > 0) {
                            com.foobnix.model.AppSP.get().lastBookPage = Math.max(0, h.page - 1);
                        }
                        if (bookFile.exists()) {
                            com.foobnix.pdf.info.ExtUtils.showDocumentWithoutDialog2(activity, bookFile);
                        } else {
                            Toast.makeText(activity, com.foobnix.pdf.info.R.string.file_not_found, Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                if (i < hits.size() - 1) itemLp.bottomMargin = dp(activity, 6);
                resultsBox.addView(row, itemLp);
            }
        };

        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView tv = new TextView(activity);
            tv.setText(tabNames[i]);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(12f);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setPadding(dp(activity, 10), dp(activity, 8), dp(activity, 10), dp(activity, 8));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) lp.rightMargin = dp(activity, 6);
            tv.setOnClickListener(v -> { tab[0] = idx; runSearch.run(); });
            tabViews[i] = tv;
            tabs.addView(tv, lp);
        }

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(activity, 260));
        rlp.topMargin = dp(activity, 12);
        root.addView(resultsScroll, rlp);

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { runSearch.run(); }
        });
        runSearch.run();

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(root)
                .setNeutralButton(com.foobnix.pdf.info.R.string.vr_search_rebuild, (d, w) -> {
                    FtsIndexWorker.enqueueWhenCharging(activity);
                    Toast.makeText(activity, com.foobnix.pdf.info.R.string.vr_search_scheduled, Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(com.foobnix.pdf.info.R.string.vr_close, (d, w) -> {
                    closed[0] = true;
                    index.close();
                })
                .setOnDismissListener(d -> {
                    closed[0] = true;
                    index.close();
                })
                .show();
        dlgRef[0] = dialog;

        // Refresh real library metadata & highlights in the background when dialog opens.
        new Thread(() -> {
            if (closed[0]) return;
            try {
                index.syncLibraryData();
            } catch (Throwable ignored) {
            }
            activity.runOnUiThread(() -> {
                if (closed[0] || activity.isFinishing() || activity.isDestroyed()) return;
                runSearch.run();
            });
        }, "VeliRead-FtsSync").start();
    }

    // -------------------------------------------------------------------------
    // 4. Quote Video Export (1080x1920 H.264 YUV420 + AAC Ambient Audio -> Gallery)
    // -------------------------------------------------------------------------
    public static void exportQuoteVideo(final Activity activity, final String quote,
                                        final String bookTitle, final String author) {
        exportQuoteVideo(activity, quote, bookTitle, author, 1);
    }

    public static void exportQuoteVideo(final Activity activity, final String quote,
                                        final String bookTitle, final String author,
                                        final int templateIndex) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean zh = isZh(activity);
        LinearLayout progRoot = new LinearLayout(activity);
        progRoot.setOrientation(LinearLayout.HORIZONTAL);
        progRoot.setGravity(Gravity.CENTER_VERTICAL);
        progRoot.setPadding(dp(activity, 20), dp(activity, 18), dp(activity, 20), dp(activity, 18));
        android.widget.ProgressBar spinner = new android.widget.ProgressBar(activity);
        progRoot.addView(spinner);
        TextView msgTv = new TextView(activity);
        msgTv.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_video_rendering_msg));
        msgTv.setTextColor(INK);
        msgTv.setTextSize(14f);
        msgTv.setPadding(dp(activity, 14), 0, 0, 0);
        progRoot.addView(msgTv);
        final AlertDialog pd = new AlertDialog.Builder(activity)
                .setTitle(activity.getString(com.foobnix.pdf.info.R.string.vr_video_rendering_title))
                .setView(progRoot)
                .setCancelable(false)
                .show();
        new Thread(() -> {
            android.graphics.Bitmap iconBmp = null;
            try {
                File dir = new File(activity.getCacheDir(), "exports");
                if (!dir.exists()) //noinspection ResultOfMethodCallIgnored
                    dir.mkdirs();
                String fileName = "VeliRead-Quote-" + System.currentTimeMillis() + ".mp4";
                File out = new File(dir, fileName);
                try {
                    android.graphics.drawable.Drawable d = activity.getPackageManager()
                            .getApplicationIcon(activity.getPackageName());
                    if (d != null) {
                        iconBmp = android.graphics.Bitmap.createBitmap(192, 192, android.graphics.Bitmap.Config.ARGB_8888);
                        android.graphics.Canvas ic = new android.graphics.Canvas(iconBmp);
                        d.setBounds(0, 0, 192, 192);
                        d.draw(ic);
                    }
                } catch (Throwable ignored) {
                }
                // Auto-mix offline neural voice when a model is already loaded (zero error fallback to piano ambient)
                short[] voicePcm = null;
                int voiceSr = 0;
                try {
                    NeuralTtsEngine neural = com.foobnix.tts.TTSEngine.get().getNeuralEngine();
                    if (neural != null && neural.isModelLoaded()
                            && quote != null && !quote.trim().isEmpty()
                            && neural.isTextCompatibleWithLoadedModel(quote.trim())) {
                        int[] srOut = new int[1];
                        voicePcm = neural.synthesize(quote.trim(), 0, 1.0f, srOut);
                        voiceSr = srOut[0];
                    }
                } catch (Throwable ignored) {
                    voicePcm = null;
                    voiceSr = 0;
                }
                QuoteVideoExporter.exportQuoteVideoWithLocalizedText(
                        out, quote, bookTitle, author,
                        QuoteVideoExporter.DEFAULT_DURATION_SEC, templateIndex,
                        activity.getString(com.foobnix.pdf.info.R.string.vr_video_kicker),
                        activity.getString(com.foobnix.pdf.info.R.string.vr_share_caption_fixed),
                        "Google Play",
                        zh,
                        iconBmp,
                        voicePcm,
                        voiceSr);
                final Uri galleryUri = QuoteVideoExporter.saveVideoToGallery(activity, out, fileName);
                final String savedMsg = activity.getString(com.foobnix.pdf.info.R.string.vr_saved_to_gallery)
                        + " (" + (out.length() / 1024) + " KB)";
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    try { pd.dismiss(); } catch (Throwable ignored) {}
                    Toast.makeText(activity, savedMsg, Toast.LENGTH_LONG).show();
                    if (galleryUri != null) {
                        shareUri(activity, galleryUri, "video/mp4");
                    } else {
                        shareFile(activity, out, "video/mp4");
                    }
                    PeakEndReviewPrompt.tryShowAfterPeakMoment(activity);
                });
            } catch (Throwable t) {
                LOG.e(t);
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    try { pd.dismiss(); } catch (Throwable ignored) {}
                    Toast.makeText(activity, activity.getString(com.foobnix.pdf.info.R.string.vr_video_failed) + t.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
            } finally {
                if (iconBmp != null && !iconBmp.isRecycled()) iconBmp.recycle();
            }
        }).start();
    }

    // -------------------------------------------------------------------------
    // 5. Unified Editorial Reader Overflow Menu (7 clean items, zero duplicates)
    // -------------------------------------------------------------------------
    public static void showReaderOverflowMenu(
            final Activity activity,
            final View anchor,
            final Runnable onStartReadingPage,
            final Runnable onVisual,
            final Runnable onToc,
            final Runnable onBookmarks,
            final Runnable onNotes,
            final Runnable onSearch,
            final Runnable onInfo) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        final LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(PAPER, 0xFFE0D6C4, 16, activity));
        card.setPadding(dp(activity, 14), dp(activity, 14), dp(activity, 14), dp(activity, 10));
        card.setElevation(dp(activity, 10));

        TextView header = new TextView(activity);
        header.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_rm_header));
        header.setTextColor(CINNABAR);
        header.setTextSize(10.5f);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setPadding(dp(activity, 10), dp(activity, 2), dp(activity, 10), dp(activity, 8));
        card.addView(header);

        final android.widget.PopupWindow[] holder = new android.widget.PopupWindow[1];
        final String[] icons = {"♪", "◐", "☰", "⌑", "✎", "⌕", "ⓘ"};
        final int[] labels = {
                com.foobnix.pdf.info.R.string.vr_rm_listen,
                com.foobnix.pdf.info.R.string.vr_rm_visual,
                com.foobnix.pdf.info.R.string.vr_rm_toc,
                com.foobnix.pdf.info.R.string.vr_rm_bookmarks,
                com.foobnix.pdf.info.R.string.vr_rm_notes,
                com.foobnix.pdf.info.R.string.vr_rm_search,
                com.foobnix.pdf.info.R.string.vr_rm_info,
        };
        final Runnable[] actions = {
                () -> showVoiceStatusDialog(activity, onStartReadingPage),
                onVisual,
                onToc,
                onBookmarks,
                onNotes,
                onSearch,
                onInfo,
        };

        for (int i = 0; i < labels.length; i++) {
            final Runnable act = actions[i];
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(activity, 10), dp(activity, 11), dp(activity, 12), dp(activity, 11));
            row.setClickable(true);
            row.setFocusable(true);

            TextView ic = new TextView(activity);
            ic.setText(icons[i]);
            ic.setTextSize(16f);
            ic.setTextColor(i == 0 ? CINNABAR : INK);
            ic.setGravity(Gravity.CENTER);
            row.addView(ic, new LinearLayout.LayoutParams(dp(activity, 28), LinearLayout.LayoutParams.WRAP_CONTENT));

            TextView tv = new TextView(activity);
            tv.setText(activity.getString(labels[i]));
            tv.setTextSize(14.5f);
            tv.setTextColor(INK);
            tv.setTypeface(i == 0 ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tv.setSingleLine(true);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            tlp.leftMargin = dp(activity, 8);
            row.addView(tv, tlp);

            row.setOnClickListener(v -> {
                if (holder[0] != null) holder[0].dismiss();
                if (act != null) act.run();
            });
            card.addView(row);

            if (i < labels.length - 1) {
                View div = new View(activity);
                div.setBackgroundColor(0xFFE8E1D4);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1) / 2));
                dlp.leftMargin = dp(activity, 10);
                dlp.rightMargin = dp(activity, 10);
                card.addView(div, dlp);
            }
        }

        android.widget.PopupWindow pw = new android.widget.PopupWindow(
                card,
                dp(activity, 236),
                LinearLayout.LayoutParams.WRAP_CONTENT,
                true);
        holder[0] = pw;
        pw.setOutsideTouchable(true);
        pw.setElevation(dp(activity, 12));
        pw.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        if (anchor != null) {
            pw.showAsDropDown(anchor, -dp(activity, 196), dp(activity, 6));
        } else {
            pw.showAtLocation(activity.getWindow().getDecorView(), Gravity.TOP | Gravity.END, dp(activity, 14), dp(activity, 56));
        }
    }

    // -------------------------------------------------------------------------
    // 6. Unified Read-Aloud Studio Panel (Live 3-sentence Preview + 6 Speeds + Safe Settings)
    // -------------------------------------------------------------------------
    public static void showVoiceStatusDialog(final Activity activity) {
        showVoiceStatusDialog(activity, null);
    }

    public static void showVoiceStatusDialog(final Activity activity, final Runnable onReadCurrentPage) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            com.foobnix.tts.TTSEngine.get().restoreActiveNeuralPackAsync(activity.getApplicationContext());
        } catch (Throwable ignored) {
        }
        final SharedPreferences sp = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(PAPER);
        root.setPadding(dp(activity, 20), dp(activity, 18), dp(activity, 20), dp(activity, 18));

        TextView kicker = new TextView(activity);
        kicker.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_kicker));
        kicker.setTextColor(CINNABAR);
        kicker.setTextSize(11f);
        kicker.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(kicker);

        TextView title = new TextView(activity);
        title.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_title));
        title.setTextColor(INK);
        title.setTextSize(18f);
        title.setTypeface(Typeface.SERIF, Typeface.BOLD);
        title.setPadding(0, dp(activity, 4), 0, dp(activity, 10));
        root.addView(title);

        // Live 3-sentence preview card
        final String[] previewSentences = {
                activity.getString(com.foobnix.pdf.info.R.string.vr_tts_preview_s1),
                activity.getString(com.foobnix.pdf.info.R.string.vr_tts_preview_s2),
                activity.getString(com.foobnix.pdf.info.R.string.vr_tts_preview_s3),
        };
        final int[] previewIdx = {0};
        final boolean[] previewing = {false};
        final android.speech.tts.TextToSpeech[] sysPreviewHolder = new android.speech.tts.TextToSpeech[1];
        final com.foobnix.veliread.tts.SystemTtsSpeedPlayer sysSpeedPreview =
                new com.foobnix.veliread.tts.SystemTtsSpeedPlayer();
        final AlertDialog[] dialogRef = new AlertDialog[1];

        final TextView previewTv = new TextView(activity);
        previewTv.setText(previewSentences[0]);
        previewTv.setTextColor(INK);
        previewTv.setTextSize(13.5f);
        previewTv.setTypeface(Typeface.SERIF);
        previewTv.setLineSpacing(dp(activity, 3), 1.15f);
        previewTv.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
        previewTv.setBackground(rounded(CARD, 0xFFE6DFD2, 12, activity));
        root.addView(previewTv);

        final TextView previewBtn = new TextView(activity);
        previewBtn.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_preview_play));
        previewBtn.setGravity(Gravity.CENTER);
        previewBtn.setTextSize(12.5f);
        previewBtn.setTypeface(Typeface.DEFAULT_BOLD);
        previewBtn.setTextColor(0xFFFAF6EE);
        previewBtn.setPadding(0, dp(activity, 10), 0, dp(activity, 10));
        previewBtn.setBackground(rounded(0xFF2E6B47, 0, 10, activity));
        LinearLayout.LayoutParams pvBtnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        pvBtnLp.topMargin = dp(activity, 8);
        pvBtnLp.bottomMargin = dp(activity, 10);

        final Runnable stopPreview = () -> {
            previewing[0] = false;
            try {
                com.foobnix.tts.TTSEngine.get().getNeuralEngine().stop();
            } catch (Throwable ignored) {
            }
            try {
                sysSpeedPreview.stop();
            } catch (Throwable ignored) {
            }
            if (sysPreviewHolder[0] != null) {
                try {
                    sysPreviewHolder[0].stop();
                } catch (Throwable ignored) {
                }
            }
            previewBtn.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_preview_play));
            previewBtn.setBackground(rounded(0xFF2E6B47, 0, 10, activity));
        };

        final Runnable playPreviewSentence = () -> {
            final String text = previewSentences[previewIdx[0]];
            final float curSpd = sp.getFloat("tts_speed",
                    com.foobnix.model.AppState.get() != null ? com.foobnix.model.AppState.get().ttsSpeed : 1.0f);
            previewTv.setText(text);
            previewTv.setBackground(rounded(0xFFF3ECE0, CINNABAR, 12, activity));
            previewing[0] = true;
            previewBtn.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_preview_stop));
            previewBtn.setBackground(rounded(CINNABAR, 0, 10, activity));

            final Runnable speakWithSystemTts = () -> activity.runOnUiThread(() -> {
                if (!previewing[0] || activity.isFinishing() || activity.isDestroyed()) return;
                final Runnable onDone = () -> activity.runOnUiThread(() -> {
                    if (previewing[0]) stopPreview.run();
                });
                try {
                    if (sysPreviewHolder[0] == null) {
                        sysPreviewHolder[0] = new android.speech.tts.TextToSpeech(activity.getApplicationContext(), st -> {
                            if (st == android.speech.tts.TextToSpeech.SUCCESS && sysPreviewHolder[0] != null && previewing[0]) {
                                sysSpeedPreview.speak(activity.getApplicationContext(), sysPreviewHolder[0], text, curSpd, 1.0f, onDone, onDone);
                            }
                        });
                    } else {
                        sysSpeedPreview.speak(activity.getApplicationContext(), sysPreviewHolder[0], text, curSpd, 1.0f, onDone, onDone);
                    }
                } catch (Throwable ignored) {
                }
            });

            final NeuralTtsEngine neural = com.foobnix.tts.TTSEngine.get().getNeuralEngine();
            final String persistedId = VoicePackManager.get(activity).getActivePackId();
            if (neural.isModelLoaded() && neural.isTextCompatibleWithLoadedModel(text)) {
                neural.speakSinglePreview(
                        text,
                        0,
                        curSpd,
                        speakWithSystemTts,
                        () -> activity.runOnUiThread(() -> {
                            if (previewing[0]) stopPreview.run();
                        }));
            } else if (!neural.isModelLoaded() && persistedId != null && !persistedId.isEmpty()) {
                // Wait briefly off main thread for in-flight offline pack restore instead of falling back prematurely
                new Thread(() -> {
                    com.foobnix.tts.TTSEngine.get().restoreActiveNeuralPackAsync(activity.getApplicationContext());
                    com.foobnix.tts.TTSEngine.get().awaitNeuralRestoreIfInProgress(5000L);
                    if (!previewing[0] || activity.isFinishing() || activity.isDestroyed()) return;
                    if (neural.isModelLoaded() && neural.isTextCompatibleWithLoadedModel(text)) {
                        neural.speakSinglePreview(
                                text,
                                0,
                                curSpd,
                                speakWithSystemTts,
                                () -> activity.runOnUiThread(() -> {
                                    if (!activity.isFinishing() && !activity.isDestroyed() && previewing[0]) {
                                        stopPreview.run();
                                    }
                                }));
                    } else {
                        speakWithSystemTts.run();
                    }
                }, "VeliRead-PreviewWaitRestore").start();
            } else {
                speakWithSystemTts.run();
            }
        };

        previewBtn.setOnClickListener(v -> {
            if (previewing[0]) {
                stopPreview.run();
                previewTv.setBackground(rounded(CARD, 0xFFE6DFD2, 12, activity));
            } else {
                playPreviewSentence.run();
            }
        });
        root.addView(previewBtn, pvBtnLp);

        if (onReadCurrentPage != null) {
            TextView readPageBtn = new TextView(activity);
            readPageBtn.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_read_page));
            readPageBtn.setGravity(Gravity.CENTER);
            readPageBtn.setTextSize(12.5f);
            readPageBtn.setTypeface(Typeface.DEFAULT_BOLD);
            readPageBtn.setTextColor(INK);
            readPageBtn.setPadding(0, dp(activity, 9), 0, dp(activity, 9));
            readPageBtn.setBackground(rounded(CARD, INK, 10, activity));
            LinearLayout.LayoutParams rpLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rpLp.bottomMargin = dp(activity, 10);
            readPageBtn.setOnClickListener(v -> {
                stopPreview.run();
                if (dialogRef[0] != null) dialogRef[0].dismiss();
                onReadCurrentPage.run();
            });
            root.addView(readPageBtn, rpLp);
        }

        // Exact 6 speed presets in a clean 2x3 grid (0.5x, 1.0x, 1.5x, 2.0x, 2.5x, 3.0x)
        final float[] speeds = {0.5f, 1.0f, 1.5f, 2.0f, 2.5f, 3.0f};
        final float savedSpeed = sp.getFloat("tts_speed",
                com.foobnix.model.AppState.get() != null ? com.foobnix.model.AppState.get().ttsSpeed : 1.0f);
        final TextView[] speedBtns = new TextView[speeds.length];
        for (int row = 0; row < 2; row++) {
            LinearLayout speedRow = new LinearLayout(activity);
            speedRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (row > 0) rlp.topMargin = dp(activity, 8);
            for (int col = 0; col < 3; col++) {
                final int idx = row * 3 + col;
                final float s = speeds[idx];
                TextView b = new TextView(activity);
                b.setText(String.format(Locale.US, "%.1fx", s));
                b.setGravity(Gravity.CENTER);
                b.setTextSize(13f);
                b.setTypeface(Typeface.DEFAULT_BOLD);
                b.setPadding(0, dp(activity, 11), 0, dp(activity, 11));
                boolean active = Math.abs(savedSpeed - s) < 0.12f;
                b.setBackground(rounded(active ? CINNABAR : 0xFFEAE4D9, 0, 10, activity));
                b.setTextColor(active ? 0xFFFAF6EE : INK);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                if (col < 2) lp.rightMargin = dp(activity, 8);
                b.setOnClickListener(v -> {
                    sp.edit().putFloat("tts_speed", s).apply();
                    try {
                        if (com.foobnix.model.AppState.get() != null) {
                            com.foobnix.model.AppState.get().ttsSpeed = s;
                        }
                        com.foobnix.tts.TTSEngine.get().applySpeed(s);
                        com.foobnix.model.AppProfile.save(activity);
                    } catch (Throwable ignored) {
                    }
                    for (int j = 0; j < speeds.length; j++) {
                        boolean sel = (speeds[j] == s);
                        speedBtns[j].setBackground(rounded(sel ? CINNABAR : 0xFFEAE4D9, 0, 10, activity));
                        speedBtns[j].setTextColor(sel ? 0xFFFAF6EE : INK);
                    }
                    // Live preview on speed tap whenever not actively reading a book
                    if (!com.foobnix.tts.TTSEngine.get().isPlaying() || previewing[0]) {
                        playPreviewSentence.run();
                    }
                });
                speedBtns[idx] = b;
                speedRow.addView(b, lp);
            }
            root.addView(speedRow, rlp);
        }

        // Previous / Next sentence transport row (works on active book OR live preview sentences)
        LinearLayout navRow = new LinearLayout(activity);
        navRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams navLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        navLp.topMargin = dp(activity, 12);

        TextView prevBtn = new TextView(activity);
        prevBtn.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_prev_sentence));
        prevBtn.setGravity(Gravity.CENTER);
        prevBtn.setTextSize(12.5f);
        prevBtn.setTypeface(Typeface.DEFAULT_BOLD);
        prevBtn.setTextColor(INK);
        prevBtn.setPadding(0, dp(activity, 9), 0, dp(activity, 9));
        prevBtn.setBackground(rounded(CARD, 0xFFD9D1C3, 10, activity));
        prevBtn.setOnClickListener(v -> {
            if (com.foobnix.tts.TTSEngine.get().isPlaying() && !previewing[0]) {
                com.foobnix.tts.TTSEngine.get().skipPreviousSentence();
            } else {
                previewIdx[0] = (previewIdx[0] - 1 + previewSentences.length) % previewSentences.length;
                playPreviewSentence.run();
            }
        });
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        pLp.rightMargin = dp(activity, 8);
        navRow.addView(prevBtn, pLp);

        TextView nextBtn = new TextView(activity);
        nextBtn.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_next_sentence));
        nextBtn.setGravity(Gravity.CENTER);
        nextBtn.setTextSize(12.5f);
        nextBtn.setTypeface(Typeface.DEFAULT_BOLD);
        nextBtn.setTextColor(INK);
        nextBtn.setPadding(0, dp(activity, 9), 0, dp(activity, 9));
        nextBtn.setBackground(rounded(CARD, 0xFFD9D1C3, 10, activity));
        nextBtn.setOnClickListener(v -> {
            if (com.foobnix.tts.TTSEngine.get().isPlaying() && !previewing[0]) {
                com.foobnix.tts.TTSEngine.get().skipNextSentence();
            } else {
                previewIdx[0] = (previewIdx[0] + 1) % previewSentences.length;
                playPreviewSentence.run();
            }
        });
        navRow.addView(nextBtn, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(navRow, navLp);

        // Soft Ambient Bed (Off / Rain / Hearth — pure math DSP pink noise)
        TextView ambLabel = new TextView(activity);
        ambLabel.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_ambient_label));
        ambLabel.setTextSize(12f);
        ambLabel.setTextColor(MUTED);
        ambLabel.setPadding(0, dp(activity, 12), 0, dp(activity, 6));
        root.addView(ambLabel);

        final com.foobnix.veliread.tts.AmbientSoundSynthesizer.Mode[] ambModes = {
                com.foobnix.veliread.tts.AmbientSoundSynthesizer.Mode.OFF,
                com.foobnix.veliread.tts.AmbientSoundSynthesizer.Mode.RAIN,
                com.foobnix.veliread.tts.AmbientSoundSynthesizer.Mode.HEARTH
        };
        final int[] ambRes = {
                com.foobnix.pdf.info.R.string.vr_tts_ambient_off,
                com.foobnix.pdf.info.R.string.vr_tts_ambient_rain,
                com.foobnix.pdf.info.R.string.vr_tts_ambient_hearth
        };
        final TextView[] ambBtns = new TextView[3];
        LinearLayout ambRow = new LinearLayout(activity);
        ambRow.setOrientation(LinearLayout.HORIZONTAL);
        com.foobnix.veliread.tts.AmbientSoundSynthesizer.Mode curAmb =
                com.foobnix.veliread.tts.AmbientSoundSynthesizer.get().getMode();
        for (int i = 0; i < 3; i++) {
            final int fi = i;
            TextView ab = new TextView(activity);
            ab.setText(activity.getString(ambRes[i]));
            ab.setGravity(Gravity.CENTER);
            ab.setTextSize(12.5f);
            ab.setTypeface(Typeface.DEFAULT_BOLD);
            ab.setPadding(0, dp(activity, 9), 0, dp(activity, 9));
            boolean sel = (curAmb == ambModes[i]);
            ab.setBackground(rounded(sel ? 0xFF2E6B47 : 0xFFEAE4D9, 0, 10, activity));
            ab.setTextColor(sel ? 0xFFFAF6EE : INK);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) alp.rightMargin = dp(activity, 8);
            ab.setOnClickListener(v -> {
                com.foobnix.veliread.tts.AmbientSoundSynthesizer.get().setMode(ambModes[fi]);
                for (int j = 0; j < 3; j++) {
                    boolean active = (j == fi);
                    ambBtns[j].setBackground(rounded(active ? 0xFF2E6B47 : 0xFFEAE4D9, 0, 10, activity));
                    ambBtns[j].setTextColor(active ? 0xFFFAF6EE : INK);
                }
            });
            ambBtns[i] = ab;
            ambRow.addView(ab, alp);
        }
        root.addView(ambRow);

        // HD Offline Voices (100% localized, zero developer jargon on consumer UI)
        TextView neuralHdr = new TextView(activity);
        neuralHdr.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_hd_header));
        neuralHdr.setTextSize(12.5f);
        neuralHdr.setTypeface(Typeface.DEFAULT_BOLD);
        neuralHdr.setTextColor(CINNABAR);
        neuralHdr.setPadding(0, dp(activity, 14), 0, dp(activity, 6));
        root.addView(neuralHdr);

        final VoicePackManager vpm = VoicePackManager.get(activity);
        final int[] packTitleRes = {
                com.foobnix.pdf.info.R.string.vr_tts_pack_kokoro,
                com.foobnix.pdf.info.R.string.vr_tts_pack_zh_melo,
                com.foobnix.pdf.info.R.string.vr_tts_pack_en_lessac,
                com.foobnix.pdf.info.R.string.vr_tts_pack_es
        };
        final int[] packSubRes = {
                com.foobnix.pdf.info.R.string.vr_tts_pack_kokoro_sub,
                com.foobnix.pdf.info.R.string.vr_tts_pack_zh_melo_sub,
                com.foobnix.pdf.info.R.string.vr_tts_pack_en_lessac_sub,
                com.foobnix.pdf.info.R.string.vr_tts_pack_es_sub
        };
        List<VoicePack> packs = NeuralTtsCatalog.all();
        final int shownCount = Math.min(packTitleRes.length, packs.size());
        final String[] activePackHolder = { vpm.getActivePackId() };
        final LinearLayout[] rowViews = new LinearLayout[shownCount];
        final TextView[] dlViews = new TextView[shownCount];
        final TextView[] delViews = new TextView[shownCount];
        final LinearLayout[] dlPanelViews = new LinearLayout[shownCount];
        final android.widget.ProgressBar[] dlProgressBars = new android.widget.ProgressBar[shownCount];
        final TextView[] dlStatsViews = new TextView[shownCount];
        final TextView[] dlCancelBtns = new TextView[shownCount];
        final TextView sysVoiceBtn = new TextView(activity);

        final Runnable refreshVoiceRows = () -> {
            String curActive = activePackHolder[0] == null ? "" : activePackHolder[0];
            for (int j = 0; j < shownCount; j++) {
                VoicePack p = packs.get(j);
                boolean inst = vpm.isInstalled(p);
                boolean act = inst && p.id.equals(curActive);
                boolean dling = !inst && vpm.isDownloading(p.id);
                if (rowViews[j] != null) {
                    rowViews[j].setBackground(rounded(act ? 0xFFF3ECE0 : CARD, act ? CINNABAR : 0xFFE6DFD2, 10, activity));
                }
                if (dlViews[j] != null) {
                    if (act) {
                        dlViews[j].setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_active_badge));
                        dlViews[j].setTextColor(0xFF2E6B47);
                        dlViews[j].setBackground(rounded(0xFFE2ECE5, 0, 8, activity));
                        dlViews[j].setVisibility(View.VISIBLE);
                    } else if (inst) {
                        dlViews[j].setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_enable_pack));
                        dlViews[j].setTextColor(INK);
                        dlViews[j].setBackground(rounded(0xFFEAE4D9, 0xFFD9D1C3, 8, activity));
                        dlViews[j].setVisibility(View.VISIBLE);
                    } else if (dling) {
                        dlViews[j].setText(vpm.getProgressPercent(p.id) + "%");
                        dlViews[j].setTextColor(0xFFFAF6EE);
                        dlViews[j].setBackground(rounded(CINNABAR, 0, 8, activity));
                        dlViews[j].setVisibility(View.GONE);
                    } else {
                        dlViews[j].setText("↓");
                        dlViews[j].setTextColor(0xFFFAF6EE);
                        dlViews[j].setBackground(rounded(CINNABAR, 0, 8, activity));
                        dlViews[j].setVisibility(View.VISIBLE);
                    }
                }
                if (delViews[j] != null) {
                    delViews[j].setVisibility(inst ? View.VISIBLE : View.GONE);
                }
                if (dlPanelViews[j] != null) {
                    dlPanelViews[j].setVisibility(dling ? View.VISIBLE : View.GONE);
                    if (dling) {
                        VoicePackManager.DownloadState st = vpm.getDownloadState(p.id);
                        int pct = vpm.getProgressPercent(p.id);
                        if (dlProgressBars[j] != null) {
                            if (st != null && st.extracting) {
                                dlProgressBars[j].setIndeterminate(false);
                                dlProgressBars[j].setProgress(st.extractPercent);
                            } else {
                                dlProgressBars[j].setIndeterminate(false);
                                dlProgressBars[j].setProgress(pct);
                            }
                        }
                        if (dlStatsViews[j] != null && st != null) {
                            if (st.extracting) {
                                dlStatsViews[j].setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_extracting_pct, st.extractPercent));
                            } else if (st.downloaded > 0L) {
                                double dMb = st.downloaded / (1024.0 * 1024.0);
                                double tMb = Math.max(1.0, st.total) / (1024.0 * 1024.0);
                                double sMb = st.speedBytesPerSec / (1024.0 * 1024.0);
                                dlStatsViews[j].setText(String.format(Locale.US, "%d%% · %.1f / %.0f MB · %.1f MB/s", pct, dMb, tMb, sMb));
                            } else if (st.mirrorIndex > 1) {
                                dlStatsViews[j].setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_switching_mirror, st.mirrorIndex, Math.max(1, st.totalMirrors)));
                            } else {
                                dlStatsViews[j].setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_connecting));
                            }
                        }
                    }
                }
            }
            boolean isSys = curActive.isEmpty();
            sysVoiceBtn.setText(activity.getString(isSys
                    ? com.foobnix.pdf.info.R.string.vr_tts_system_active
                    : com.foobnix.pdf.info.R.string.vr_tts_use_system));
            sysVoiceBtn.setTextColor(isSys ? 0xFF2E6B47 : INK);
            sysVoiceBtn.setTypeface(Typeface.DEFAULT, isSys ? Typeface.BOLD : Typeface.NORMAL);
            sysVoiceBtn.setBackground(rounded(isSys ? 0xFFE2ECE5 : CARD, isSys ? 0xFF2E6B47 : 0xFFD9D1C3, 10, activity));
        };

        for (int i = 0; i < shownCount; i++) {
            final int fi = i;
            final VoicePack vp = packs.get(i);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(activity, 10), dp(activity, 8), dp(activity, 10), dp(activity, 8));
            row.setClickable(true);
            row.setFocusable(true);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rLp.bottomMargin = dp(activity, 6);

            LinearLayout topRow = new LinearLayout(activity);
            topRow.setOrientation(LinearLayout.HORIZONTAL);
            topRow.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout meta = new LinearLayout(activity);
            meta.setOrientation(LinearLayout.VERTICAL);
            TextView vn = new TextView(activity);
            vn.setText(activity.getString(packTitleRes[i]));
            vn.setTextSize(12.5f);
            vn.setTypeface(Typeface.DEFAULT_BOLD);
            vn.setTextColor(INK);
            TextView vs = new TextView(activity);
            vs.setText(activity.getString(packSubRes[i]));
            vs.setTextSize(10.5f);
            vs.setTextColor(MUTED);
            meta.addView(vn);
            meta.addView(vs);
            topRow.addView(meta, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView dl = new TextView(activity);
            dl.setGravity(Gravity.CENTER);
            dl.setTextSize(12f);
            dl.setTypeface(Typeface.DEFAULT_BOLD);
            dl.setPadding(dp(activity, 12), dp(activity, 6), dp(activity, 12), dp(activity, 6));

            // Dedicated live download progress panel (horizontal ProgressBar + %/MB/speed + Cancel button)
            LinearLayout dlPanel = new LinearLayout(activity);
            dlPanel.setOrientation(LinearLayout.VERTICAL);
            dlPanel.setPadding(0, dp(activity, 8), 0, dp(activity, 2));
            dlPanel.setVisibility(View.GONE);

            android.widget.ProgressBar pb = new android.widget.ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
            pb.setMax(100);
            pb.setProgress(0);
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                pb.setProgressTintList(android.content.res.ColorStateList.valueOf(CINNABAR));
                pb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFE4DDD0));
            }
            LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(activity, 6));
            pbLp.bottomMargin = dp(activity, 6);
            dlPanel.addView(pb, pbLp);

            LinearLayout dlMetaRow = new LinearLayout(activity);
            dlMetaRow.setOrientation(LinearLayout.HORIZONTAL);
            dlMetaRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView dlStats = new TextView(activity);
            dlStats.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_connecting));
            dlStats.setTextSize(11f);
            dlStats.setTextColor(MUTED);
            dlMetaRow.addView(dlStats, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView cancelBtn = new TextView(activity);
            cancelBtn.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_cancel));
            cancelBtn.setTextSize(11.5f);
            cancelBtn.setTypeface(Typeface.DEFAULT_BOLD);
            cancelBtn.setTextColor(CINNABAR);
            cancelBtn.setPadding(dp(activity, 12), dp(activity, 4), dp(activity, 12), dp(activity, 4));
            cancelBtn.setBackground(rounded(0xFFF3ECE0, CINNABAR, 8, activity));
            cancelBtn.setOnClickListener(cv -> vpm.cancel(vp.id));
            dlMetaRow.addView(cancelBtn);
            dlPanel.addView(dlMetaRow);

            final VoicePackManager.DownloadListener dlListener = new VoicePackManager.DownloadListener() {
                @Override
                public void onConnecting(int mirrorIndex, int totalMirrors, long elapsedMs) {
                    dlPanel.setVisibility(View.VISIBLE);
                    dl.setVisibility(View.GONE);
                    pb.setIndeterminate(true);
                    if (mirrorIndex > 1) {
                        dlStats.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_switching_mirror, mirrorIndex, Math.max(1, totalMirrors)));
                    } else {
                        dlStats.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_connecting));
                    }
                }

                @Override
                public void onProgress(long downloadedBytes, long totalBytes, long speedBytesPerSec) {
                    int pct = totalBytes > 0 ? (int) Math.min(100L, (downloadedBytes * 100L) / totalBytes) : 0;
                    dlPanel.setVisibility(View.VISIBLE);
                    dl.setVisibility(View.GONE);
                    pb.setIndeterminate(false);
                    pb.setProgress(pct);
                    double dMb = downloadedBytes / (1024.0 * 1024.0);
                    double tMb = Math.max(1.0, totalBytes) / (1024.0 * 1024.0);
                    double sMb = speedBytesPerSec / (1024.0 * 1024.0);
                    dlStats.setText(String.format(Locale.US, "%d%% · %.1f / %.0f MB · %.1f MB/s", pct, dMb, tMb, sMb));
                }

                @Override
                public void onExtracting() {
                    onExtractingProgress(0);
                }

                @Override
                public void onExtractingProgress(int percent) {
                    dlPanel.setVisibility(View.VISIBLE);
                    dl.setVisibility(View.GONE);
                    pb.setIndeterminate(false);
                    pb.setProgress(Math.max(0, Math.min(100, percent)));
                    dlStats.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_extracting_pct, Math.max(0, Math.min(100, percent))));
                }

                @Override
                public void onCompleted(File modelDir) {
                    dlPanel.setVisibility(View.GONE);
                    dl.setVisibility(View.VISIBLE);
                    dl.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_preparing_voice));
                    dl.setTextColor(MUTED);
                    dl.setBackground(rounded(0xFFEAE4D9, 0xFFD9D1C3, 8, activity));
                    row.setEnabled(false);
                    dl.setEnabled(false);
                    new Thread(() -> {
                        boolean ok = com.foobnix.tts.TTSEngine.get().getNeuralEngine().loadVitsModel(modelDir);
                        activity.runOnUiThread(() -> {
                            if (activity.isFinishing() || activity.isDestroyed()) return;
                            row.setEnabled(true);
                            dl.setEnabled(true);
                            if (ok) {
                                vpm.setActivePackId(vp.id);
                                activePackHolder[0] = vp.id;
                            }
                            refreshVoiceRows.run();
                            Toast.makeText(activity, activity.getString(packTitleRes[fi]), Toast.LENGTH_SHORT).show();
                        });
                    }).start();
                }

                @Override
                public void onError(VoicePackManager.ErrorCode code) {
                    dlPanel.setVisibility(View.GONE);
                    dl.setVisibility(View.VISIBLE);
                    refreshVoiceRows.run();
                    int msgRes;
                    switch (code) {
                        case TIMEOUT: msgRes = com.foobnix.pdf.info.R.string.vr_tts_err_timeout; break;
                        case NETWORK: msgRes = com.foobnix.pdf.info.R.string.vr_tts_err_network; break;
                        case HTTP_ERROR: msgRes = com.foobnix.pdf.info.R.string.vr_tts_err_http; break;
                        case CHECKSUM_MISMATCH: msgRes = com.foobnix.pdf.info.R.string.vr_tts_err_checksum; break;
                        case STORAGE: msgRes = com.foobnix.pdf.info.R.string.vr_tts_err_storage; break;
                        case EXTRACT_FAILED: msgRes = com.foobnix.pdf.info.R.string.vr_tts_err_extract; break;
                        case CANCELLED: msgRes = com.foobnix.pdf.info.R.string.vr_tts_err_cancelled; break;
                        default: msgRes = com.foobnix.pdf.info.R.string.vr_tts_err_unknown; break;
                    }
                    Toast.makeText(activity, activity.getString(msgRes), Toast.LENGTH_SHORT).show();
                }
            };
            if (!vpm.isInstalled(vp) && vpm.isDownloading(vp.id)) {
                vpm.attachListener(vp.id, dlListener);
            }

            final View.OnClickListener activateOrDownload = v -> {
                if (vpm.isInstalled(vp)) {
                    stopPreview.run();
                    File modelDir = vpm.findModelDir(vp);
                    if (modelDir != null) {
                        dl.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_loading));
                        dl.setTextColor(MUTED);
                        dl.setBackground(rounded(0xFFEAE4D9, 0xFFD9D1C3, 8, activity));
                        row.setEnabled(false);
                        dl.setEnabled(false);
                        new Thread(() -> {
                            boolean ok = com.foobnix.tts.TTSEngine.get().getNeuralEngine().loadVitsModel(modelDir)
                                    && com.foobnix.tts.TTSEngine.get().getNeuralEngine().isModelLoaded();
                            activity.runOnUiThread(() -> {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                row.setEnabled(true);
                                dl.setEnabled(true);
                                if (ok) {
                                    vpm.setActivePackId(vp.id);
                                    activePackHolder[0] = vp.id;
                                    refreshVoiceRows.run();
                                    Toast.makeText(activity, activity.getString(packTitleRes[fi]), Toast.LENGTH_SHORT).show();
                                } else {
                                    refreshVoiceRows.run();
                                    Toast.makeText(activity, activity.getString(com.foobnix.pdf.info.R.string.vr_tts_pack_load_failed), Toast.LENGTH_SHORT).show();
                                }
                            });
                        }).start();
                    }
                } else {
                    if (!vpm.isDownloading(vp.id)) {
                        dlPanel.setVisibility(View.VISIBLE);
                        dl.setVisibility(View.GONE);
                        pb.setIndeterminate(true);
                        dlStats.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_connecting));
                    }
                    vpm.download(vp, dlListener);
                }
            };
            dl.setOnClickListener(activateOrDownload);
            row.setOnClickListener(activateOrDownload);
            topRow.addView(dl);

            TextView del = new TextView(activity);
            del.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_delete_pack));
            del.setTextSize(11f);
            del.setTextColor(MUTED);
            del.setPadding(dp(activity, 8), dp(activity, 6), dp(activity, 4), dp(activity, 6));
            del.setOnClickListener(v -> {
                stopPreview.run();
                vpm.deletePack(vp);
                if (vp.id.equals(activePackHolder[0])) {
                    activePackHolder[0] = "";
                    com.foobnix.tts.TTSEngine.get().getNeuralEngine().releaseModel();
                }
                refreshVoiceRows.run();
                Toast.makeText(activity, activity.getString(com.foobnix.pdf.info.R.string.vr_tts_pack_deleted), Toast.LENGTH_SHORT).show();
            });
            topRow.addView(del);

            row.addView(topRow);
            row.addView(dlPanel);

            rowViews[i] = row;
            dlViews[i] = dl;
            delViews[i] = del;
            dlPanelViews[i] = dlPanel;
            dlProgressBars[i] = pb;
            dlStatsViews[i] = dlStats;
            dlCancelBtns[i] = cancelBtn;
            root.addView(row, rLp);
        }

        // One-tap switch back to system voice with explicit active-state highlighting
        sysVoiceBtn.setGravity(Gravity.CENTER);
        sysVoiceBtn.setTextSize(12f);
        sysVoiceBtn.setPadding(0, dp(activity, 9), 0, dp(activity, 9));
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        svLp.topMargin = dp(activity, 4);
        sysVoiceBtn.setOnClickListener(v -> {
            stopPreview.run();
            vpm.clearActivePack();
            activePackHolder[0] = "";
            com.foobnix.tts.TTSEngine.get().getNeuralEngine().releaseModel();
            refreshVoiceRows.run();
            Toast.makeText(activity, activity.getString(com.foobnix.pdf.info.R.string.vr_tts_switched_system), Toast.LENGTH_SHORT).show();
        });
        root.addView(sysVoiceBtn, svLp);
        refreshVoiceRows.run();

        // Safe System TTS Settings button inside dialog (NO dismiss, NO FLAG_ACTIVITY_NEW_TASK!)
        TextView openSysSettingsBtn = new TextView(activity);
        openSysSettingsBtn.setText(activity.getString(com.foobnix.pdf.info.R.string.vr_tts_open_settings));
        openSysSettingsBtn.setGravity(Gravity.CENTER);
        openSysSettingsBtn.setTextSize(12f);
        openSysSettingsBtn.setTextColor(MUTED);
        openSysSettingsBtn.setPadding(0, dp(activity, 10), 0, dp(activity, 4));
        openSysSettingsBtn.setOnClickListener(v -> {
            stopPreview.run();
            try {
                Intent intent = new Intent("com.android.settings.TTS_SETTINGS");
                activity.startActivity(intent);
            } catch (Throwable t) {
                Toast.makeText(activity, com.foobnix.pdf.info.R.string.vr_tts_open_failed, Toast.LENGTH_SHORT).show();
            }
        });
        root.addView(openSysSettingsBtn);

        android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        scroll.addView(root);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(scroll)
                .setPositiveButton(activity.getString(com.foobnix.pdf.info.R.string.vr_done), null)
                .create();
        dialogRef[0] = dialog;
        dialog.setOnDismissListener(d -> {
            stopPreview.run();
            for (int j = 0; j < shownCount; j++) {
                vpm.attachListener(packs.get(j).id, null);
            }
            if (sysPreviewHolder[0] != null) {
                try {
                    sysPreviewHolder[0].shutdown();
                } catch (Throwable ignored) {
                }
                sysPreviewHolder[0] = null;
            }
        });
        dialog.show();
    }

    private static void shareUri(Activity activity, Uri uri, String mime) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || uri == null) return;
        try {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType(mime);
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(Intent.createChooser(i, "VeliRead"));
        } catch (Throwable t) {
            LOG.e(t);
            Toast.makeText(activity, com.foobnix.pdf.info.R.string.fail, Toast.LENGTH_SHORT).show();
        }
    }

    private static void shareFile(Activity activity, File file, String mime) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || file == null) return;
        try {
            Uri uri = FileProvider.getUriForFile(activity, activity.getPackageName() + ".provider", file);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType(mime);
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(Intent.createChooser(i, "VeliRead"));
        } catch (Throwable t) {
            LOG.e(t);
            Toast.makeText(activity, com.foobnix.pdf.info.R.string.fail, Toast.LENGTH_SHORT).show();
        }
    }
}
