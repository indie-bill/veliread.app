package com.foobnix.ui2.share;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.TextPaint;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.foobnix.android.utils.Apps;
import com.foobnix.android.utils.Dips;
import com.foobnix.android.utils.LOG;
import com.foobnix.android.utils.TxtUtils;
import com.foobnix.dao2.FileMeta;
import com.foobnix.model.AppData;
import com.foobnix.model.AppState;
import com.foobnix.model.ReadingStats;
import com.foobnix.pdf.info.ExtUtils;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.TintUtil;
import com.foobnix.ui2.AppDB;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 100% local Reading Journal, 10-Week Cinnabar Heatmap & Streak Dialog +
 * 1-tap Monthly Wrapped Report & "My Shelfie" (晒书架) viral poster generator.
 */
public final class ReadingStatsDialog {

    private static final int[] HEAT_COLORS = {
            0xFFECE6D9, // 0 min
            0xFFE9C3B9, // 1-9 min
            0xFFDB8E7D, // 10-24 min
            0xFFC85D49, // 25-49 min
            0xFFB33A2B  // 50+ min
    };

    private ReadingStatsDialog() {
    }

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            boolean isZh = isChinese(activity);
            int streak = ReadingStats.getCurrentStreak(activity);
            int bestStreak = ReadingStats.getBestStreak(activity);
            int monthMin = ReadingStats.getLast30DaysMinutes(activity);
            int totalPages = ReadingStats.getTotalPages(activity);
            int finished = ReadingStats.getFinishedBooks(activity);
            int[] last70 = ReadingStats.getLastNDaysMinutes(activity, 70);

            Dialog d = new Dialog(activity, R.style.DialogRoundLight);
            d.requestWindowFeature(Window.FEATURE_NO_TITLE);
            if (d.getWindow() != null) {
                d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            int pad = Dips.dpToPx(20);
            root.setPadding(pad, pad, pad, pad);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFFFAF8F3);
            bg.setCornerRadius(Dips.dpToPx(20));
            bg.setStroke(Math.max(1, Dips.DP_1), 0xFFE6E0D4);
            root.setBackground(bg);

            // Header row
            LinearLayout head = new LinearLayout(activity);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout titleCol = new LinearLayout(activity);
            titleCol.setOrientation(LinearLayout.VERTICAL);
            TextView eyebrow = new TextView(activity);
            eyebrow.setText(isZh ? "本地阅读手账 · 零广告" : "READING JOURNAL · ZERO ADS");
            eyebrow.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            eyebrow.setTextSize(9.5f);
            eyebrow.setLetterSpacing(0.14f);
            eyebrow.setTextColor(0xFFB33A2B);
            titleCol.addView(eyebrow);

            TextView title = new TextView(activity);
            title.setText(isZh ? "静谧阅读热力图" : "Quiet Reading Heatmap");
            TintUtil.setSerif(title, true);
            title.setTextSize(20f);
            title.setTextColor(0xFF1C1917);
            titleCol.addView(title);
            head.addView(titleCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView closeX = new TextView(activity);
            closeX.setText("\u2715");
            closeX.setGravity(Gravity.CENTER);
            closeX.setTextSize(14f);
            closeX.setTextColor(0xFF1C1917);
            closeX.setOnClickListener(v -> d.dismiss());
            head.addView(closeX, new LinearLayout.LayoutParams(Dips.dpToPx(34), Dips.dpToPx(34)));
            root.addView(head);

            // 3-Column Metrics Strip
            LinearLayout metrics = new LinearLayout(activity);
            metrics.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            mLp.topMargin = Dips.dpToPx(14);
            metrics.addView(metricCard(activity,
                    streak + (isZh ? " 天" : "d"),
                    isZh ? ("连续打卡 (最高 " + bestStreak + ")") : ("STREAK (BEST " + bestStreak + ")")),
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            metrics.addView(metricCard(activity,
                    formatHoursMin(monthMin, isZh),
                    isZh ? "近 30 天阅读" : "LAST 30 DAYS"),
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            metrics.addView(metricCard(activity,
                    String.valueOf(totalPages),
                    isZh ? ("累计翻页 · 完读 " + finished) : ("PAGES · " + finished + " DONE")),
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            root.addView(metrics, mLp);

            // 10-Week Heatmap Canvas View
            HeatmapView heatmapView = new HeatmapView(activity, last70);
            LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, Dips.dpToPx(158));
            hLp.topMargin = Dips.dpToPx(14);
            root.addView(heatmapView, hLp);

            // Action 1: Share Monthly Wrapped Report
            TextView wrappedBtn = makePill(activity,
                    isZh ? "分享我的阅读月报长图" : "Share Reading Report Poster",
                    0xFF1C1917, 0xFFFAF8F3, false);
            LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, Dips.dpToPx(43));
            b1.topMargin = Dips.dpToPx(16);
            wrappedBtn.setOnClickListener(v -> {
                Bitmap poster = renderWrappedPoster(activity, streak, monthMin, totalPages, finished, last70);
                sharePoster(activity, poster, "veliread-wrapped", "wrapped",
                        isZh ? "我在 VeliRead 的无广告阅读月报" : "My ad-free Reading Report on VeliRead");
            });
            root.addView(wrappedBtn, b1);

            // Action 2: Share My Shelfie (晒书架)
            TextView shelfieBtn = makePill(activity,
                    isZh ? "一键生成「晒书架」海报" : "Share My Bookshelf (Shelfie)",
                    0xFFFAF8F3, 0xFF1C1917, true);
            LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, Dips.dpToPx(42));
            b2.topMargin = Dips.dpToPx(8);
            shelfieBtn.setOnClickListener(v -> {
                Bitmap shelfie = renderShelfiePoster(activity);
                sharePoster(activity, shelfie, "veliread-shelfie", "shelfie",
                        isZh ? "最近在 VeliRead 读的书单" : "What I'm reading on VeliRead (0 ads, 100% offline)");
            });
            root.addView(shelfieBtn, b2);

            d.setContentView(root);
            if (d.getWindow() != null) {
                WindowManager.LayoutParams wlp = d.getWindow().getAttributes();
                wlp.width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.92f);
                d.getWindow().setAttributes(wlp);
            }
            d.show();
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    private static View metricCard(Context ctx, String value, String label) {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        int p = Dips.dpToPx(8);
        col.setPadding(p, p, p, p);

        TextView v = new TextView(ctx);
        v.setText(value);
        TintUtil.setSerif(v, true);
        v.setTextSize(19f);
        v.setTextColor(0xFF1C1917);
        col.addView(v);

        TextView l = new TextView(ctx);
        l.setText(label);
        l.setTypeface(Typeface.MONOSPACE);
        l.setTextSize(8.5f);
        l.setTextColor(0xFF78716C);
        l.setGravity(Gravity.CENTER);
        col.addView(l);
        return col;
    }

    private static TextView makePill(Context ctx, String text, int fill, int color, boolean bordered) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(13f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(color);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(Dips.dpToPx(22));
        if (bordered) gd.setStroke(Math.max(1, Dips.DP_1), 0xFFD6CEC0);
        tv.setBackground(gd);
        return tv;
    }

    private static int heatColorFor(int minutes) {
        if (minutes <= 0) return HEAT_COLORS[0];
        if (minutes < 10) return HEAT_COLORS[1];
        if (minutes < 25) return HEAT_COLORS[2];
        if (minutes < 50) return HEAT_COLORS[3];
        return HEAT_COLORS[4];
    }

    private static String formatHoursMin(int minutes, boolean isZh) {
        if (minutes < 60) return minutes + (isZh ? " 分钟" : "m");
        int h = minutes / 60;
        int m = minutes % 60;
        return isZh ? (h + "h " + m + "m") : (h + "h " + m + "m");
    }

    private static final class HeatmapView extends View {
        private final int[] days;
        private final Paint cellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        HeatmapView(Context ctx, int[] days) {
            super(ctx);
            this.days = days;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int cols = 10;
            int rows = 7;
            float gap = Dips.dpToPx(5);
            float w = getWidth();
            float h = getHeight();
            float cell = Math.min((w - gap * (cols - 1)) / cols, (h - gap * (rows - 1)) / rows);
            float startX = (w - (cell * cols + gap * (cols - 1))) / 2f;
            float startY = (h - (cell * rows + gap * (rows - 1))) / 2f;
            float r = cell * 0.22f;
            for (int i = 0; i < days.length && i < cols * rows; i++) {
                int col = i / rows;
                int row = i % rows;
                float x = startX + col * (cell + gap);
                float y = startY + row * (cell + gap);
                cellPaint.setColor(heatColorFor(days[i]));
                canvas.drawRoundRect(new RectF(x, y, x + cell, y + cell), r, r, cellPaint);
            }
        }
    }

    private static Bitmap renderWrappedPoster(Context ctx, int streak, int monthMin,
                                              int totalPages, int finished, int[] last70) {
        int w = 1080;
        int h = 1350;
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(0xFFF6F1E6);
        boolean isZh = isChinese(ctx);

        Paint accent = new Paint(Paint.ANTI_ALIAS_FLAG);
        accent.setColor(0xFFB33A2B);
        c.drawRect(96, 108, 176, 114, accent);

        TextPaint mono = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mono.setTypeface(Typeface.MONOSPACE);
        mono.setTextSize(26f);
        mono.setLetterSpacing(0.14f);
        mono.setColor(0xFFB33A2B);
        String monthTitle = new SimpleDateFormat("MMMM yyyy", ShareQuoteCard.activeLocale(ctx)).format(new Date()).toUpperCase(Locale.US);
        c.drawText((isZh ? "阅读月报 · " : "READING LOG · ") + monthTitle, 96, 165, mono);

        TextPaint serifBold = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        serifBold.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        serifBold.setTextSize(68f);
        serifBold.setColor(0xFF1C1917);
        c.drawText(isZh ? "零广告的静谧时光" : "Quiet Hours, Zero Ads.", 96, 265, serifBold);

        // Big 3 stats
        drawStatBlock(c, 96, 360, formatHoursMin(monthMin, isZh), isZh ? "近 30 天阅读" : "LAST 30 DAYS");
        drawStatBlock(c, 430, 360, streak + (isZh ? " 天" : "d"), isZh ? "连续阅读打卡" : "ACTIVE STREAK");
        drawStatBlock(c, 760, 360, String.valueOf(totalPages), isZh ? "累计翻页" : "PAGES TURNED");

        // 70-day heatmap grid (plenty of breathing room above enlarged 220px QR footer!)
        int cols = 10;
        int rows = 7;
        float gap = 12f;
        float cell = Math.min((w - 192f - gap * (cols - 1)) / cols, 50f);
        float gridW = cell * cols + gap * (cols - 1);
        float startX = (w - gridW) / 2f;
        float startY = 480f;
        Paint cp = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < last70.length && i < cols * rows; i++) {
            int col = i / rows;
            int row = i % rows;
            float x = startX + col * (cell + gap);
            float y = startY + row * (cell + gap);
            cp.setColor(heatColorFor(last70[i]));
            c.drawRoundRect(new RectF(x, y, x + cell, y + cell), 12f, 12f, cp);
        }

        drawPosterFooter(c, ctx, w, h, "report");
        return bmp;
    }

    private static Bitmap renderShelfiePoster(Context ctx) {
        int w = 1080;
        int h = 1350;
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(0xFFF6F1E6);
        boolean isZh = isChinese(ctx);

        Paint accent = new Paint(Paint.ANTI_ALIAS_FLAG);
        accent.setColor(0xFFB33A2B);
        c.drawRect(96, 108, 176, 114, accent);

        TextPaint mono = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mono.setTypeface(Typeface.MONOSPACE);
        mono.setTextSize(26f);
        mono.setLetterSpacing(0.14f);
        mono.setColor(0xFFB33A2B);
        c.drawText(isZh ? "我的在读书架" : "CURRENTLY ON MY SHELF", 96, 165, mono);

        TextPaint serifBold = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        serifBold.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        serifBold.setTextSize(62f);
        serifBold.setColor(0xFF1C1917);
        String seal = AppState.get() != null && TxtUtils.isNotEmpty(AppState.get().exLibrisName)
                ? AppState.get().exLibrisName.trim() : "";
        String heading = TxtUtils.isNotEmpty(seal)
                ? (isZh ? (seal + " 的纸质书桌") : (seal + "'s Reading Desk"))
                : (isZh ? "我的静谧书桌" : "My Quiet Reading Desk");
        c.drawText(heading, 96, 255, serifBold);

        // Collect up to 6 recent/library book titles
        List<FileMeta> books = new ArrayList<>();
        try {
            List<FileMeta> rec = AppData.get().getAllRecent(true);
            if (rec != null) {
                for (FileMeta fm : rec) {
                    if (fm != null && TxtUtils.isNotEmpty(fm.getPath()) && books.size() < 6) {
                        books.add(fm);
                    }
                }
            }
            if (books.size() < 6) {
                List<FileMeta> all = AppDB.get().getAll();
                if (all != null) {
                    for (FileMeta fm : all) {
                        if (fm != null && TxtUtils.isNotEmpty(fm.getPath()) && books.size() < 6) {
                            boolean dup = false;
                            for (FileMeta ex : books) {
                                if (fm.getPath().equals(ex.getPath())) { dup = true; break; }
                            }
                            if (!dup) books.add(fm);
                        }
                    }
                }
            }
        } catch (Throwable e) {
            LOG.e(e);
        }

        int[] clothPalette = {0xFF8C2D23, 0xFF22303C, 0xFF2E473B, 0xFF4A3728, 0xFF5C4B3B, 0xFF33312E};
        float cardW = 266f;
        float cardH = 340f;
        float gapX = 45f;
        float gapY = 48f;
        for (int i = 0; i < Math.min(6, Math.max(1, books.size())); i++) {
            int col = i % 3;
            int row = i / 3;
            float x = 96f + col * (cardW + gapX);
            float y = 320f + row * (cardH + gapY);
            String title = i < books.size()
                    ? (TxtUtils.isNotEmpty(books.get(i).getTitle())
                    ? books.get(i).getTitle()
                    : ExtUtils.getFileNameWithoutExt(ExtUtils.getFileName(books.get(i).getPath())))
                    : "VeliRead — Reader's Guide";
            String author = (i < books.size() && TxtUtils.isNotEmpty(books.get(i).getAuthor()))
                    ? books.get(i).getAuthor() : "VeliRead";

            // Archival cloth book cover
            Paint bookP = new Paint(Paint.ANTI_ALIAS_FLAG);
            bookP.setColor(clothPalette[i % clothPalette.length]);
            RectF br = new RectF(x, y, x + cardW, y + cardH);
            c.drawRoundRect(br, 14f, 14f, bookP);

            // Spine shadow + inner gilt frame
            Paint spine = new Paint(Paint.ANTI_ALIAS_FLAG);
            spine.setColor(0x33000000);
            c.drawRect(x + 18f, y, x + 22f, y + cardH, spine);
            Paint gilt = new Paint(Paint.ANTI_ALIAS_FLAG);
            gilt.setStyle(Paint.Style.STROKE);
            gilt.setStrokeWidth(2f);
            gilt.setColor(0x55FAF5EB);
            c.drawRoundRect(new RectF(x + 28f, y + 22f, x + cardW - 18f, y + cardH - 22f), 6f, 6f, gilt);

            TextPaint bt = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            bt.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
            bt.setTextSize(26f);
            bt.setColor(0xFFFAF6EE);
            android.text.StaticLayout sl = android.text.StaticLayout.Builder
                    .obtain(title, 0, title.length(), bt, (int) (cardW - 64))
                    .setMaxLines(4)
                    .build();
            c.save();
            c.translate(x + 38f, y + 54f);
            sl.draw(c);
            c.restore();

            TextPaint ba = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            ba.setTypeface(Typeface.MONOSPACE);
            ba.setTextSize(17f);
            ba.setColor(0xCCFAF6EE);
            String shortAuth = author.length() > 18 ? author.substring(0, 17) + "\u2026" : author;
            c.drawText(shortAuth, x + 38f, y + cardH - 38f, ba);
        }

        drawPosterFooter(c, ctx, w, h, "shelfie");
        return bmp;
    }

    private static void drawStatBlock(Canvas c, float x, float y, String val, String label) {
        TextPaint vp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        vp.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        vp.setTextSize(54f);
        vp.setColor(0xFF1C1917);
        c.drawText(val, x, y + 52f, vp);

        TextPaint lp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        lp.setTypeface(Typeface.MONOSPACE);
        lp.setTextSize(20f);
        lp.setColor(0xFF78716C);
        c.drawText(label, x, y + 92f, lp);
    }

    private static String stripBrandPrefix(String s) {
        if (s == null) return "";
        String t = s.trim();
        if (t.startsWith("VeliRead：") || t.startsWith("VeliRead:")) {
            return t.substring("VeliRead:".length()).trim();
        }
        if (t.toLowerCase(Locale.US).startsWith("veliread ")) {
            return t.substring(9).trim();
        }
        return t;
    }

    private static void drawPosterFooter(Canvas c, Context ctx, int w, int h, String utmSource) {
        float ruleY = h - 288f;
        float bottomBound = h - 44f;
        float zoneH = bottomBound - ruleY; // 244px

        Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        line.setColor(0xFFD8CEBE);
        line.setStrokeWidth(2f);
        c.drawLine(96, ruleY, w - 96, ruleY, line);

        int qrSz = 164;
        float qrColGap = 40f;
        float leftMaxW = (w - 192f) - qrSz - qrColGap;

        TextPaint brandP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        brandP.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        brandP.setTextSize(40f);
        brandP.setColor(0xFFB33A2B);

        TextPaint subP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        subP.setTypeface(Typeface.SERIF);
        subP.setTextSize(23f);
        subP.setColor(0xFF1D1B18);
        String pitch = stripBrandPrefix(ctx.getString(R.string.vr_footer_copy));
        android.text.StaticLayout pl = android.text.StaticLayout.Builder
                .obtain(pitch, 0, pitch.length(), subP, (int) Math.max(200, leftMaxW))
                .setLineSpacing(6f, 1.18f)
                .setMaxLines(4)
                .build();

        float leftBrandHeaderH = 54f;
        float leftGroupH = leftBrandHeaderH + pl.getHeight();
        float leftTopY = ruleY + (zoneH - leftGroupH) / 2f;
        c.drawText("VeliRead", 96, leftTopY + 34f, brandP);
        c.save();
        c.translate(96, leftTopY + leftBrandHeaderH);
        pl.draw(c);
        c.restore();

        String url = ShareQuoteCard.PLAY_STORE_URL
                + "&referrer=utm_source%3D" + utmSource + "%26utm_medium%3Dqr";
        Bitmap qr = BookFinishedDialog.makeQr(url, qrSz);
        if (qr != null) {
            float qrLabelGap = 18f;
            float qrLabelH = 20f;
            float rightGroupH = qrSz + qrLabelGap + qrLabelH;
            float qrX = w - 96 - qrSz;
            float qrY = ruleY + (zoneH - rightGroupH) / 2f;
            c.drawBitmap(qr, qrX, qrY, null);
            qr.recycle();
            TextPaint gp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            gp.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            gp.setTextSize(20f);
            gp.setColor(0xFF1C1917);
            gp.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fm = gp.getFontMetrics();
            float gpBaseline = qrY + qrSz + qrLabelGap - fm.ascent;
            c.drawText("Google Play", qrX + qrSz / 2f, gpBaseline, gp);
        }
    }

    private static void sharePoster(Activity activity, Bitmap bmp, String prefix, String utm, String text) {
        try {
            File dir = new File(activity.getFilesDir(), "share");
            dir.mkdirs();
            File f = new File(dir, prefix + "-" + System.currentTimeMillis() + ".png");
            try (FileOutputStream out = new FileOutputStream(f)) {
                bmp.compress(Bitmap.CompressFormat.PNG, 95, out);
            }
            bmp.recycle();
            Uri uri = FileProvider.getUriForFile(activity, Apps.getPackageName(activity) + ".provider", f);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("image/png");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.putExtra(Intent.EXTRA_TEXT, text + "\n\n" + ShareQuoteCard.PLAY_STORE_URL + "&referrer=utm_source%3D" + utm);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(Intent.createChooser(i, null));
        } catch (Throwable e) {
            LOG.e(e);
            Toast.makeText(activity, R.string.fail, Toast.LENGTH_SHORT).show();
        }
    }

    private static boolean isChinese(Context ctx) {
        Locale loc = ShareQuoteCard.activeLocale(ctx);
        return loc != null && "zh".equalsIgnoreCase(loc.getLanguage());
    }
}
