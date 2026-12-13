package com.foobnix.ui2.share;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;

import com.foobnix.pdf.info.TintUtil;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Timeless 10-Edition Gallery Quote Card Renderer for VeliRead.
 *
 * Ten architecturally distinct editorial print layouts built on classic typography,
 * museum proportions, and archival pigments — designed to remain visually enduring for 10+ years:
 *   0  Broadsheet  — Cotton rag mat, dot-grid margin, double letterpress rule, cinnabar VR seal
 *   1  Penguin     — Classic tri-band cloth hardcover (ivory / terracotta cloth / ivory imprint)
 *   2  Margin      — Pure gallery white with scholarly left cinnabar marginalia bar
 *   3  Nocturne    — Warm obsidian letterpress with antique bronze hairline & champagne serif
 *   4  Cinnabar    — Full-bleed museum vermilion woodblock poster with inverted ivory stamp
 *   5  Swiss Grid  — Vignelli / Bauhaus heavy architectural rules, giant opening quote & tabular folio
 *   6  Oxford      — Deep Oxford navy clothbound with antique brass notched-corner frame
 *   7  Botanical   — Deep Walden bottle-green cloth with sage hairline & cream cotton prose
 *   8  Chapbook    — Aged Paris vellum with centered classical layout & cinnabar fleuron ornament
 *   9  Gallery     — MoMA / Tate museum off-white mat framing an elevated pure-white exhibition plaque
 *
 * Supports 4:5 (Feed / Reddit), 9:16 (Stories / Reels / Shorts), and 1:1 (X / Square),
 * plus Paper Grain, VR Seal, and optional QR Code toggles.
 */
public class ShareQuoteCard {

    public static final int T_BROADSHEET = 0;
    public static final int T_PENGUIN = 1;
    public static final int T_MARGIN = 2;
    public static final int T_NOCTURNE = 3;
    public static final int T_CINNABAR = 4;
    public static final int T_SWISS = 5;
    public static final int T_OXFORD = 6;
    public static final int T_BOTANICAL = 7;
    public static final int T_CHAPBOOK = 8;
    public static final int T_GALLERY = 9;

    // Backwards-compatible legacy aliases
    public static final int T_DATE_PAPER = T_BROADSHEET;
    public static final int T_VERTICAL_SPINE_NIGHT = T_PENGUIN;
    public static final int T_COVER_FULL_PAPER = T_MARGIN;
    public static final int T_CINNABAR_FRAME_PAPER = T_NOCTURNE;
    public static final int T_GALLERY_NIGHT = T_CINNABAR;
    public static final int TEMPLATE_COUNT = 10;

    public static final String[] EDITION_NAMES = {
            "Broadsheet", "Penguin", "Margin", "Nocturne", "Cinnabar",
            "Swiss Grid", "Oxford", "Botanical", "Chapbook", "Gallery"
    };

    public static final int RATIO_4_5 = 0;   // 1080 x 1350 (Instagram Feed / Reddit)
    public static final int RATIO_9_16 = 1;  // 1080 x 1920 (Stories / TikTok / Shorts)
    public static final int RATIO_1_1 = 2;   // 1080 x 1080 (X / Square)

    public static class Options {
        public int ratio = RATIO_4_5;
        public boolean cottonGrain = true;
        public boolean showSeal = true;
        public boolean showQr = false;
    }

    public static class Texts {
        public String quote = "";
        public String title = "";
        public String author = "";
        public String chapter = "";
        public String intro = "";
        public String scan = "";
        public String url = "https://veliread.com/share/";
        public String urlLabel = "veliread.com";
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
        final int sealBg;
        final int sealStroke;
        final int sealText;
        final boolean darkQr;

        Edition(int outerBg, int innerBg, int dotColor, int frameColor, int accentColor,
                int inkColor, int mutedColor, int ruleColor, int sealBg, int sealStroke,
                int sealText, boolean darkQr) {
            this.outerBg = outerBg;
            this.innerBg = innerBg;
            this.dotColor = dotColor;
            this.frameColor = frameColor;
            this.accentColor = accentColor;
            this.inkColor = inkColor;
            this.mutedColor = mutedColor;
            this.ruleColor = ruleColor;
            this.sealBg = sealBg;
            this.sealStroke = sealStroke;
            this.sealText = sealText;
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

    public static void fillDates(Texts t) {
        Date now = new Date();
        t.day = new SimpleDateFormat("dd", Locale.US).format(now);
        t.monthLabel = new SimpleDateFormat("MMM", Locale.US).format(now).toUpperCase(Locale.US);
        t.year = new SimpleDateFormat("yyyy", Locale.US).format(now);
        t.weekday = new SimpleDateFormat("EEEE", Locale.US).format(now).toUpperCase(Locale.US);
        t.dateLine = new SimpleDateFormat("MMM dd, yyyy", Locale.US).format(now).toUpperCase(Locale.US);
        t.monthYearLine = t.monthLabel + " " + t.year;
        t.verticalDate = t.dateLine;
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
            case T_PENGUIN:
                return new Edition(
                        0xFFF8F4EC, 0xFFC0492E, 0x101C1917, 0xFFD9CFBE, 0xFFB83B28,
                        0xFFFAF6EE, 0xFF6B6258, 0xFFDAD1C2, 0xFFB83B28, 0x00000000,
                        0xFFFFFDF9, true);
            case T_MARGIN:
                return new Edition(
                        0xFFF3F0E9, 0xFFFFFFFF, 0x101C1917, 0xFFE3DDD2, 0xFFB83B28,
                        0xFF1A1816, 0xFF716A61, 0xFFE8E2D7, 0xFFB83B28, 0x00000000,
                        0xFFFFFDF9, true);
            case T_NOCTURNE:
                return new Edition(
                        0xFF0E0D0C, 0xFF161412, 0x12FFFFFF, 0xFF332E28, 0xFFD25A45,
                        0xFFF0EAE0, 0xFF988F82, 0xFF2B2722, 0xFFC84A36, 0x00000000,
                        0xFFFFFBF4, false);
            case T_CINNABAR:
                return new Edition(
                        0xFFA63424, 0xFFA63424, 0x16FFFFFF, 0x45FFF8F0, 0xFFF2D6C8,
                        0xFFFCF7F0, 0xFFDDBFB2, 0x38FFF8F0, 0xFFFCF7F0, 0x00000000,
                        0xFFA63424, false);
            case T_SWISS:
                return new Edition(
                        0xFFF4F2EC, 0xFFF4F2EC, 0x0E1C1917, 0xFF191715, 0xFFB83B28,
                        0xFF141311, 0xFF645E56, 0xFF191715, 0xFF141311, 0x00000000,
                        0xFFF4F2EC, true);
            case T_OXFORD:
                return new Edition(
                        0xFF121E2B, 0xFF172536, 0x10E8D4A8, 0xFFC6A76C, 0xFFC6A76C,
                        0xFFF4EFE6, 0xFF9EABC0, 0x4AC6A76C, 0xFF121E2B, 0xFFC6A76C,
                        0xFFC6A76C, false);
            case T_BOTANICAL:
                return new Edition(
                        0xFF14241D, 0xFF1A2E25, 0x10D4E2D8, 0xFF4E685B, 0xFFD06A4C,
                        0xFFF3EFE4, 0xFF9BB0A3, 0xFF3A5246, 0xFF243D31, 0xFF6B8577,
                        0xFFF3EFE4, false);
            case T_CHAPBOOK:
                return new Edition(
                        0xFFE7DAC0, 0xFFF2E8D2, 0x185C4B34, 0xFFC9B99A, 0xFFB03A27,
                        0xFF221A13, 0xFF6E5F4D, 0xFFCDBFA3, 0xFFB03A27, 0x00000000,
                        0xFFFFFBF2, true);
            case T_GALLERY:
                return new Edition(
                        0xFFEAE7DF, 0xFFFFFFFF, 0x0C1C1917, 0xFFD9D4C9, 0xFFB83B28,
                        0xFF191715, 0xFF726B62, 0xFFE3DED4, 0xFF191715, 0x00000000,
                        0xFFFFFFFF, true);
            case T_BROADSHEET:
            default:
                return new Edition(
                        0xFFECE7DC, 0xFFFAF8F3, 0x1E6B5E4F, 0xFFDAD2C4, 0xFFB83B28,
                        0xFF1B1917, 0xFF6E675E, 0xFFE2DBCE, 0xFFB83B28, 0x00000000,
                        0xFFFFFDF9, true);
        }
    }

    public Bitmap render() {
        Bitmap out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Edition ed = editionFor(template);

        String rawQuote = texts.quote == null ? "" : texts.quote.trim().replaceAll("\\s+", " ");
        boolean isCjk = containsCjk(rawQuote);
        Typeface serifRegular = resolveSerif(isCjk, false);
        Typeface serifBold = resolveSerif(isCjk, true);
        Typeface serifItalic = Typeface.create(serifRegular, Typeface.ITALIC);
        Typeface sansRegular = Typeface.create("sans-serif", Typeface.NORMAL);
        Typeface sansMedium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        Typeface mono = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL);

        switch (template) {
            case T_PENGUIN:
                renderPenguin(c, ed, rawQuote, isCjk, serifRegular, serifBold, sansRegular, mono);
                break;
            case T_SWISS:
                renderSwissGrid(c, ed, rawQuote, isCjk, serifRegular, serifBold, sansMedium, mono);
                break;
            case T_CHAPBOOK:
                renderChapbook(c, ed, rawQuote, isCjk, serifRegular, serifBold, serifItalic, mono);
                break;
            case T_GALLERY:
                renderGalleryMat(c, ed, rawQuote, isCjk, serifRegular, serifBold, sansMedium, mono);
                break;
            case T_OXFORD:
                renderOxfordCloth(c, ed, rawQuote, isCjk, serifRegular, serifBold, sansRegular, mono);
                break;
            case T_BOTANICAL:
                renderEditorialFrame(c, ed, rawQuote, isCjk, serifRegular, serifBold, sansRegular, mono, false, false, true);
                break;
            case T_MARGIN:
                renderEditorialFrame(c, ed, rawQuote, isCjk, serifRegular, serifBold, sansRegular, mono, false, true, false);
                break;
            case T_NOCTURNE:
                renderEditorialFrame(c, ed, rawQuote, isCjk, serifRegular, serifBold, sansRegular, mono, true, false, false);
                break;
            case T_CINNABAR:
                renderEditorialFrame(c, ed, rawQuote, isCjk, serifRegular, serifBold, sansRegular, mono, false, false, false);
                break;
            case T_BROADSHEET:
            default:
                renderEditorialFrame(c, ed, rawQuote, isCjk, serifRegular, serifBold, sansRegular, mono, true, false, false);
                break;
        }

        if (options.cottonGrain) {
            boolean lightCanvas = (template == T_BROADSHEET || template == T_PENGUIN || template == T_MARGIN
                    || template == T_SWISS || template == T_CHAPBOOK || template == T_GALLERY);
            drawCottonGrain(c, lightCanvas);
        }
        return out;
    }

    /**
     * Standard museum-print frame layout used by Broadsheet, Margin, Nocturne, Cinnabar & Botanical.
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

        float outerPad = width * 0.064f;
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

        float contentLeft = innerRect.left + 74f;
        float contentRight = innerRect.right - 74f;
        float contentWidth = contentRight - contentLeft;

        // Running folio header
        float headerY = innerRect.top + 78f;
        drawRunningHeader(c, ed, mono, contentLeft, contentRight, headerY);

        if (topAccentRule) {
            Paint accentLine = new Paint(Paint.ANTI_ALIAS_FLAG);
            accentLine.setColor(ed.accentColor);
            accentLine.setStrokeWidth(2.5f);
            c.drawLine(contentLeft, headerY + 26f, contentLeft + 76f, headerY + 26f, accentLine);
        }

        float footerRuleY = innerRect.bottom - 208f;
        float quoteTop = headerY + 66f;
        float quoteBottom = footerRuleY - 64f;
        float availH = Math.max(240f, quoteBottom - quoteTop);

        float barOffset = leftBar ? 42f : 0f;
        String displayQuote = formatQuote(rawQuote, isCjk);
        Block block = fitQuoteBlock(displayQuote, serifRegular, contentWidth - barOffset, availH, isCjk, 1.0f);

        float blockStartY = quoteTop + (availH - block.height()) * 0.44f;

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
        drawStandardColophon(c, ed, serifBold, sansRegular, mono, contentLeft, contentRight, footerRuleY, innerRect.bottom - 52f);
    }

    /**
     * Edition 1: PENGUIN — Classic Tri-Band Hardcover (ivory header / cloth prose band / ivory imprint).
     */
    private void renderPenguin(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                               Typeface serifRegular, Typeface serifBold, Typeface sansRegular, Typeface mono) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Full ivory cover stock
        p.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, p);

        // Classic Tri-Band Geometry
        float bandTop = height * 0.165f;
        float bandBottom = height * 0.775f;
        float padX = 88f;

        // Top ivory publisher header
        TextPaint topMeta = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        topMeta.setTypeface(mono);
        topMeta.setTextSize(20f);
        topMeta.setLetterSpacing(0.18f);
        topMeta.setColor(ed.accentColor);
        String topLabel = "VELIREAD CLASSICS";
        c.drawText(topLabel, padX, bandTop - 52f, topMeta);

        String dateStr = texts.dateLine != null && !texts.dateLine.isEmpty() ? texts.dateLine : "ARCHIVE";
        topMeta.setColor(ed.mutedColor);
        float dateW = topMeta.measureText(dateStr);
        c.drawText(dateStr, width - padX - dateW, bandTop - 52f, topMeta);

        // Center cloth pigment band
        p.setColor(ed.innerBg);
        c.drawRect(0, bandTop, width, bandBottom, p);

        // Fine white-gold inset press lines inside the cloth band
        Paint rule = new Paint(Paint.ANTI_ALIAS_FLAG);
        rule.setColor(0x55FAF6EE);
        rule.setStrokeWidth(2f);
        c.drawLine(padX, bandTop + 34f, width - padX, bandTop + 34f, rule);
        c.drawLine(padX, bandBottom - 34f, width - padX, bandBottom - 34f, rule);

        // Quote centered optically inside cloth band
        float quoteTop = bandTop + 88f;
        float quoteBottom = bandBottom - 88f;
        float availH = Math.max(220f, quoteBottom - quoteTop);
        String displayQuote = formatQuote(rawQuote, isCjk);
        Block block = fitQuoteBlock(displayQuote, serifRegular, width - padX * 2f, availH, isCjk, 0.96f);
        float startY = quoteTop + (availH - block.height()) * 0.46f;
        drawQuoteLines(c, block, serifRegular, ed.inkColor, padX, startY, false, 0f);

        // Bottom ivory publisher imprint
        float colTop = bandBottom + 44f;
        Edition ivoryColophon = new Edition(
                ed.outerBg, ed.outerBg, 0, ed.frameColor, ed.accentColor,
                0xFF1B1917, 0xFF6B6258, 0xFFD9CFBE, ed.sealBg, 0, ed.sealText, true);
        drawStandardColophon(c, ivoryColophon, serifBold, sansRegular, mono, padX, width - padX, colTop - 22f, height - 48f);
    }

    /**
     * Edition 5: SWISS GRID — Vignelli / Bauhaus Architectural Rules + Giant Opening Quote + Tabular Colophon.
     */
    private void renderSwissGrid(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                                 Typeface serifRegular, Typeface serifBold, Typeface sansMedium, Typeface mono) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, p);

        float padX = 86f;
        float topRuleY = 92f;

        // Heavy architectural top bar
        p.setColor(ed.inkColor);
        c.drawRect(padX, topRuleY, width - padX, topRuleY + 8f, p);

        // Grid metadata header line
        TextPaint meta = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        meta.setTypeface(mono);
        meta.setTextSize(19f);
        meta.setLetterSpacing(0.16f);
        meta.setColor(ed.inkColor);
        c.drawText("NO. 06  /  EXCERPT", padX, topRuleY + 46f, meta);

        String dateStr = texts.dateLine != null && !texts.dateLine.isEmpty() ? texts.dateLine : "";
        meta.setColor(ed.mutedColor);
        c.drawText(dateStr, width - padX - meta.measureText(dateStr), topRuleY + 46f, meta);

        // Hairline under header
        Paint hair = new Paint(Paint.ANTI_ALIAS_FLAG);
        hair.setColor(0x38191715);
        hair.setStrokeWidth(1.5f);
        c.drawLine(padX, topRuleY + 68f, width - padX, topRuleY + 68f, hair);

        // Giant sculpted cinnabar opening quotation mark
        TextPaint giantQ = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        giantQ.setTypeface(serifBold);
        giantQ.setTextSize(154f);
        giantQ.setColor(ed.accentColor);
        c.drawText("\u201C", padX - 8f, topRuleY + 216f, giantQ);

        // Quote block
        float footerRuleY = height - 244f;
        float quoteTop = topRuleY + 214f;
        float quoteBottom = footerRuleY - 64f;
        float availH = Math.max(220f, quoteBottom - quoteTop);
        Block block = fitQuoteBlock(rawQuote, serifRegular, width - padX * 2f, availH, isCjk, 0.96f);
        float startY = quoteTop + (availH - block.height()) * 0.36f;
        drawQuoteLines(c, block, serifRegular, ed.inkColor, padX, startY, false, 0f);

        // Heavy architectural footer divider
        p.setColor(ed.inkColor);
        c.drawRect(padX, footerRuleY, width - padX, footerRuleY + 4f, p);

        // Tabular Swiss 2-column footer
        TextPaint colLabel = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        colLabel.setTypeface(mono);
        colLabel.setTextSize(16f);
        colLabel.setLetterSpacing(0.14f);
        colLabel.setColor(ed.mutedColor);
        c.drawText("SOURCE", padX, footerRuleY + 42f, colLabel);

        TextPaint titleP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        titleP.setTypeface(sansMedium);
        titleP.setTextSize(30f);
        titleP.setColor(ed.inkColor);
        String bookTitle = ellipsize(cleanTitle(), titleP, width - padX * 2f - 220f);
        c.drawText(bookTitle, padX, footerRuleY + 84f, titleP);

        if (texts.author != null && !texts.author.trim().isEmpty()) {
            TextPaint authP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            authP.setTypeface(serifRegular);
            authP.setTextSize(24f);
            authP.setColor(ed.mutedColor);
            c.drawText(ellipsize(texts.author.trim(), authP, width - padX * 2f - 220f), padX, footerRuleY + 120f, authP);
        }

        // Bottom Swiss imprint line
        c.drawLine(padX, footerRuleY + 148f, width - padX, footerRuleY + 148f, hair);
        colLabel.setColor(ed.mutedColor);
        c.drawText("VELIREAD.COM  \u00B7  0 ADS  \u00B7  OFFLINE", padX, footerRuleY + 180f, colLabel);

        drawSealAndQr(c, ed, serifBold, width - padX, footerRuleY + 34f);
    }

    /**
     * Edition 6: OXFORD — British Library Clothbound with Antique Brass Notched Corners.
     */
    private void renderOxfordCloth(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                                   Typeface serifRegular, Typeface serifBold, Typeface sansRegular, Typeface mono) {
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, bg);

        float pad = width * 0.065f;
        RectF inner = new RectF(pad, pad, width - pad, height - pad);
        bg.setColor(ed.innerBg);
        c.drawRect(inner, bg);

        // Antique brass outer double rule + notched corner fillets
        Paint brass = new Paint(Paint.ANTI_ALIAS_FLAG);
        brass.setStyle(Paint.Style.STROKE);
        brass.setColor(ed.frameColor);
        brass.setStrokeWidth(2.4f);
        c.drawRect(inner, brass);

        RectF inset = new RectF(inner.left + 14f, inner.top + 14f, inner.right - 14f, inner.bottom - 14f);
        brass.setStrokeWidth(1.2f);
        brass.setAlpha(180);
        c.drawRect(inset, brass);

        // Corner decorative brass L-ticks
        float k = 28f;
        brass.setAlpha(255);
        brass.setStrokeWidth(3f);
        c.drawLine(inset.left, inset.top + k, inset.left + k, inset.top, brass);
        c.drawLine(inset.right - k, inset.top, inset.right, inset.top + k, brass);
        c.drawLine(inset.left, inset.bottom - k, inset.left + k, inset.bottom, brass);
        c.drawLine(inset.right - k, inset.bottom, inset.right, inset.bottom - k, brass);

        float contentLeft = inner.left + 80f;
        float contentRight = inner.right - 80f;
        float headerY = inner.top + 86f;
        drawRunningHeader(c, ed, mono, contentLeft, contentRight, headerY);

        float footerRuleY = inner.bottom - 210f;
        float quoteTop = headerY + 72f;
        float quoteBottom = footerRuleY - 68f;
        float availH = Math.max(220f, quoteBottom - quoteTop);
        String displayQuote = formatQuote(rawQuote, isCjk);
        Block block = fitQuoteBlock(displayQuote, serifRegular, contentRight - contentLeft, availH, isCjk, 0.96f);
        float startY = quoteTop + (availH - block.height()) * 0.44f;
        drawQuoteLines(c, block, serifRegular, ed.inkColor, contentLeft, startY, false, 0f);

        drawStandardColophon(c, ed, serifBold, sansRegular, mono, contentLeft, contentRight, footerRuleY, inner.bottom - 52f);
    }

    /**
     * Edition 8: CHAPBOOK — Centered 1920s Paris First-Edition Page with Cinnabar Fleuron Ornament.
     */
    private void renderChapbook(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                                Typeface serifRegular, Typeface serifBold, Typeface serifItalic, Typeface mono) {
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, bg);
        drawDotGrid(c, ed.dotColor);

        float pad = width * 0.068f;
        RectF inner = new RectF(pad, pad, width - pad, height - pad);
        bg.setColor(ed.innerBg);
        c.drawRoundRect(inner, 18f, 18f, bg);

        Paint frame = new Paint(Paint.ANTI_ALIAS_FLAG);
        frame.setStyle(Paint.Style.STROKE);
        frame.setColor(ed.frameColor);
        frame.setStrokeWidth(2f);
        c.drawRoundRect(inner, 18f, 18f, frame);

        float cx = width / 2f;
        float maxW = inner.width() - 170f;

        // Top classical fleuron ornament
        TextPaint orn = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        orn.setTypeface(serifRegular);
        orn.setTextSize(46f);
        orn.setColor(ed.accentColor);
        orn.setTextAlign(Paint.Align.CENTER);
        float ornY = inner.top + 130f;
        c.drawText("\u2766", cx, ornY, orn);

        // Quote centered optically
        float footerTop = inner.bottom - 246f;
        float quoteTop = ornY + 56f;
        float quoteBottom = footerTop - 52f;
        float availH = Math.max(220f, quoteBottom - quoteTop);
        String displayQuote = formatQuote(rawQuote, isCjk);
        Block block = fitQuoteBlock(displayQuote, serifRegular, maxW, availH, isCjk, 0.94f);
        float startY = quoteTop + (availH - block.height()) * 0.45f;
        drawQuoteLines(c, block, serifRegular, ed.inkColor, inner.left + 85f, startY, true, cx);

        // Short centered press divider
        Paint rule = new Paint(Paint.ANTI_ALIAS_FLAG);
        rule.setColor(ed.accentColor);
        rule.setStrokeWidth(2.2f);
        c.drawLine(cx - 48f, footerTop, cx + 48f, footerTop, rule);

        // Centered tracked small-caps book title & italic author
        TextPaint titleP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        titleP.setTypeface(serifBold);
        titleP.setTextSize(26f);
        titleP.setLetterSpacing(0.12f);
        titleP.setColor(ed.inkColor);
        titleP.setTextAlign(Paint.Align.CENTER);
        c.drawText(ellipsize(cleanTitle().toUpperCase(Locale.US), titleP, maxW), cx, footerTop + 56f, titleP);

        if (texts.author != null && !texts.author.trim().isEmpty()) {
            TextPaint authP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            authP.setTypeface(serifItalic);
            authP.setTextSize(24f);
            authP.setColor(ed.mutedColor);
            authP.setTextAlign(Paint.Align.CENTER);
            c.drawText(ellipsize(texts.author.trim(), authP, maxW), cx, footerTop + 94f, authP);
        }

        // Centered micro colophon
        TextPaint col = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        col.setTypeface(mono);
        col.setTextSize(16f);
        col.setLetterSpacing(0.16f);
        col.setColor(ed.mutedColor);
        col.setAlpha(185);
        col.setTextAlign(Paint.Align.CENTER);
        c.drawText("VELIREAD.COM  \u00B7  0 ADS", cx, inner.bottom - 52f, col);

        if (options.showQr) {
            drawQrCode(c, inner.right - 146f, inner.bottom - 146f, 88, true);
        }
    }

    /**
     * Edition 9: GALLERY MAT — MoMA / Tate Modern Museum Mat framing an elevated white exhibition plaque.
     */
    private void renderGalleryMat(Canvas c, Edition ed, String rawQuote, boolean isCjk,
                                  Typeface serifRegular, Typeface serifBold, Typeface sansMedium, Typeface mono) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(ed.outerBg);
        c.drawRect(0, 0, width, height, p);

        // Wide museum mat around an elevated white plaque
        float matX = width * 0.105f;
        float matTop = height * 0.095f;
        float plaqueBottom = height * 0.775f;
        RectF plaque = new RectF(matX, matTop, width - matX, plaqueBottom);

        // Subtle gallery drop-shadow line
        Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadow.setColor(0x16191715);
        c.drawRoundRect(new RectF(plaque.left + 4f, plaque.top + 8f, plaque.right + 4f, plaque.bottom + 10f), 8f, 8f, shadow);

        // Crisp pure-white inner plaque
        p.setColor(ed.innerBg);
        c.drawRoundRect(plaque, 8f, 8f, p);

        Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        edge.setStyle(Paint.Style.STROKE);
        edge.setColor(ed.frameColor);
        edge.setStrokeWidth(1.5f);
        c.drawRoundRect(plaque, 8f, 8f, edge);

        // Tiny cinnabar gallery index dot centered near top of plaque
        p.setColor(ed.accentColor);
        c.drawCircle(width / 2f, plaque.top + 56f, 6f, p);

        // Centered curatorial quote inside plaque
        float maxW = plaque.width() - 140f;
        float qTop = plaque.top + 106f;
        float qBot = plaque.bottom - 86f;
        float availH = Math.max(200f, qBot - qTop);
        String displayQuote = formatQuote(rawQuote, isCjk);
        Block block = fitQuoteBlock(displayQuote, serifRegular, maxW, availH, isCjk, 0.90f);
        float startY = qTop + (availH - block.height()) * 0.46f;
        drawQuoteLines(c, block, serifRegular, ed.inkColor, plaque.left + 70f, startY, true, width / 2f);

        // Museum exhibition wall label underneath the plaque
        float labelY = plaqueBottom + 66f;
        TextPaint titleP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        titleP.setTypeface(sansMedium);
        titleP.setTextSize(28f);
        titleP.setColor(ed.inkColor);
        c.drawText(ellipsize(cleanTitle(), titleP, plaque.width() - 190f), matX, labelY, titleP);

        TextPaint subP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        subP.setTypeface(serifRegular);
        subP.setTextSize(22f);
        subP.setColor(ed.mutedColor);
        String sub = (texts.author != null && !texts.author.trim().isEmpty())
                ? texts.author.trim() : "VeliRead Archive";
        c.drawText(ellipsize(sub, subP, plaque.width() - 190f), matX, labelY + 38f, subP);

        TextPaint colP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        colP.setTypeface(mono);
        colP.setTextSize(16f);
        colP.setLetterSpacing(0.14f);
        colP.setColor(ed.mutedColor);
        colP.setAlpha(185);
        c.drawText("VELIREAD.COM  \u00B7  0 ADS", matX, labelY + 80f, colP);

        drawSealAndQr(c, ed, serifBold, width - matX, labelY - 22f);
    }

    private void drawRunningHeader(Canvas c, Edition ed, Typeface mono, float left, float right, float y) {
        TextPaint kicker = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        kicker.setTypeface(mono);
        kicker.setTextSize(20f);
        kicker.setLetterSpacing(0.14f);
        kicker.setColor(ed.accentColor);
        String headerLeft = "EXCERPT";
        if (texts.title != null && !texts.title.trim().isEmpty()) {
            String shortTitle = texts.title.trim().toUpperCase(Locale.US);
            if (shortTitle.length() > 22) shortTitle = shortTitle.substring(0, 21) + "\u2026";
            headerLeft = "EXCERPT  \u00B7  " + shortTitle;
        }
        c.drawText(headerLeft, left, y, kicker);

        String dateStr = texts.dateLine != null && !texts.dateLine.isEmpty() ? texts.dateLine : "";
        if (!dateStr.isEmpty()) {
            TextPaint dp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            dp.setTypeface(mono);
            dp.setTextSize(19f);
            dp.setLetterSpacing(0.10f);
            dp.setColor(ed.mutedColor);
            c.drawText(dateStr, right - dp.measureText(dateStr), y, dp);
        }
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

    private void drawStandardColophon(Canvas c, Edition ed, Typeface serifBold, Typeface sansRegular,
                                      Typeface mono, float left, float right, float ruleY, float bottomLimit) {
        Paint rule = new Paint(Paint.ANTI_ALIAS_FLAG);
        rule.setColor(ed.ruleColor);
        rule.setStrokeWidth(1.5f);
        c.drawLine(left, ruleY, right, ruleY, rule);

        float colTop = ruleY + 46f;
        float rightReserved = (options.showSeal ? 96f : 0f) + (options.showQr ? 116f : 0f);
        float metaMaxW = (right - left) - rightReserved - 20f;

        TextPaint titlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setTypeface(serifBold);
        titlePaint.setTextSize(30f);
        titlePaint.setColor(ed.inkColor);
        c.drawText(ellipsize(cleanTitle(), titlePaint, metaMaxW), left, colTop + 14f, titlePaint);

        if (texts.author != null && !texts.author.trim().isEmpty()) {
            TextPaint authPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            authPaint.setTypeface(sansRegular);
            authPaint.setTextSize(22f);
            authPaint.setColor(ed.mutedColor);
            c.drawText(ellipsize(texts.author.trim(), authPaint, metaMaxW), left, colTop + 50f, authPaint);
        }

        TextPaint colophon = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        colophon.setTypeface(mono);
        colophon.setTextSize(16.5f);
        colophon.setLetterSpacing(0.14f);
        colophon.setColor(ed.mutedColor);
        colophon.setAlpha(185);
        String domain = (texts.urlLabel == null || texts.urlLabel.isEmpty() ? "VELIREAD.COM" : texts.urlLabel.toUpperCase(Locale.US));
        c.drawText(domain + "  \u00B7  0 ADS", left, Math.min(colTop + 96f, bottomLimit), colophon);

        drawSealAndQr(c, ed, serifBold, right, colTop - 4f);
    }

    private void drawSealAndQr(Canvas c, Edition ed, Typeface serifBold, float rightEdge, float topY) {
        float cursorRight = rightEdge;
        if (options.showSeal) {
            float sealSize = 80f;
            float sx = cursorRight - sealSize;
            float sy = topY + 6f;
            drawSeal(c, sx, sy, sealSize, ed, serifBold);
            cursorRight = sx - 20f;
        }
        if (options.showQr) {
            int qrSize = 86;
            float qx = cursorRight - qrSize;
            float qy = topY + 3f;
            drawQrCode(c, qx, qy, qrSize, ed.darkQr);
        }
    }

    private String cleanTitle() {
        return (texts.title == null || texts.title.trim().isEmpty()) ? "VeliRead" : texts.title.trim();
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
        int speckles = (int) ((width * (long) height) / 1150L);
        for (int i = 0; i < speckles; i++) {
            int x = rng.nextInt(width);
            int y = rng.nextInt(height);
            int alpha = 6 + rng.nextInt(10);
            gp.setColor(lightPaper ? (alpha << 24) | 0x004A3F32 : (alpha << 24) | 0x00FFF8EE);
            c.drawRect(x, y, x + 2f, y + 2f, gp);
        }
    }

    private void drawSeal(Canvas c, float x, float y, float size, Edition ed, Typeface serifBold) {
        RectF r = new RectF(x, y, x + size, y + size);
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(ed.sealBg);
        c.drawRoundRect(r, 15f, 15f, bg);

        Paint inner = new Paint(Paint.ANTI_ALIAS_FLAG);
        inner.setStyle(Paint.Style.STROKE);
        inner.setColor(ed.sealStroke != 0 ? ed.sealStroke : ed.sealText);
        inner.setAlpha(ed.sealStroke != 0 ? 220 : 75);
        inner.setStrokeWidth(ed.sealStroke != 0 ? 2.2f : 1.5f);
        c.drawRoundRect(new RectF(x + 6f, y + 6f, x + size - 6f, y + size - 6f), 10f, 10f, inner);

        TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tp.setTypeface(serifBold);
        tp.setTextSize(size * 0.37f);
        tp.setColor(ed.sealText);
        tp.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = tp.getFontMetrics();
        float cy = y + size / 2f - (fm.ascent + fm.descent) / 2f;
        c.drawText("VR", x + size / 2f, cy, tp);
    }

    private void drawQrCode(Canvas c, float x, float y, int size, boolean darkModules) {
        try {
            String url = (texts.url == null || texts.url.trim().isEmpty())
                    ? "https://veliread.com" : texts.url.trim();
            com.google.zxing.common.BitMatrix matrix = new QRCodeWriter().encode(
                    url, BarcodeFormat.QR_CODE, size, size);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(darkModules ? 0xFF1F1C18 : 0xFFFAF6EE);
            int mw = matrix.getWidth();
            int mh = matrix.getHeight();
            float cellW = size / (float) mw;
            float cellH = size / (float) mh;
            for (int row = 0; row < mh; row++) {
                for (int col = 0; col < mw; col++) {
                    if (matrix.get(col, row)) {
                        c.drawRect(x + col * cellW, y + row * cellH,
                                x + (col + 1) * cellW, y + (row + 1) * cellH, p);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private Block fitQuoteBlock(String text, Typeface tf, float maxW, float maxH, boolean isCjk, float scaleBoost) {
        float maxSize = (isCjk ? 56f : 58f) * scaleBoost;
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
            for (int i = 0; i < text.length(); i++) {
                char ch = text.charAt(i);
                if (cur.length() > 0 && tp.measureText(cur.toString() + ch) > maxW) {
                    lines.add(cur.toString());
                    cur.setLength(0);
                }
                cur.append(ch);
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

    private Typeface resolveSerif(boolean cjk, boolean bold) {
        try {
            if (cjk) {
                Typeface sc = Typeface.createFromAsset(context.getAssets(),
                        bold ? "fonts/NotoSerifSC-SemiBold.otf" : "fonts/NotoSerifSC-Regular.otf");
                if (sc != null) return sc;
            }
            Typeface lit = TintUtil.literata(context, bold ? Typeface.BOLD : Typeface.NORMAL);
            if (lit != null) return lit;
        } catch (Throwable ignored) {
        }
        return Typeface.create(Typeface.SERIF, bold ? Typeface.BOLD : Typeface.NORMAL);
    }

    /**
     * Renders all 10 timeless museum-edition sample cards (1080x1350 PNG) natively via Android's
     * typography and canvas pipeline into externalFilesDir/showcase/ for verification & marketing.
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
                        "Meditations", "Marcus Aurelius", "02-penguin"},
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
            t.url = "https://veliread.com/share/";
            t.urlLabel = "veliread.com";
            fillDates(t);

            Options o = new Options();
            o.ratio = RATIO_4_5;
            o.cottonGrain = true;
            o.showSeal = true;
            o.showQr = (i == 4 || i == 9); // showcase QR cleanly on 2 editions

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
