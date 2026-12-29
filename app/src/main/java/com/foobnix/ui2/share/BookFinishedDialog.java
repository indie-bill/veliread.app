package com.foobnix.ui2.share;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.foobnix.android.utils.Apps;
import com.foobnix.android.utils.Dips;
import com.foobnix.android.utils.LOG;
import com.foobnix.android.utils.TxtUtils;
import com.foobnix.model.AppState;
import com.foobnix.model.ReadingStats;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.TintUtil;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.text.DateFormat;
import java.util.Date;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Peak-End Rule viral delight: shown once per finished book when the reader reaches the final page
 * (>= 98% on books with >= 8 pages). Renders a museum-grade 1080x1350 "Book Finished Certificate"
 * shareable PNG with the user's Ex Libris seal and trackable Google Play QR code, plus a compliant
 * Play Store review button.
 */
public final class BookFinishedDialog {

    private static final String PREFS = "veliread_finished_books";

    private BookFinishedDialog() {
    }

    public static void maybeShowOnLastPage(Activity activity, String bookPath, String title,
                                           String author, int pageCount) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || TxtUtils.isEmpty(bookPath) || pageCount < 8) {
            return;
        }
        if (bookPath.endsWith("VeliRead - Reader's Guide.epub")
                || bookPath.endsWith("VeliRead - Quick Start.epub")) {
            return;
        }
        try {
            SharedPreferences sp = activity.getApplicationContext()
                    .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String key = "fin_" + bookPath.hashCode();
            if (sp.getBoolean(key, false)) {
                return;
            }
            sp.edit().putBoolean(key, true).apply();
            ReadingStats.recordBookFinished(activity);

            final String cleanTitle = TxtUtils.isNotEmpty(title)
                    ? title
                    : com.foobnix.pdf.info.ExtUtils.getFileNameWithoutExt(
                    com.foobnix.pdf.info.ExtUtils.getFileName(bookPath));
            final String cleanAuthor = author == null ? "" : author;
            activity.runOnUiThread(() -> show(activity, cleanTitle, cleanAuthor, pageCount));
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    public static void show(Activity activity, String title, String author, int pages) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            boolean isZh = isChinese(activity);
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

            TextView eyebrow = new TextView(activity);
            eyebrow.setText(isZh ? "完读纪念 · EX LIBRIS" : "BOOK FINISHED · EX LIBRIS");
            eyebrow.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            eyebrow.setTextSize(10f);
            eyebrow.setLetterSpacing(0.14f);
            eyebrow.setTextColor(0xFFB33A2B);
            root.addView(eyebrow);

            TextView heading = new TextView(activity);
            heading.setText(isZh ? "恭喜读完一本好书" : "Another book completed");
            TintUtil.setSerif(heading, true);
            heading.setTextSize(20f);
            heading.setTextColor(0xFF1C1917);
            heading.setPadding(0, Dips.dpToPx(4), 0, Dips.dpToPx(10));
            root.addView(heading);

            Bitmap cert = renderCertificate(activity, title, author, pages);
            ImageView preview = new ImageView(activity);
            preview.setImageBitmap(cert);
            preview.setAdjustViewBounds(true);
            preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, Dips.dpToPx(300));
            root.addView(preview, imgLp);

            TextView shareBtn = makePill(activity,
                    isZh ? "分享完读纪念卡" : "Share Finished Certificate",
                    0xFF1C1917, 0xFFFAF8F3, false);
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, Dips.dpToPx(44));
            btnLp.topMargin = Dips.dpToPx(14);
            shareBtn.setOnClickListener(v -> {
                shareBitmap(activity, cert, title, isZh);
                d.dismiss();
            });
            root.addView(shareBtn, btnLp);

            if (!com.foobnix.pdf.info.AppsConfig.IS_FDROID
                    && !com.foobnix.model.ReviewPrompt.hasAnyReviewInteraction(activity)) {
                TextView rateBtn = makePill(activity,
                        isZh ? "去 Google Play 留一句评价支持零广告" : "Support VeliRead on Google Play",
                        0xFFFAF8F3, 0xFF1C1917, true);
                LinearLayout.LayoutParams rateLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, Dips.dpToPx(40));
                rateLp.topMargin = Dips.dpToPx(8);
                rateBtn.setOnClickListener(v -> {
                    com.foobnix.model.ReviewPrompt.markUserRated(activity);
                    openPlayStoreListing(activity);
                    d.dismiss();
                });
                root.addView(rateBtn, rateLp);
            }

            TextView closeBtn = new TextView(activity);
            closeBtn.setText(R.string.close);
            closeBtn.setGravity(Gravity.CENTER);
            closeBtn.setTextSize(12.5f);
            closeBtn.setTextColor(0xFF78716C);
            closeBtn.setPadding(0, Dips.dpToPx(10), 0, Dips.dpToPx(2));
            closeBtn.setOnClickListener(v -> d.dismiss());
            root.addView(closeBtn);

            d.setContentView(root);
            if (d.getWindow() != null) {
                WindowManager.LayoutParams wlp = d.getWindow().getAttributes();
                wlp.width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
                d.getWindow().setAttributes(wlp);
            }
            d.show();
        } catch (Throwable e) {
            LOG.e(e);
        }
    }

    public static void openPlayStoreListing(Activity activity) {
        if (activity == null) return;
        try {
            Intent i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=cc.omnishelf.reader"));
            activity.startActivity(i);
        } catch (Throwable e) {
            try {
                Intent web = new Intent(Intent.ACTION_VIEW,
                        Uri.parse(ShareQuoteCard.PLAY_STORE_URL));
                activity.startActivity(web);
            } catch (Throwable ignored) {
            }
        }
    }

    private static TextView makePill(Context ctx, String text, int fill, int textColor, boolean bordered) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(13f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(textColor);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(Dips.dpToPx(22));
        if (bordered) {
            gd.setStroke(Math.max(1, Dips.DP_1), 0xFFD6CEC0);
        }
        tv.setBackground(gd);
        return tv;
    }

    private static Bitmap renderCertificate(Context ctx, String title, String author, int pages) {
        int w = 1080;
        int h = 1350;
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(0xFFF6F1E6);

        // Archival double frame
        Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        border.setStyle(Paint.Style.STROKE);
        border.setColor(0xFFD8CEBE);
        border.setStrokeWidth(3f);
        c.drawRect(56, 56, w - 56, h - 56, border);
        border.setStrokeWidth(1.5f);
        c.drawRect(72, 72, w - 72, h - 72, border);

        // Cinnabar top seal bar
        Paint accent = new Paint(Paint.ANTI_ALIAS_FLAG);
        accent.setColor(0xFFB33A2B);
        c.drawRect(120, 140, 210, 147, accent);

        boolean isZh = isChinese(ctx);
        TextPaint mono = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        mono.setTypeface(Typeface.MONOSPACE);
        mono.setTextSize(26f);
        mono.setLetterSpacing(0.16f);
        mono.setColor(0xFFB33A2B);
        c.drawText(isZh ? "完读纪念 · CERTIFICATE OF COMPLETION" : "CERTIFICATE OF COMPLETION", 120, 195, mono);

        // Book Title
        TextPaint titleP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        titleP.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        titleP.setTextSize(64f);
        titleP.setColor(0xFF1C1917);
        StaticLayout titleLayout = StaticLayout.Builder
                .obtain(title == null ? "" : title, 0, title == null ? 0 : title.length(), titleP, w - 240)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(12f, 1.0f)
                .setMaxLines(4)
                .build();
        c.save();
        c.translate(120, 310);
        titleLayout.draw(c);
        c.restore();

        float y = 310 + titleLayout.getHeight() + 36;
        if (TxtUtils.isNotEmpty(author)) {
            TextPaint authP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            authP.setTypeface(Typeface.create(Typeface.SERIF, Typeface.ITALIC));
            authP.setTextSize(34f);
            authP.setColor(0xFF57534E);
            c.drawText("— " + author, 120, y, authP);
            y += 64;
        }

        // Stats badge line
        String dateStr = DateFormat.getDateInstance(DateFormat.MEDIUM, ShareQuoteCard.activeLocale(ctx)).format(new Date());
        int finishedTotal = Math.max(1, ReadingStats.getFinishedBooks(ctx));
        String metaLine = isZh
                ? String.format(Locale.US, "完读于 %s  ·  %d 页  ·  第 %d 本完读书", dateStr, pages, finishedTotal)
                : String.format(Locale.US, "FINISHED %s  ·  %d PAGES  ·  BOOK #%d", dateStr.toUpperCase(Locale.US), pages, finishedTotal);
        mono.setTextSize(24f);
        mono.setLetterSpacing(0.08f);
        mono.setColor(0xFF78716C);
        c.drawText(metaLine, 120, y + 36, mono);

        // Optional User Ex Libris Seal
        String seal = AppState.get() != null ? AppState.get().exLibrisName : "";
        if (TxtUtils.isNotEmpty(seal)) {
            Paint sealBox = new Paint(Paint.ANTI_ALIAS_FLAG);
            sealBox.setStyle(Paint.Style.STROKE);
            sealBox.setStrokeWidth(3.5f);
            sealBox.setColor(0xFFB33A2B);
            String sealText = isZh ? (seal.trim() + " · 藏书") : ("EX LIBRIS · " + seal.trim().toUpperCase(Locale.US));
            mono.setTextSize(24f);
            mono.setColor(0xFFB33A2B);
            float tw = mono.measureText(sealText);
            RectF rf = new RectF(120, y + 90, 120 + tw + 48, y + 150);
            c.drawRoundRect(rf, 8f, 8f, sealBox);
            c.drawText(sealText, 144, y + 129, mono);
        }

        // Footer divider + VeliRead brand + QR
        Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        line.setColor(0xFFD8CEBE);
        line.setStrokeWidth(2f);
        c.drawLine(120, h - 290, w - 120, h - 290, line);

        TextPaint brandP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        brandP.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        brandP.setTextSize(40f);
        brandP.setColor(0xFFB33A2B);
        c.drawText("VeliRead", 120, h - 210, brandP);

        TextPaint pitchP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        pitchP.setTypeface(Typeface.SERIF);
        pitchP.setTextSize(24f);
        pitchP.setColor(0xFF57534E);
        String pitch = ctx.getString(R.string.share_card_intro);
        StaticLayout pitchLayout = StaticLayout.Builder
                .obtain(pitch, 0, pitch.length(), pitchP, w - 460)
                .setMaxLines(3)
                .build();
        c.save();
        c.translate(120, h - 185);
        pitchLayout.draw(c);
        c.restore();

        // Scannable QR with utm_source=finished_cert
        String url = ShareQuoteCard.PLAY_STORE_URL
                + "&referrer=utm_source%3Dfinished_cert%26utm_campaign%3Dbook_done";
        Bitmap qr = makeQr(url, 156);
        if (qr != null) {
            c.drawBitmap(qr, w - 120 - 156, h - 255, null);
            qr.recycle();
        }
        return bmp;
    }

    public static Bitmap makeQr(String content, int size) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.MARGIN, 0);
            hints.put(EncodeHintType.ERROR_CORRECTION, com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M);
            BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints);
            Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    bmp.setPixel(x, y, matrix.get(x, y) ? 0xFF111111 : 0x00000000);
                }
            }
            return bmp;
        } catch (Throwable e) {
            return null;
        }
    }

    private static void shareBitmap(Activity activity, Bitmap bmp, String title, boolean isZh) {
        try {
            File dir = new File(activity.getFilesDir(), "share");
            dir.mkdirs();
            File f = new File(dir, "finished-" + System.currentTimeMillis() + ".png");
            try (FileOutputStream out = new FileOutputStream(f)) {
                bmp.compress(Bitmap.CompressFormat.PNG, 95, out);
            }
            Uri uri = FileProvider.getUriForFile(activity, Apps.getPackageName(activity) + ".provider", f);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("image/png");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            String caption = (isZh ? "刚用 VeliRead 读完《" + title + "》" : "Just finished reading \"" + title + "\" on VeliRead")
                    + "\n\n" + ShareQuoteCard.PLAY_STORE_URL + "&referrer=utm_source%3Dfinished_cert";
            i.putExtra(Intent.EXTRA_TEXT, caption);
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
