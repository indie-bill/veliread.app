package com.foobnix.ui2.share;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.text.TextPaint;

import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.TintUtil;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Timeless 10-Edition Gallery Quote Card Renderer for VeliRead.
 *
 * Every card carries:
 *  - Full "VeliRead" brand identity (never ambiguous "VR")
 *  - Auto-localized download pitch ("VeliRead: a reader with no ads. 34 formats, offline text-to-speech, 55 languages.")
 *  - Mandatory, scannable, source-trackable download QR code (veliread.com/go?src=card&ed=XX&lang=YY)
 *  - Automatic system/app locale adaptation for dates, pitch, and scan prompt across all 55 languages.
 *
 * Ten architecturally distinct timeless editions designed to remain enduring for 10+ years:
 *   0  Broadsheet  — Signature daily calendar-leaf & cotton rag editorial print (reference-inspired)
 *   1  Classic Cloth — Classic tri-band cloth hardcover (ivory / terracotta cloth / ivory imprint)
 *   2  Margin      — Pure gallery white with scholarly left cinnabar marginalia bar
 *   3  Nocturne    — Warm obsidian letterpress with antique bronze hairline & champagne serif
 *   4  Cinnabar    — Full-bleed museum vermilion woodblock poster
 *   5  Swiss Grid  — Vignelli / Bauhaus heavy architectural rules, giant opening quote & tabular folio
 *   6  Oxford      — Deep Oxford navy clothbound with antique brass notched-corner frame
 *   7  Botanical   — Deep Walden bottle-green cloth with sage hairline & cream cotton prose
 *   8  Chapbook    — Aged Paris vellum with centered classical layout & cinnabar fleuron ornament
 *   9  Gallery     — MoMA / Tate museum off-white mat framing an elevated pure-white exhibition plaque
 */
public class ShareQuoteCard {

    public static final int T_BROADSHEET = 0;
    public static final int T_CLASSIC_CLOTH = 1;
    public static final int T_MARGIN = 2;
    public static final int T_NOCTURNE = 3;
    public static final int T_CINNABAR = 4;
    public static final int T_SWISS = 5;
    public static final int T_OXFORD = 6;
    public static final int T_BOTANICAL = 7;
    public static final int T_CHAPBOOK = 8;
    public static final int T_GALLERY = 9;

    // Backwards-compatible aliases
    public static final int T_DATE_PAPER = T_BROADSHEET;
    public static final int T_VERTICAL_SPINE_NIGHT = T_CLASSIC_CLOTH;
    public static final int T_COVER_FULL_PAPER = T_MARGIN;
    public static final int T_CINNABAR_FRAME_PAPER = T_NOCTURNE;
    public static final int T_GALLERY_NIGHT = T_CINNABAR;
    public static final int TEMPLATE_COUNT = 10;

    public static final int RATIO_4_5 = 0;   // 1080 x 1350 (Feed / Reddit / IG)
    public static final int RATIO_9_16 = 1;  // 1080 x 1920 (Stories / TikTok / Shorts)
    public static final int RATIO_1_1 = 2;   // 1080 x 1080 (X / Square)

    public static class Options {
        public int ratio = RATIO_4_5;
        public boolean cottonGrain = true;
        public boolean showDate = true;
        public boolean showQr = true; // Mandatory by default for viral download attribution
    }

    public static final String PLAY_STORE_URL =
            "https://play.google.com/store/apps/details?id=cc.omnishelf.reader";

    public static class Texts {
        public String quote = "";
        public String title = "";
        public String author = "";
        public String chapter = "";
        public String intro = "";
        public String scan = "";
        public String url = PLAY_STORE_URL;
        public String urlLabel = "Google Play · VeliRead";
        public String exLibris = "";
        public String langTag = "en";
        public String day = "";
        public String monthLabel = "";
        public String year = "";
        public String weekday = "";
        public String dateLine = "";
        public String monthYearLine = "";
        public String verticalDate = "";
    }

    private static final class Edition {
        final int outerBg;
        final int innerBg;
        final int dotColor;
        final int frameColor;
        final int accentColor;
        final int inkColor;
        final int mutedColor;
        final int ruleColor;
        final boolean darkQr;

        Edition(int outerBg, int innerBg, int dotColor, int frameColor, int accentColor,
                int inkColor, int mutedColor, int ruleColor, boolean darkQr) {
            this.outerBg = outerBg;
            this.innerBg = innerBg;
            this.dotColor = dotColor;
            this.frameColor = frameColor;
            this.accentColor = accentColor;
            this.inkColor = inkColor;
            this.mutedColor = mutedColor;
            this.ruleColor = ruleColor;
            this.darkQr = darkQr;
        }
    }

    private static final class Block {
        final String[] lines;
        final float size;
        final float leading;

        Block(String[] lines, float size, float leading) {
            this.lines = lines;
            this.size = size;
            this.leading = leading;
        }

        float height() {
            return lines.length * leading;
        }
    }

    private final Context context;
    private final Texts texts;
    private final int template;
    private final Bitmap cover;
    private final Options options;
    private final int width;
    private final int height;

    private ShareQuoteCard(Context context, Texts texts, int template, Bitmap cover, Options options) {
        this.context = context;
        this.texts = texts == null ? new Texts() : texts;
        this.template = Math.max(0, Math.min(TEMPLATE_COUNT - 1, template));
        this.cover = cover;
        this.options = options == null ? new Options() : options;
        this.width = 1080;
        if (this.options.ratio == RATIO_9_16) {
            this.height = 1920;
        } else if (this.options.ratio == RATIO_1_1) {
            this.height = 1080;
        } else {
            this.height = 1350;
        }
    }

    public static ShareQuoteCard create(Context context, Texts texts, int template, Bitmap cover) {
        return new ShareQuoteCard(context, texts, template, cover, new Options());
    }

    public static ShareQuoteCard create(Context context, Texts texts, int template, Bitmap cover, Options options) {
        return new ShareQuoteCard(context, texts, template, cover, options);
    }

    public static Locale activeLocale(Context context) {
        try {
            if (context != null && context.getResources() != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    Locale loc = context.getResources().getConfiguration().getLocales().get(0);
                    if (loc != null) return loc;
                } else {
                    //noinspection deprecation
                    Locale loc = context.getResources().getConfiguration().locale;
                    if (loc != null) return loc;
                }
            }
        } catch (Throwable ignored) {
        }
        return Locale.getDefault();
    }

    public static void fillDates(Texts t) {
        fillDates(t, null);
    }

    public static void fillDates(Texts t, Context context) {
        Locale loc = activeLocale(context);
        Date now = new Date();
        boolean isZh = "zh".equalsIgnoreCase(loc.getLanguage());
        boolean isJa = "ja".equalsIgnoreCase(loc.getLanguage());
        t.langTag = loc.toLanguageTag();
        t.day = new SimpleDateFormat("dd", Locale.US).format(now);
        t.year = new SimpleDateFormat("yyyy", Locale.US).format(now);
        t.monthLabel = isZh || isJa
                ? new SimpleDateFormat("MMMM", loc).format(now)
                : new SimpleDateFormat("MMMM", loc).format(now).toUpperCase(loc);
        t.weekday = new SimpleDateFormat("EEEE", loc).format(now);
        if (isZh || isJa) {
            t.dateLine = new SimpleDateFormat("yyyy年M月d日", loc).format(now);
        } else {
            t.dateLine = new SimpleDateFormat("MMM dd, yyyy", loc).format(now).toUpperCase(loc);
        }
        t.monthYearLine = t.monthLabel + " " + t.year;
        t.verticalDate = t.dateLine;
    }

    /**
     * Builds a direct, scannable, Play Console UTM-trackable app download URL:
     * https://play.google.com/store/apps/details?id=cc.omnishelf.reader&referrer=utm_source%3Dcard%26utm_campaign%3De01
     */
    private String buildTrackableQrUrl() {
        return String.format(Locale.US,
                "%s&referrer=utm_source%%3Dcard%%26utm_medium%%3Dqr%%26utm_campaign%%3De%02d",
                PLAY_STORE_URL, template + 1);
    }

    public static void pruneOldCards(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null || files.length <= 8) return;
        long cutoff = System.currentTimeMillis() - 7L * 24L * 3600L * 1000L;
        for (File f : files) {
            if (f != null && f.lastModified() < cutoff) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }

    private Edition editionFor(int t) {
        switch (t) {
            case T_CLASSIC_CLOTH:
                return new Edition(
                        0xFFF8F4EC, 0xFFC0492E, 0x101C1917, 0xFFD9CFBE, 0xFFB83B28,
                        0xFFFAF6EE, 0xFF6B6258, 0xFFDAD1C2, true);
            case T_MARGIN:
                return new Edition(
                        0xFFF3F0E9, 0xFFFFFFFF, 0x101C1917, 0xFFE3DDD2, 0xFFB83B28,
                        0xFF1A1816, 0xFF6F685F, 0xFFE4DDD1, true);
            case T_NOCTURNE:
                return new Edition(
                        0xFF0E0D0C, 0xFF161412, 0x12FFFFFF, 0xFF332E28, 0xFFD45C46,
                        0xFFF0EAE0, 0xFF9F9689, 0xFF2E2A25, false);
            case T_CINNABAR:
                return new Edition(
                        0xFFA63424, 0xFFA63424, 0x16FFFFFF, 0x45FFF8F0, 0xFFF7DFD2,
                        0xFFFCF7F0, 0xFFE6C8BA, 0x40FFF8F0, false);
            case T_SWISS:
                return new Edition(
                        0xFFF4F2EC, 0xFFF4F2EC, 0x0E1C1917, 0xFF191715, 0xFFB83B28,
                        0xFF141311, 0xFF645E56, 0xFF191715, true);
            case T_OXFORD:
                return new Edition(
                        0xFF121E2B, 0xFF172536, 0x10E8D4A8, 0xFFC6A76C, 0xFFC6A76C,
                        0xFFF4EFE6, 0xFFA9B6C9, 0x52C6A76C, false);
            case T_BOTANICAL:
                return new Edition(
                        0xFF14241D, 0xFF1A2E25, 0x10D4E2D8, 0xFF4E685B, 0xFFD8785B,
                        0xFFF3EFE4, 0xFFA5B9AD, 0xFF3A5246, false);
            case T_CHAPBOOK:
                return new Edition(
                        0xFFE7DAC0, 0xFFF2E8D2, 0x185C4B34, 0xFFC9B99A, 0xFFB03A27,
                        0xFF221A13, 0xFF6E5F4D, 0xFFCDBFA3, true);
            case T_GALLERY:
                return new Edition(
                        0xFFEAE7DF, 0xFFFFFFFF, 0x0C1C1917, 0xFFD9D4C9, 0xFFB83B28,
                        0xFF191715, 0xFF6E675E, 0xFFDDD7CC, true);
            case T_BROADSHEET:
            default:
                return new Edition(
                        0xFFF7F4EE, 0xFFF7F4EE, 0x166B5E4F, 0xFFDFD8CA, 0xFFB83B28,
                        0xFF1B1917, 0xFF6C655C, 0xFFDCD5C7, true);
        }
    }

    public Bitmap render() {
        Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Edition ed = editionFor(template);

        String rawQuote = texts.quote == null ? "" : texts.quote.trim().replaceAll("\\s+", " ");
        boolean quoteIsCjk = containsCjk(rawQuote);
        Typeface serifRegular = resolveSerif(quoteIsCjk, false);
        Typeface serifBold = resolveSerif(quoteIsCjk, true);
        Typeface serifItalic = Typeface.create(serifRegular, Typeface.ITALIC);
        Typeface sansRegular = Typeface.create("sans-serif", Typeface.NORMAL);
        Typeface sansBold = Typeface.create("sans-serif", Typeface.BOLD);
        Typeface mono = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL);

        switch (template) {
            case T_BROADSHEET:
                renderDailyBroadsheet(c, ed, rawQuote, quoteIsCjk, serifRegular, serifBold, sansRegular, sansBold, mono);
                break;
            case T_CLASSIC_CLOTH:
                renderClassicCloth(c, ed, rawQuote, quoteIsCjk, serifRegular, serifBold, sansRegular, mono);
                break;
            case T_SWISS:
                renderSwissGrid(c, ed, rawQuote, quoteIsCjk, serifRegular, serifBold, sansRegular, mono);
                break;
            case T_CHAPBOOK:
                renderChapbook(c, ed, rawQuote, quoteIsCjk, serifRegular, serifBold, serifItalic, sansRegular, mono);
                break;
            case T_GALLERY:
                renderGalleryMat(c, ed, rawQuote, quoteIsCjk, serifRegular, serifBold, sansRegular, mono);
                break;
            case T_OXFORD:
                renderOxfordCloth(c, ed, rawQuote, quoteIsCjk, serifRegular, serifBold, sansRegular, mono);
                break;
            case T_BOTANICAL:
                renderEditorialFrame(c, ed, rawQuote, quoteIsCjk, serifRegular, serifBold, sansRegular, mono, false, false, true);
                break;
            case T_MARGIN:
                renderEditorialFrame(c, ed, rawQuote, quoteIsCjk, serifRegular, serifBold, sansRegular, mono, false, true, false);
                break;
            case T_NOCTURNE:
                renderEditorialFrame(c, ed, rawQuote, quoteIsCjk, serifRegular, serifBold, sansRegular, mono, true, false, false);
                break;
            case T_CINNABAR:
                renderEditorialFrame(c, ed, rawQuote, quoteIsCjk, serifRegular, serifBold, sansRegular, mono, false, false, false);
                break;
            default:
                renderDailyBroadsheet(c, ed, rawQuote, quoteIsCjk, serifRegular, serifBold, sansRegular, sansBold, mono);
                break;
        }

        if (options.cottonGrain) {
            boolean lightCanvas = (template == T_BROADSHEET || template == T_CLASSIC_CLOTH || template == T_MARGIN
                    || template == T_SWISS || template == T_CHAPBOOK || template == T_GALLERY);
            drawCottonGrain(c, lightCanvas);
        }
        return out;
    }

    /**
     * Edition 0: BROADSHEET (Daily Calendar Leaf — inspired by the timeless calendar-page aesthetic).
     * Clean warm rag paper, cinnabar top dash + localized month / bold day / year / weekday,
     * generous serif prose, source citation, dashed divider, and VeliRead localized pitch + trackable QR.
     */
    private void renderDailyBroadsheet(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                                       Typeface serifRegular, Typeface serifBold,
                                       Typeface sansRegular, Typeface sansBold, Typeface mono) {
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, bg);

        float padX = 88f;
        float topY = (options.ratio == RATIO_1_1) ? 72f : 92f;
        float footerTop = height - 274f;
        float quoteTop;

        if (options.showDate) {
            // Short cinnabar accent dash at top-left
            Paint dash = new Paint(Paint.ANTI_ALIAS_FLAG);
            dash.setColor(ed.accentColor);
            dash.setStrokeWidth(4.5f);
            c.drawLine(padX, topY, padX + 46f, topY, dash);

            // Month label
            TextPaint monthP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            monthP.setTypeface(sansRegular);
            monthP.setTextSize(22f);
            monthP.setLetterSpacing(0.10f);
            monthP.setColor(ed.mutedColor);
            c.drawText(texts.monthLabel, padX, topY + 38f, monthP);

            // Bold iconic Day numeral
            TextPaint dayP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            dayP.setTypeface(sansBold);
            dayP.setTextSize(options.ratio == RATIO_1_1 ? 116f : 148f);
            dayP.setColor(ed.inkColor);
            float dayBaseY = topY + (options.ratio == RATIO_1_1 ? 142f : 176f);
            c.drawText(texts.day, padX - 6f, dayBaseY, dayP);

            // Year & Weekday stacked cleanly
            TextPaint yearP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            yearP.setTypeface(sansRegular);
            yearP.setTextSize(options.ratio == RATIO_1_1 ? 36f : 44f);
            yearP.setColor(ed.inkColor);
            float yearY = dayBaseY + (options.ratio == RATIO_1_1 ? 48f : 62f);
            c.drawText(texts.year, padX, yearY, yearP);

            TextPaint wkP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            wkP.setTypeface(serifRegular);
            wkP.setTextSize(26f);
            wkP.setColor(ed.mutedColor);
            c.drawText(texts.weekday, padX, yearY + 38f, wkP);

            // Subtle solid rule separating calendar head from excerpt
            Paint rule = new Paint(Paint.ANTI_ALIAS_FLAG);
            rule.setColor(ed.ruleColor);
            rule.setStrokeWidth(1.5f);
            float ruleY = yearY + 72f;
            c.drawLine(padX, ruleY, width - padX, ruleY, rule);
            quoteTop = ruleY + 56f;
        } else {
            quoteTop = topY + 40f;
        }

        // Excerpt prose + source line
        float quoteBottom = footerTop - 84f;
        float availH = Math.max(180f, quoteBottom - quoteTop);
        String displayQuote = formatQuote(rawQuote, isCjk);
        Block block = fitQuoteBlock(displayQuote, serifRegular, width - padX * 2f, availH, isCjk, 0.94f);
        float startY = quoteTop + (availH - block.height()) * 0.36f;
        drawQuoteLines(c, block, serifRegular, ed.inkColor, padX, startY, false, 0f);

        // Book / author attribution line cleanly right under the excerpt
        drawBookCitation(c, ed, serifRegular, padX, startY + block.height() + 34f, width - padX * 2f, false, 0f);

        // Dashed divider + VeliRead localized pitch + trackable download QR
        drawDashedRule(c, padX, width - padX, footerTop, ed.ruleColor);
        drawVeliReadFooter(c, ed, serifRegular, serifBold, sansRegular, mono, padX, width - padX, footerTop, height, false);
    }

    /**
     * Standard framed gallery layout used by Margin, Nocturne, Cinnabar & Botanical.
     */
    private void renderEditorialFrame(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                                      Typeface serifRegular, Typeface serifBold, Typeface sansRegular,
                                      Typeface mono, boolean showDots, boolean leftBar, boolean topAccentRule) {
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, bg);

        if (showDots) {
            drawDotGrid(c, ed.dotColor);
        }

        float outerPad = width * 0.056f;
        float frameRadius = 22f;
        RectF innerRect = new RectF(outerPad, outerPad, width - outerPad, height - outerPad);

        Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cardPaint.setColor(ed.innerBg);
        c.drawRoundRect(innerRect, frameRadius, frameRadius, cardPaint);

        Paint framePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        framePaint.setStyle(Paint.Style.STROKE);
        framePaint.setColor(ed.frameColor);
        framePaint.setStrokeWidth(2f);
        c.drawRoundRect(innerRect, frameRadius, frameRadius, framePaint);

        RectF insetRect = new RectF(innerRect.left + 12f, innerRect.top + 12f,
                innerRect.right - 12f, innerRect.bottom - 12f);
        framePaint.setStrokeWidth(1.1f);
        framePaint.setAlpha(120);
        c.drawRoundRect(insetRect, frameRadius - 8f, frameRadius - 8f, framePaint);

        float contentLeft = innerRect.left + 64f;
        float contentRight = innerRect.right - 64f;
        float contentWidth = contentRight - contentLeft;

        float headerY = innerRect.top + 72f;
        drawRunningHeader(c, ed, serifBold, mono, contentLeft, contentRight, headerY);

        if (topAccentRule) {
            Paint accentLine = new Paint(Paint.ANTI_ALIAS_FLAG);
            accentLine.setColor(ed.accentColor);
            accentLine.setStrokeWidth(2.5f);
            c.drawLine(contentLeft, headerY + 24f, contentLeft + 74f, headerY + 24f, accentLine);
        }

        float footerRuleY = innerRect.bottom - 270f;
        float quoteTop = headerY + 62f;
        float quoteBottom = footerRuleY - 82f;
        float availH = Math.max(200f, quoteBottom - quoteTop);

        float barOffset = leftBar ? 40f : 0f;
        String displayQuote = formatQuote(rawQuote, isCjk);
        Block block = fitQuoteBlock(displayQuote, serifRegular, contentWidth - barOffset, availH, isCjk, 0.96f);

        float blockStartY = quoteTop + (availH - block.height()) * 0.42f;

        if (leftBar) {
            Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
            bar.setColor(ed.accentColor);
            bar.setStrokeCap(Paint.Cap.ROUND);
            bar.setStrokeWidth(7f);
            float barTop = blockStartY - block.size * 0.12f;
            float barBot = blockStartY + block.height() - (block.leading - block.size) + block.size * 0.12f;
            c.drawLine(contentLeft + 6f, barTop, contentLeft + 6f, barBot, bar);
        }

        drawQuoteLines(c, block, serifRegular, ed.inkColor, contentLeft + barOffset, blockStartY, false, 0f);
        drawBookCitation(c, ed, serifRegular, contentLeft + barOffset, blockStartY + block.height() + 30f, contentWidth - barOffset, false, 0f);

        drawDashedRule(c, contentLeft, contentRight, footerRuleY, ed.ruleColor);
        drawVeliReadFooter(c, ed, serifRegular, serifBold, sansRegular, mono, contentLeft, contentRight, footerRuleY, innerRect.bottom, true);
    }

    /**
     * Edition 1: CLASSIC CLOTH — Classic Tri-Band Hardcover (ivory header / cloth prose band / ivory VeliRead footer).
     */
    private void renderClassicCloth(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                               Typeface serifRegular, Typeface serifBold, Typeface sansRegular, Typeface mono) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, p);

        float bandTop = height * 0.135f;
        float bandBottom = height - 274f;
        float padX = 82f;

        TextPaint topMeta = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        topMeta.setTypeface(serifBold);
        topMeta.setTextSize(24f);
        topMeta.setColor(ed.accentColor);
        c.drawText("VeliRead", padX, bandTop - 44f, topMeta);

        if (options.showDate && texts.dateLine != null && !texts.dateLine.isEmpty()) {
            TextPaint dp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            dp.setTypeface(mono);
            dp.setTextSize(18f);
            dp.setLetterSpacing(0.10f);
            dp.setColor(ed.mutedColor);
            c.drawText(texts.dateLine, width - padX - dp.measureText(texts.dateLine), bandTop - 44f, dp);
        }

        // Center cloth pigment band
        p.setColor(ed.innerBg);
        c.drawRect(0, bandTop, width, bandBottom, p);

        Paint rule = new Paint(Paint.ANTI_ALIAS_FLAG);
        rule.setColor(0x55FAF6EE);
        rule.setStrokeWidth(2f);
        c.drawLine(padX, bandTop + 30f, width - padX, bandTop + 30f, rule);
        c.drawLine(padX, bandBottom - 30f, width - padX, bandBottom - 30f, rule);

        float quoteTop = bandTop + 76f;
        float quoteBottom = bandBottom - 110f;
        float availH = Math.max(190f, quoteBottom - quoteTop);
        String displayQuote = formatQuote(rawQuote, isCjk);
        Block block = fitQuoteBlock(displayQuote, serifRegular, width - padX * 2f, availH, isCjk, 0.94f);
        float startY = quoteTop + (availH - block.height()) * 0.44f;
        drawQuoteLines(c, block, serifRegular, ed.inkColor, padX, startY, false, 0f);

        // Citation in warm ivory right inside the lower part of cloth band
        Edition clothCite = new Edition(ed.innerBg, ed.innerBg, 0, 0, ed.inkColor, ed.inkColor, 0xFFEAD7CC, 0, false);
        drawBookCitation(c, clothCite, serifRegular, padX, startY + block.height() + 28f, width - padX * 2f, false, 0f);

        // Bottom ivory VeliRead pitch + trackable download QR
        Edition ivoryFoot = new Edition(
                ed.outerBg, ed.outerBg, 0, ed.frameColor, ed.accentColor,
                0xFF1B1917, 0xFF6B6258, 0xFFD9CFBE, true);
        drawVeliReadFooter(c, ivoryFoot, serifRegular, serifBold, sansRegular, mono, padX, width - padX, bandBottom, height, false);
    }

    /**
     * Edition 5: SWISS GRID — Vignelli / Bauhaus Architectural Rules + Giant Opening Quote + VeliRead Footer.
     */
    private void renderSwissGrid(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                                 Typeface serifRegular, Typeface serifBold, Typeface sansRegular, Typeface mono) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, p);

        float padX = 82f;
        float topRuleY = 82f;

        p.setColor(ed.inkColor);
        c.drawRect(padX, topRuleY, width - padX, topRuleY + 8f, p);

        TextPaint meta = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        meta.setTypeface(serifBold);
        meta.setTextSize(22f);
        meta.setColor(ed.inkColor);
        c.drawText("VeliRead", padX, topRuleY + 44f, meta);

        if (options.showDate && texts.dateLine != null && !texts.dateLine.isEmpty()) {
            TextPaint dp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            dp.setTypeface(mono);
            dp.setTextSize(18f);
            dp.setLetterSpacing(0.10f);
            dp.setColor(ed.mutedColor);
            c.drawText(texts.dateLine, width - padX - dp.measureText(texts.dateLine), topRuleY + 44f, dp);
        }

        Paint hair = new Paint(Paint.ANTI_ALIAS_FLAG);
        hair.setColor(0x38191715);
        hair.setStrokeWidth(1.5f);
        c.drawLine(padX, topRuleY + 64f, width - padX, topRuleY + 64f, hair);

        TextPaint giantQ = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        giantQ.setTypeface(serifBold);
        giantQ.setTextSize(140f);
        giantQ.setColor(ed.accentColor);
        c.drawText("\u201C", padX - 8f, topRuleY + 196f, giantQ);

        float footerRuleY = height - 274f;
        float quoteTop = topRuleY + 192f;
        float quoteBottom = footerRuleY - 82f;
        float availH = Math.max(190f, quoteBottom - quoteTop);
        Block block = fitQuoteBlock(rawQuote, serifRegular, width - padX * 2f, availH, isCjk, 0.94f);
        float startY = quoteTop + (availH - block.height()) * 0.34f;
        drawQuoteLines(c, block, serifRegular, ed.inkColor, padX, startY, false, 0f);
        drawBookCitation(c, ed, serifRegular, padX, startY + block.height() + 30f, width - padX * 2f, false, 0f);

        p.setColor(ed.inkColor);
        c.drawRect(padX, footerRuleY, width - padX, footerRuleY + 4f, p);
        drawVeliReadFooter(c, ed, serifRegular, serifBold, sansRegular, mono, padX, width - padX, footerRuleY, height, false);
    }

    /**
     * Edition 6: OXFORD — British Library Clothbound with Antique Brass Notched Corners.
     */
    private void renderOxfordCloth(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                                   Typeface serifRegular, Typeface serifBold, Typeface sansRegular, Typeface mono) {
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, bg);

        float pad = width * 0.056f;
        RectF inner = new RectF(pad, pad, width - pad, height - pad);
        bg.setColor(ed.innerBg);
        c.drawRect(inner, bg);

        Paint brass = new Paint(Paint.ANTI_ALIAS_FLAG);
        brass.setStyle(Paint.Style.STROKE);
        brass.setColor(ed.frameColor);
        brass.setStrokeWidth(2.4f);
        c.drawRect(inner, brass);

        RectF inset = new RectF(inner.left + 14f, inner.top + 14f, inner.right - 14f, inner.bottom - 14f);
        brass.setStrokeWidth(1.2f);
        brass.setAlpha(180);
        c.drawRect(inset, brass);

        float k = 28f;
        brass.setAlpha(255);
        brass.setStrokeWidth(3f);
        c.drawLine(inset.left, inset.top + k, inset.left + k, inset.top, brass);
        c.drawLine(inset.right - k, inset.top, inset.right, inset.top + k, brass);
        c.drawLine(inset.left, inset.bottom - k, inset.left + k, inset.bottom, brass);
        c.drawLine(inset.right - k, inset.bottom, inset.right, inset.bottom - k, brass);

        float contentLeft = inner.left + 68f;
        float contentRight = inner.right - 68f;
        float headerY = inner.top + 76f;
        drawRunningHeader(c, ed, serifBold, mono, contentLeft, contentRight, headerY);

        float footerRuleY = inner.bottom - 270f;
        float quoteTop = headerY + 62f;
        float quoteBottom = footerRuleY - 82f;
        float availH = Math.max(190f, quoteBottom - quoteTop);
        String displayQuote = formatQuote(rawQuote, isCjk);
        Block block = fitQuoteBlock(displayQuote, serifRegular, contentRight - contentLeft, availH, isCjk, 0.94f);
        float startY = quoteTop + (availH - block.height()) * 0.42f;
        drawQuoteLines(c, block, serifRegular, ed.inkColor, contentLeft, startY, false, 0f);
        drawBookCitation(c, ed, serifRegular, contentLeft, startY + block.height() + 30f, contentRight - contentLeft, false, 0f);

        drawDashedRule(c, contentLeft, contentRight, footerRuleY, ed.ruleColor);
        drawVeliReadFooter(c, ed, serifRegular, serifBold, sansRegular, mono, contentLeft, contentRight, footerRuleY, inner.bottom, true);
    }

    /**
     * Edition 8: CHAPBOOK — Aged Paris Vellum with Centered Classical Composition & Cinnabar Fleuron.
     */
    private void renderChapbook(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                                Typeface serifRegular, Typeface serifBold, Typeface serifItalic,
                                Typeface sansRegular, Typeface mono) {
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, bg);
        drawDotGrid(c, ed.dotColor);

        float pad = width * 0.058f;
        RectF inner = new RectF(pad, pad, width - pad, height - pad);
        bg.setColor(ed.innerBg);
        c.drawRoundRect(inner, 18f, 18f, bg);

        Paint frame = new Paint(Paint.ANTI_ALIAS_FLAG);
        frame.setStyle(Paint.Style.STROKE);
        frame.setColor(ed.frameColor);
        frame.setStrokeWidth(2f);
        c.drawRoundRect(inner, 18f, 18f, frame);

        float cx = width / 2f;
        float contentLeft = inner.left + 64f;
        float contentRight = inner.right - 64f;
        float maxW = contentRight - contentLeft - 24f;

        TextPaint orn = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        orn.setTypeface(serifRegular);
        orn.setTextSize(44f);
        orn.setColor(ed.accentColor);
        orn.setTextAlign(Paint.Align.CENTER);
        float ornY = inner.top + 106f;
        c.drawText("\u2766", cx, ornY, orn);

        float footerRuleY = inner.bottom - 270f;
        float quoteTop = ornY + 46f;
        float quoteBottom = footerRuleY - 92f;
        float availH = Math.max(190f, quoteBottom - quoteTop);
        String displayQuote = formatQuote(rawQuote, isCjk);
        Block block = fitQuoteBlock(displayQuote, serifRegular, maxW, availH, isCjk, 0.92f);
        float startY = quoteTop + (availH - block.height()) * 0.42f;
        drawQuoteLines(c, block, serifRegular, ed.inkColor, contentLeft + 12f, startY, true, cx);

        // Centered book attribution
        drawBookCitation(c, ed, serifItalic, contentLeft, startY + block.height() + 34f, maxW, true, cx);

        drawDashedRule(c, contentLeft, contentRight, footerRuleY, ed.ruleColor);
        drawVeliReadFooter(c, ed, serifRegular, serifBold, sansRegular, mono, contentLeft, contentRight, footerRuleY, inner.bottom, true);
    }

    /**
     * Edition 9: GALLERY MAT — MoMA / Tate Modern Museum Mat framing an elevated white exhibition plaque.
     */
    private void renderGalleryMat(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                                  Typeface serifRegular, Typeface serifBold, Typeface sansRegular, Typeface mono) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, p);

        float matX = width * 0.088f;
        float matTop = height * 0.075f;
        float plaqueBottom = height - 274f;
        RectF plaque = new RectF(matX, matTop, width - matX, plaqueBottom);

        Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadow.setColor(0x16191715);
        c.drawRoundRect(new RectF(plaque.left + 4f, plaque.top + 8f, plaque.right + 4f, plaque.bottom + 10f), 8f, 8f, shadow);

        p.setColor(ed.innerBg);
        c.drawRoundRect(plaque, 8f, 8f, p);

        Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        edge.setStyle(Paint.Style.STROKE);
        edge.setColor(ed.frameColor);
        edge.setStrokeWidth(1.5f);
        c.drawRoundRect(plaque, 8f, 8f, edge);

        p.setColor(ed.accentColor);
        c.drawCircle(width / 2f, plaque.top + 48f, 6f, p);

        float maxW = plaque.width() - 120f;
        float qTop = plaque.top + 88f;
        float qBot = plaque.bottom - 94f;
        float availH = Math.max(180f, qBot - qTop);
        String displayQuote = formatQuote(rawQuote, isCjk);
        Block block = fitQuoteBlock(displayQuote, serifRegular, maxW, availH, isCjk, 0.88f);
        float startY = qTop + (availH - block.height()) * 0.44f;
        drawQuoteLines(c, block, serifRegular, ed.inkColor, plaque.left + 60f, startY, true, width / 2f);
        drawBookCitation(c, ed, serifRegular, plaque.left + 60f, startY + block.height() + 30f, maxW, true, width / 2f);

        drawVeliReadFooter(c, ed, serifRegular, serifBold, sansRegular, mono, matX, width - matX, plaqueBottom, height, false);
    }

    private void drawRunningHeader(Canvas c, Edition ed, Typeface serifBold, Typeface mono,
                                   float left, float right, float y) {
        TextPaint brand = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        brand.setTypeface(serifBold);
        brand.setTextSize(23f);
        brand.setColor(ed.accentColor);
        c.drawText("VeliRead", left, y, brand);

        if (options.showDate && texts.dateLine != null && !texts.dateLine.isEmpty()) {
            TextPaint dp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            dp.setTypeface(mono);
            dp.setTextSize(18f);
            dp.setLetterSpacing(0.08f);
            dp.setColor(ed.mutedColor);
            c.drawText(texts.dateLine, right - dp.measureText(texts.dateLine), y, dp);
        }
    }

    /**
     * Subtle book & author citation line right below the excerpt.
     */
    private void drawBookCitation(Canvas c, Edition ed, Typeface tf, float left, float y,
                                  float maxW, boolean centered, float cx) {
        String title = texts.title == null ? "" : texts.title.trim();
        String author = texts.author == null ? "" : texts.author.trim();
        if (title.isEmpty() && author.isEmpty()) return;
        // Deduplicate author when title already contains author (prevents "VeliRead — ... · VeliRead")
        boolean dupAuthor = !title.isEmpty() && !author.isEmpty()
                && title.toLowerCase(Locale.US).contains(author.toLowerCase(Locale.US));
        StringBuilder sb = new StringBuilder("\u2014  ");
        if (!title.isEmpty()) sb.append(title);
        if (!author.isEmpty() && !dupAuthor) {
            if (!title.isEmpty()) sb.append("  \u00B7  ");
            sb.append(author);
        }
        TextPaint cp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        cp.setTypeface(tf);
        cp.setTextSize(24f);
        cp.setColor(ed.mutedColor);
        if (centered) {
            cp.setTextAlign(Paint.Align.CENTER);
        }
        String line = ellipsize(sb.toString(), cp, maxW);
        c.drawText(line, centered ? cx : left, y, cp);
    }

    /**
     * Unified, timeless, reference-matched VeliRead conversion footer on EVERY card:
     *  Left:  — (cinnabar dash)
     *         VeliRead (full brand name, never VR)
     *         Auto-localized pitch ("a reader with no ads. 34 formats, offline text-to-speech, 55 languages.")
     *  Right: Auto-localized scan prompt ("Scan to read" / "扫码 · 读同款")
     *         Scannable source-trackable QR code (veliread.com/go?src=card&ed=XX&lang=YY)
     *         veliread.com
     */
    private void drawVeliReadFooter(Canvas c, Edition ed, Typeface serifRegular, Typeface serifBold,
                                    Typeface sansRegular, Typeface mono,
                                    float left, float right, float ruleY, float bottomBound, boolean isFramed) {
        float zoneH = Math.max(240f, bottomBound - ruleY);
        float qrSize = options.showQr ? (isFramed ? 156f : 164f) : 0f;
        float qrColGap = 40f;
        float qrColW = options.showQr ? (qrSize + qrColGap) : 0f;
        float leftMaxW = (right - left) - qrColW;

        // Pre-measure left copy block so left and right groups vertically center in [ruleY, bottomBound]
        String pitch = stripBrandPrefix(safeString(R.string.vr_footer_copy,
                "No ads, no sign-in, no paywall. Open 34 formats like PDF/EPUB offline, 92 languages, read aloud."));
        boolean pitchCjk = containsCjk(pitch);
        TextPaint pitchP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        pitchP.setTypeface(resolveSerif(pitchCjk, false));
        pitchP.setTextSize(pitchCjk ? 22f : 21f);
        pitchP.setColor(ed.inkColor);
        pitchP.setAlpha(232);

        android.text.StaticLayout pitchLayout = android.text.StaticLayout.Builder
                .obtain(pitch, 0, pitch.length(), pitchP, (int) Math.max(120, leftMaxW))
                .setLineSpacing(6f, 1.16f)
                .setMaxLines(4)
                .build();

        float leftBrandHeaderH = 72f;
        float leftGroupH = leftBrandHeaderH + pitchLayout.getHeight();
        float leftTopY = ruleY + Math.max(28f, (zoneH - leftGroupH) / 2f);

        // Short cinnabar accent dash above "VeliRead"
        Paint dash = new Paint(Paint.ANTI_ALIAS_FLAG);
        dash.setColor(ed.accentColor);
        dash.setStrokeWidth(3.5f);
        c.drawLine(left, leftTopY + 8f, left + 36f, leftTopY + 8f, dash);

        // Full brand name "VeliRead" + optional personalized Ex Libris cinnabar stamp
        TextPaint brandP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        brandP.setTypeface(serifBold);
        brandP.setTextSize(30f);
        brandP.setColor(ed.accentColor);
        c.drawText("VeliRead", left, leftTopY + 48f, brandP);

        if (texts.exLibris != null && !texts.exLibris.trim().isEmpty()) {
            String rawSeal = texts.exLibris.trim();
            boolean sealCjk = containsCjk(rawSeal);
            String sealLabel = sealCjk ? (rawSeal + " · 藏书") : ("EX LIBRIS · " + rawSeal.toUpperCase(Locale.US));
            TextPaint sealP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            sealP.setTypeface(sealCjk ? resolveSerif(true, true) : mono);
            sealP.setTextSize(sealCjk ? 17.5f : 15f);
            sealP.setLetterSpacing(sealCjk ? 0.04f : 0.08f);
            sealP.setColor(ed.accentColor);
            float sx = left + brandP.measureText("VeliRead") + 16f;
            float availSealW = (left + leftMaxW) - sx - 12f;
            if (availSealW > 60f) {
                String fitted = ellipsize(sealLabel, sealP, availSealW);
                float tw = sealP.measureText(fitted);
                Paint box = new Paint(Paint.ANTI_ALIAS_FLAG);
                box.setStyle(Paint.Style.STROKE);
                box.setStrokeWidth(2f);
                box.setColor(ed.accentColor);
                box.setAlpha(185);
                RectF rf = new RectF(sx, leftTopY + 21f, sx + tw + 18f, leftTopY + 53f);
                c.drawRoundRect(rf, 5f, 5f, box);
                c.drawText(fitted, sx + 9f, leftTopY + 43f, sealP);
            }
        }

        c.save();
        c.translate(left, leftTopY + leftBrandHeaderH);
        pitchLayout.draw(c);
        c.restore();

        // Right column: strictly vertically centered [QR + 19px gap + bold "Google Play"] inside [ruleY, bottomBound]
        if (options.showQr) {
            float qrLabelGap = 19f;
            float qrLabelH = 19f;
            float rightGroupH = qrSize + qrLabelGap + qrLabelH;
            float qrY = ruleY + (zoneH - rightGroupH) / 2f;
            if (qrY < ruleY + 28f) qrY = ruleY + 28f;
            float maxQrY = bottomBound - 36f - rightGroupH;
            if (qrY > maxQrY) qrY = maxQrY;

            float qrX = right - qrSize;
            float qrCenterX = qrX + qrSize / 2f;
            drawQrCode(c, qrX, qrY, (int) qrSize, ed.darkQr);

            TextPaint domP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            domP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            domP.setTextSize(19f);
            domP.setLetterSpacing(0.04f);
            domP.setColor(ed.inkColor);
            domP.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fm = domP.getFontMetrics();
            float gpBaseline = qrY + qrSize + qrLabelGap - fm.ascent;
            c.drawText("Google Play", qrCenterX, gpBaseline, domP);
        }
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

    private String resolvePitchText() {
        String raw = texts.intro;
        if (raw == null || raw.trim().isEmpty()) {
            raw = safeString(R.string.share_card_intro,
                    "VeliRead: No ads, login, or paywalls. Fast offline PDF/EPUB, 34 formats, 92-language TTS.");
        }
        String trimmed = raw.trim();
        // Strip leading "VeliRead:" or "VeliRead：" since "VeliRead" is already set cleanly above
        if (trimmed.startsWith("VeliRead：")) {
            trimmed = trimmed.substring("VeliRead：".length()).trim();
        } else if (trimmed.startsWith("VeliRead:")) {
            trimmed = trimmed.substring("VeliRead:".length()).trim();
        }
        return trimmed;
    }

    private String safeString(int resId, String fallback) {
        try {
            if (context != null) {
                String s = context.getString(resId);
                if (s != null && !s.trim().isEmpty()) return s;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private void drawDashedRule(Canvas c, float left, float right, float y, int color) {
        Paint dp = new Paint(Paint.ANTI_ALIAS_FLAG);
        dp.setStyle(Paint.Style.STROKE);
        dp.setColor(color);
        dp.setStrokeWidth(1.5f);
        dp.setPathEffect(new DashPathEffect(new float[]{8f, 8f}, 0f));
        c.drawLine(left, y, right, y, dp);
    }

    private void drawQuoteLines(Canvas c, Block block, Typeface serif, int color,
                                float x, float startY, boolean centered, float centerX) {
        TextPaint qp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        qp.setTypeface(serif);
        qp.setTextSize(block.size);
        qp.setColor(color);
        if (centered) {
            qp.setTextAlign(Paint.Align.CENTER);
        }
        Paint.FontMetrics fm = qp.getFontMetrics();
        float baseline = startY - fm.ascent;
        for (String line : block.lines) {
            c.drawText(line, centered ? centerX : x, baseline, qp);
            baseline += block.leading;
        }
    }

    private String formatQuote(String raw, boolean isCjk) {
        if (raw.isEmpty()) return "";
        if (raw.startsWith("\u201C") || raw.startsWith("\"") || raw.startsWith("\u300C")) {
            return raw;
        }
        return isCjk ? ("\u300C" + raw + "\u300D") : ("\u201C" + raw + "\u201D");
    }

    private void drawDotGrid(Canvas c, int dotColor) {
        Paint dp = new Paint(Paint.ANTI_ALIAS_FLAG);
        dp.setColor(dotColor);
        float step = 30f;
        for (float y = step * 0.7f; y < height; y += step) {
            for (float x = step * 0.7f; x < width; x += step) {
                c.drawCircle(x, y, 2.0f, dp);
            }
        }
    }

    private void drawCottonGrain(Canvas c, boolean lightPaper) {
        Paint gp = new Paint();
        Random rng = new Random(template * 1337L + width * 31L + height);
        int speckles = (int) ((width * (long) height) / 1200L);
        for (int i = 0; i < speckles; i++) {
            int x = rng.nextInt(width);
            int y = rng.nextInt(height);
            int alpha = 6 + rng.nextInt(9);
            gp.setColor(lightPaper ? (alpha << 24) | 0x004A3F32 : (alpha << 24) | 0x00FFF8EE);
            c.drawRect(x, y, x + 2f, y + 2f, gp);
        }
    }

    private void drawQrCode(Canvas c, float x, float y, int size, boolean darkModules) {
        try {
            String url = buildTrackableQrUrl();
            boolean onDarkCard = !darkModules;
            Map<EncodeHintType, Object> hints = new HashMap<EncodeHintType, Object>();
            // Light paper cards use transparent bg + MARGIN=0 (paper is the natural quiet zone).
            // Dark cards use a soft cream rounded base (#F6F1E7) + pure black modules + MARGIN=2 (never inverted!).
            hints.put(EncodeHintType.MARGIN, onDarkCard ? 2 : 0);
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            com.google.zxing.common.BitMatrix matrix = new QRCodeWriter().encode(
                    url, BarcodeFormat.QR_CODE, size, size, hints);

            if (onDarkCard) {
                Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
                bg.setColor(0xFFF6F1E7);
                c.drawRoundRect(new RectF(x, y, x + size, y + size), 10f, 10f, bg);
            }

            Paint p = new Paint(0);
            p.setColor(onDarkCard ? 0xFF000000 : 0xFF111111);
            int mw = matrix.getWidth();
            int mh = matrix.getHeight();
            int ox = Math.round(x);
            int oy = Math.round(y);
            for (int row = 0; row < mh; row++) {
                int y0 = oy + (row * size) / mh;
                int y1 = oy + ((row + 1) * size) / mh;
                for (int col = 0; col < mw; col++) {
                    if (matrix.get(col, row)) {
                        int x0 = ox + (col * size) / mw;
                        int x1 = ox + ((col + 1) * size) / mw;
                        c.drawRect(x0, y0, x1, y1, p);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private Block fitQuoteBlock(String text, Typeface tf, float maxW, float maxH, boolean isCjk, float scaleBoost) {
        float maxSize = (isCjk ? 54f : 56f) * scaleBoost;
        float minSize = 26f;
        TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tp.setTypeface(tf);

        for (float sz = maxSize; sz >= minSize; sz -= 2f) {
            tp.setTextSize(sz);
            List<String> wrapped = wrapLines(text, tp, maxW, isCjk);
            float leading = sz * (isCjk ? 1.54f : 1.44f);
            if (wrapped.size() * leading <= maxH) {
                return new Block(wrapped.toArray(new String[0]), sz, leading);
            }
        }
        tp.setTextSize(minSize);
        List<String> fallback = wrapLines(text, tp, maxW, isCjk);
        float leading = minSize * (isCjk ? 1.50f : 1.40f);
        return new Block(fallback.toArray(new String[0]), minSize, leading);
    }

    private List<String> wrapLines(String text, TextPaint tp, float maxW, boolean isCjk) {
        List<String> lines = new ArrayList<String>();
        if (text == null || text.isEmpty()) {
            lines.add("");
            return lines;
        }
        if (isCjk) {
            StringBuilder cur = new StringBuilder();
            int i = 0;
            while (i < text.length()) {
                char ch = text.charAt(i);
                // Keep contiguous ASCII/slash words (e.g. "PDF/EPUB", "VeliRead") intact on one line
                String token;
                if (isAsciiTokenChar(ch)) {
                    int end = i + 1;
                    while (end < text.length() && isAsciiTokenChar(text.charAt(end))) end++;
                    token = text.substring(i, end);
                    i = end;
                } else {
                    token = String.valueOf(ch);
                    i++;
                }
                if (cur.length() > 0 && tp.measureText(cur.toString() + token) > maxW) {
                    lines.add(cur.toString());
                    cur.setLength(0);
                }
                cur.append(token);
            }
            if (cur.length() > 0) lines.add(cur.toString());
            return lines;
        }

        String[] words = text.split(" ");
        StringBuilder cur = new StringBuilder();
        for (String w : words) {
            if (w.isEmpty()) continue;
            String candidate = cur.length() == 0 ? w : (cur + " " + w);
            if (cur.length() > 0 && tp.measureText(candidate) > maxW) {
                lines.add(cur.toString());
                cur.setLength(0);
                cur.append(w);
            } else {
                cur.setLength(0);
                cur.append(candidate);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        return lines;
    }

    private static boolean isAsciiTokenChar(char ch) {
        return (ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z')
                || (ch >= '0' && ch <= '9') || ch == '/' || ch == '-' || ch == '.';
    }

    private String ellipsize(String s, TextPaint tp, float maxW) {
        if (s == null || maxW <= 0) return "";
        if (tp.measureText(s) <= maxW) return s;
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() > 1 && tp.measureText(sb + "\u2026") > maxW) {
            sb.setLength(sb.length() - 1);
        }
        return sb + "\u2026";
    }

    private boolean containsCjk(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            Character.UnicodeBlock b = Character.UnicodeBlock.of(s.charAt(i));
            if (b == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                    || b == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS
                    || b == Character.UnicodeBlock.HIRAGANA
                    || b == Character.UnicodeBlock.KATAKANA
                    || b == Character.UnicodeBlock.HANGUL_SYLLABLES) {
                return true;
            }
        }
        return false;
    }

    private static volatile boolean sCjkSerifProbed = false;
    private static volatile Typeface sSystemCjkSerif = null;

    private static Typeface getSystemCjkSerif() {
        if (!sCjkSerifProbed) {
            String[] candidates = {
                    "/system/fonts/NotoSerifCJK-Regular.ttc",
                    "/system/fonts/NotoSerifSC-Regular.otf",
                    "/system/fonts/SourceHanSerifSC-Regular.otf",
                    "/system/fonts/DroidSansFallback.ttf"
            };
            for (String path : candidates) {
                try {
                    File f = new File(path);
                    if (f.isFile() && f.canRead()) {
                        Typeface tf = Typeface.createFromFile(f);
                        if (tf != null) {
                            sSystemCjkSerif = tf;
                            break;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            sCjkSerifProbed = true;
        }
        return sSystemCjkSerif;
    }

    private Typeface resolveSerif(boolean cjk, boolean bold) {
        int style = bold ? Typeface.BOLD : Typeface.NORMAL;
        try {
            if (cjk) {
                Typeface sysCjk = getSystemCjkSerif();
                if (sysCjk != null) {
                    return Typeface.create(sysCjk, style);
                }
                return Typeface.create(Typeface.SERIF, style);
            }
            Typeface lit = TintUtil.literata(context, style);
            if (lit != null) return lit;
        } catch (Throwable ignored) {
        }
        return Typeface.create(Typeface.SERIF, style);
    }

    /**
     * Renders all 10 timeless museum-edition sample cards natively via Android's typography and
     * canvas pipeline — automatically using the active system/app locale for date, pitch, and QR label.
     */
    public static void exportTimelessSamples(Context context) {
        if (context == null) return;
        File dir = context.getExternalFilesDir("showcase");
        if (dir == null) return;
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();

        String[][] samples = {
                {"There is something in the wild and mysterious that I cannot describe, and the sea has always been my friend.",
                        "Frankenstein", "Mary Shelley", "01-broadsheet"},
                {"You have power over your mind — not outside events. Realize this, and you will find strength.",
                        "Meditations", "Marcus Aurelius", "02-classic-cloth"},
                {"I declare after all there is no enjoyment like reading! How much sooner one tires of any thing than of a book.",
                        "Pride and Prejudice", "Jane Austen", "03-margin"},
                {"We suffer more often in imagination than in reality. Spend your quiet hours well.",
                        "Letters from a Stoic", "Seneca", "04-nocturne"},
                {"In the midst of chaos, there is also opportunity. Know the terrain before you move.",
                        "The Art of War", "Sun Tzu", "05-cinnabar"},
                {"I went to the woods because I wished to live deliberately, to front only the essential facts of life.",
                        "Walden", "Henry David Thoreau", "06-swiss-grid"},
                {"Lock up your libraries if you like; but there is no gate, no lock, no bolt that you can set upon the freedom of my mind.",
                        "A Room of One's Own", "Virginia Woolf", "07-oxford"},
                {"Be patient toward all that is unsolved in your heart and try to love the questions themselves.",
                        "Letters to a Young Poet", "Rainer Maria Rilke", "08-botanical"},
                {"It is only with the heart that one can see rightly; what is essential is invisible to the eye.",
                        "The Little Prince", "Antoine de Saint-Exupéry", "09-chapbook"},
                {"The soul is healed by being with quiet pages, far from the noise of the marketplace.",
                        "The Idiot", "Fyodor Dostoevsky", "10-gallery"}
        };

        for (int i = 0; i < samples.length && i < TEMPLATE_COUNT; i++) {
            Texts t = new Texts();
            t.quote = samples[i][0];
            t.title = samples[i][1];
            t.author = samples[i][2];
            t.intro = context.getString(R.string.share_card_intro);
            t.scan = context.getString(R.string.share_card_scan);
            t.url = PLAY_STORE_URL;
            t.urlLabel = "Google Play · VeliRead";
            fillDates(t, context);

            Options o = new Options();
            o.ratio = RATIO_4_5;
            o.cottonGrain = true;
            o.showDate = true;
            o.showQr = true;

            Bitmap bmp = create(context, t, i, null, o).render();
            File out = new File(dir, samples[i][3] + ".png");
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(out)) {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
            } catch (Throwable ignored) {
            } finally {
                bmp.recycle();
            }
        }
    }
}
