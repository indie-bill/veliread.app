package com.foobnix.ui2.share;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;

import com.foobnix.pdf.info.TintUtil;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.qrcode.QRCodeWriter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Editorial gallery-grade quote card renderer for VeliRead.
 * Five museum-print palettes (Broadsheet, Chapbook, Margin, Night, Cinnabar) across
 * three social aspect ratios (4:5 Feed, 9:16 Story, 1:1 Square), with optional archival
 * cotton grain, cinnabar VR colophon seal, and scannable attribution QR.
 */
public class ShareQuoteCard {

    public static final int T_DATE_PAPER = 0;           // Broadsheet (Archival Cotton + Dot Margin)
    public static final int T_VERTICAL_SPINE_NIGHT = 1; // Chapbook (Warm Parchment + Press Rules)
    public static final int T_COVER_FULL_PAPER = 2;     // Margin (Alabaster + Cinnabar Left Rule)
    public static final int T_CINNABAR_FRAME_PAPER = 3; // Night (Deep Obsidian + Bronze Hairline)
    public static final int T_GALLERY_NIGHT = 4;        // Cinnabar (Collector Vermilion Poster)
    public static final int TEMPLATE_COUNT = 5;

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

    private static final class Palette {
        final int outerBg;
        final int innerBg;
        final int dotColor;
        final int frameColor;
        final int kickerColor;
        final int inkColor;
        final int mutedColor;
        final int ruleColor;
        final int sealBg;
        final int sealStroke;
        final int sealText;
        final boolean darkQr;
        final boolean showDotMargin;
        final boolean leftCinnabarRule;

        Palette(int outerBg, int innerBg, int dotColor, int frameColor, int kickerColor,
                int inkColor, int mutedColor, int ruleColor, int sealBg, int sealStroke,
                int sealText, boolean darkQr, boolean showDotMargin, boolean leftCinnabarRule) {
            this.outerBg = outerBg;
            this.innerBg = innerBg;
            this.dotColor = dotColor;
            this.frameColor = frameColor;
            this.kickerColor = kickerColor;
            this.inkColor = inkColor;
            this.mutedColor = mutedColor;
            this.ruleColor = ruleColor;
            this.sealBg = sealBg;
            this.sealStroke = sealStroke;
            this.sealText = sealText;
            this.darkQr = darkQr;
            this.showDotMargin = showDotMargin;
            this.leftCinnabarRule = leftCinnabarRule;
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

    private int W = 1080;
    private int H = 1350;

    private Typeface serifRegular;
    private Typeface serifBold;
    private Typeface sansRegular;
    private Typeface monoRegular;

    private ShareQuoteCard(Context context, Texts texts, int template, Bitmap cover, Options options) {
        this.context = context;
        this.texts = texts;
        this.template = template;
        this.cover = cover;
        this.options = options == null ? new Options() : options;
        if (this.options.ratio == RATIO_9_16) {
            this.W = 1080;
            this.H = 1920;
        } else if (this.options.ratio == RATIO_1_1) {
            this.W = 1080;
            this.H = 1080;
        } else {
            this.W = 1080;
            this.H = 1350;
        }
    }

    public static ShareQuoteCard create(Context context, Texts texts, int template, Bitmap cover) {
        return new ShareQuoteCard(context, texts, template, cover, new Options());
    }

    public static ShareQuoteCard create(Context context, Texts texts, int template, Bitmap cover, Options options) {
        return new ShareQuoteCard(context, texts, template, cover, options);
    }

    public Bitmap render() {
        Bitmap bitmap = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bitmap);
        try {
            boolean cjkContent = hasCjk(texts.quote) || hasCjk(texts.title);
            if (cjkContent) {
                Typeface noto = loadAssetFont("fonts/NotoSerifSC-VeliRead.ttf");
                serifRegular = noto;
                serifBold = Typeface.create(noto, Typeface.BOLD);
            } else {
                serifRegular = TintUtil.literata(context, Typeface.NORMAL);
                serifBold = TintUtil.literata(context, Typeface.BOLD);
            }
            sansRegular = Typeface.SANS_SERIF;
            monoRegular = Typeface.MONOSPACE;

            Palette pal = paletteFor(template);
            drawEditorialCard(c, bitmap, pal);
        } catch (Throwable e) {
            android.util.Log.e("ShareQuoteCard", "render failed for template " + template, e);
        }
        return bitmap;
    }

    private Palette paletteFor(int t) {
        switch (t) {
            case T_VERTICAL_SPINE_NIGHT: // Chapbook (Warm Antique Parchment)
                return new Palette(
                        0xFFEADBC0, 0xFFF2E6CE, 0xFFD0BE9D, 0xFFD5C4A2,
                        0xFF9A3423, 0xFF231B14, 0xFF6E5D4B, 0xFFD1BFA0,
                        0xFFA63423, 0xFF8A291A, 0xFFFAF4E8, false, true, false);
            case T_COVER_FULL_PAPER: // Margin (Pure Alabaster + Cinnabar Left Rule)
                return new Palette(
                        0xFFF5F2EC, 0xFFFFFDF9, 0xFFE6E0D5, 0xFFE6E0D5,
                        0xFFB83B28, 0xFF1C1917, 0xFF6B655E, 0xFFE8E2D8,
                        0xFFB83B28, 0xFF9A2E1E, 0xFFFAF9F6, false, false, true);
            case T_CINNABAR_FRAME_PAPER: // Night (Deep Obsidian Velvet)
                return new Palette(
                        0xFF12100F, 0xFF1A1716, 0xFF2E2824, 0xFF332C28,
                        0xFFE05A45, 0xFFF4EFE6, 0xFFA59C92, 0xFF312B27,
                        0xFFC4422E, 0xFFE06451, 0xFFFAF9F6, true, true, false);
            case T_GALLERY_NIGHT: // Cinnabar (Collector Vermilion Poster)
                return new Palette(
                        0xFF9A2F20, 0xFFA63424, 0xFFBF4D3C, 0xFFC85D4C,
                        0xFFF5D8CE, 0xFFFCF7F2, 0xFFE8C2B8, 0xFFC55746,
                        0xFFFCF7F2, 0xFFE8C2B8, 0xFF9A2F20, true, false, false);
            case T_DATE_PAPER: // Broadsheet (Default Archival Cotton Paper - exact design-v2 Screen 17)
            default:
                return new Palette(
                        0xFFF3EEE3, 0xFFFAF7F0, 0xFFD9D0C1, 0xFFE3DACB,
                        0xFFB83B28, 0xFF1C1917, 0xFF706960, 0xFFE5DDD0,
                        0xFFB83B28, 0xFF9A2E1E, 0xFFFAF9F6, false, true, false);
        }
    }

    private void drawEditorialCard(Canvas c, Bitmap b, Palette p) {
        c.drawColor(p.outerBg);

        final float outerPad = (options.ratio == RATIO_1_1) ? 56f : 66f;
        final float cardL = outerPad;
        final float cardT = (options.ratio == RATIO_9_16) ? 120f : outerPad;
        final float cardR = W - outerPad;
        final float cardB = H - ((options.ratio == RATIO_9_16) ? 120f : outerPad);

        // Subtle dot-grid in archival outer margin (signature Broadsheet / Chapbook print texture)
        if (p.showDotMargin) {
            Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            dotPaint.setColor(p.dotColor);
            dotPaint.setAlpha(155);
            int step = 28;
            for (int y = 22; y < H; y += step) {
                for (int x = 22; x < W; x += step) {
                    if (x < cardL - 6 || x > cardR + 6 || y < cardT - 6 || y > cardB + 6) {
                        c.drawCircle(x, y, 2.3f, dotPaint);
                    }
                }
            }
        }

        // Inner archival paper sheet with crisp hairline border
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(p.innerBg);
        RectF innerRect = new RectF(cardL, cardT, cardR, cardB);
        c.drawRoundRect(innerRect, 18f, 18f, fill);

        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setColor(p.frameColor);
        stroke.setStrokeWidth(2.2f);
        c.drawRoundRect(innerRect, 18f, 18f, stroke);

        // Delicate second inner letterpress rule
        Paint innerStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerStroke.setStyle(Paint.Style.STROKE);
        innerStroke.setColor(p.frameColor);
        innerStroke.setAlpha(115);
        innerStroke.setStrokeWidth(1.2f);
        c.drawRoundRect(new RectF(cardL + 14f, cardT + 14f, cardR - 14f, cardB - 14f), 12f, 12f, innerStroke);

        // Margin layout: bold left cinnabar rule inside sheet
        final float padX = cardL + (p.leftCinnabarRule ? 94f : 76f);
        final float rightEdge = cardR - 76f;
        final float contentW = rightEdge - padX;

        // Top editorial kicker bar: EXCERPT (left, cinnabar mono) + Date (right, muted mono)
        float headerY = cardT + 78f;
        String leftKicker = "EXCERPT";
        if (texts.chapter != null && texts.chapter.trim().length() > 0) {
            leftKicker = "EXCERPT \u00B7 " + texts.chapter.trim().toUpperCase(Locale.ROOT);
        } else if (texts.title != null && texts.title.trim().length() > 0 && texts.title.trim().length() <= 24) {
            leftKicker = "EXCERPT \u00B7 " + texts.title.trim().toUpperCase(Locale.ROOT);
        }
        TextPaint kickerPaint = makeTextPaint(monoRegular, 22f, p.kickerColor);
        kickerPaint.setLetterSpacing(0.14f);
        kickerPaint.setFakeBoldText(true);
        c.drawText(ellipsizeSingleLine(kickerPaint, leftKicker, contentW * 0.68f), padX, headerY, kickerPaint);

        String rightStamp = (texts.dateLine != null && texts.dateLine.length() > 0)
                ? texts.dateLine.toUpperCase(Locale.ROOT)
                : "";
        TextPaint datePaint = makeTextPaint(monoRegular, 21f, p.mutedColor);
        datePaint.setLetterSpacing(0.10f);
        float dateW = datePaint.measureText(rightStamp);
        c.drawText(rightStamp, rightEdge - dateW, headerY, datePaint);

        // Bottom colophon area reservation
        final float footerBottom = cardB - 72f;
        final float sealSize = 86f;
        final float qrSize = 102f;
        float rightReservedW = 0f;
        if (options.showSeal) rightReservedW += sealSize + 24f;
        if (options.showQr) rightReservedW += qrSize + 24f;
        float metaMaxW = Math.max(260f, contentW - rightReservedW);

        String cleanTitle = texts.title == null ? "" : texts.title.trim();
        String cleanAuthor = texts.author == null ? "" : texts.author.trim();
        String urlBrand = (texts.urlLabel != null && texts.urlLabel.length() > 0) ? texts.urlLabel : "veliread.com";

        Block titleBlock = fit(cleanTitle.isEmpty() ? "VeliRead" : cleanTitle, metaMaxW, 2, 34f, 22f, 1.24f, serifBold);
        Block authorBlock = cleanAuthor.isEmpty()
                ? new Block(new String[0], 24f, 30f)
                : fit(cleanAuthor, metaMaxW, 1, 24f, 18f, 1.25f, sansRegular);

        float colophonH = titleBlock.height()
                + (authorBlock.lines.length > 0 ? 10f + authorBlock.height() : 0f)
                + 18f + 22f; // url line
        colophonH = Math.max(colophonH, options.showQr ? qrSize : (options.showSeal ? sealSize : 60f));

        float dividerY = footerBottom - colophonH - 42f;

        // Quote optical stage (between headerY + 56 and dividerY - 48)
        float quoteTop = headerY + 58f;
        float quoteBottom = dividerY - 52f;
        float availableH = Math.max(180f, quoteBottom - quoteTop);

        String rawQuote = texts.quote == null ? "" : texts.quote.trim();
        String formattedQuote = formatTypographicQuote(rawQuote);

        // Optical scaling: short impactful quotes look monumental; longer passages remain airy
        float maxQuoteSize = rawQuote.length() <= 60 ? 68f
                : (rawQuote.length() <= 140 ? 58f : (rawQuote.length() <= 260 ? 48f : 40f));
        if (options.ratio == RATIO_1_1) {
            maxQuoteSize = Math.min(maxQuoteSize, 54f);
        }

        Block quoteBlock = fit(formattedQuote, contentW, availableH, maxQuoteSize, 24f, 1.48f, serifRegular);
        float qStartY = quoteTop + Math.max(0f, (availableH - quoteBlock.height()) * 0.44f);

        // Margin template vertical cinnabar accent rule alongside quote
        if (p.leftCinnabarRule) {
            Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
            bar.setColor(p.kickerColor);
            float ruleX = cardL + 60f;
            c.drawRoundRect(new RectF(ruleX, qStartY + 8f, ruleX + 7f, qStartY + quoteBlock.height() - 6f), 4f, 4f, bar);
        }

        drawBlock(c, quoteBlock, padX, qStartY, serifRegular, p.inkColor);

        // Hairline colophon divider
        Paint rulePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        rulePaint.setColor(p.ruleColor);
        rulePaint.setStrokeWidth(2f);
        c.drawLine(padX, dividerY, rightEdge, dividerY, rulePaint);

        // Draw Book Title + Author + quiet veliread.com colophon
        float metaY = dividerY + 42f;
        drawBlock(c, titleBlock, padX, metaY, serifBold, p.inkColor);
        float curY = metaY + titleBlock.height();
        if (authorBlock.lines.length > 0) {
            curY += 10f;
            drawBlock(c, authorBlock, padX, curY, sansRegular, p.mutedColor);
            curY += authorBlock.height();
        }
        curY += 18f;
        TextPaint brandPaint = makeTextPaint(monoRegular, 19f, p.mutedColor);
        brandPaint.setLetterSpacing(0.10f);
        brandPaint.setAlpha(185);
        c.drawText(urlBrand.toUpperCase(Locale.ROOT) + "  \u00B7  0 ADS", padX, curY + 18f, brandPaint);

        // Draw sculpted VR Wax Seal and/or crisp QR code on the right of colophon
        float rightCursor = rightEdge;
        float colophonCenterY = dividerY + 42f + colophonH / 2f;

        if (options.showSeal) {
            float sx = rightCursor - sealSize;
            float sy = colophonCenterY - sealSize / 2f;
            drawVrSeal(c, sx, sy, sealSize, p);
            rightCursor = sx - 22f;
        }
        if (options.showQr) {
            Bitmap qrBmp = makeQr(texts.url, (int) qrSize, p.darkQr ? 0xFFF4EFE6 : 0xFF1C1917);
            if (qrBmp != null) {
                float qx = rightCursor - qrSize;
                float qy = colophonCenterY - qrSize / 2f;
                c.drawBitmap(qrBmp, qx, qy, null);
                qrBmp.recycle();
            }
        }

        // Tactile archival cotton paper grain overlay
        if (options.cottonGrain) {
            applySubtleGrain(b, p.darkQr ? 0.035f : 0.045f);
        }
    }

    private void drawVrSeal(Canvas c, float x, float y, float size, Palette p) {
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(p.sealBg);
        RectF r = new RectF(x, y, x + size, y + size);
        c.drawRoundRect(r, size * 0.20f, size * 0.20f, bg);

        Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        rim.setStyle(Paint.Style.STROKE);
        rim.setColor(p.sealStroke);
        rim.setStrokeWidth(2.4f);
        c.drawRoundRect(new RectF(x + 5f, y + 5f, x + size - 5f, y + size - 5f), size * 0.14f, size * 0.14f, rim);

        TextPaint tp = makeTextPaint(serifBold, size * 0.43f, p.sealText);
        tp.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = tp.getFontMetrics();
        float baseline = y + size / 2f - (fm.ascent + fm.descent) / 2f;
        c.drawText("VR", x + size / 2f, baseline, tp);
    }

    private String formatTypographicQuote(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        if (raw.startsWith("\u201C") || raw.startsWith("\"") || raw.startsWith("\u300C")) {
            return raw;
        }
        return "\u201C" + raw + "\u201D";
    }

    private String ellipsizeSingleLine(TextPaint p, String s, float maxW) {
        if (p.measureText(s) <= maxW) return s;
        String cut = s;
        while (cut.length() > 3 && p.measureText(cut + "\u2026") > maxW) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "\u2026";
    }

    private Block fit(String text, float maxW, int maxLines, float maxSize, float minSize, float leadingMult, Typeface tf) {
        for (float sz = maxSize; sz >= minSize; sz -= 2f) {
            TextPaint tp = makeTextPaint(tf, sz, 0xFF000000);
            String[] lines = wrap(tp, text, maxW);
            if (lines.length <= maxLines) {
                return new Block(lines, sz, sz * leadingMult);
            }
        }
        TextPaint tp = makeTextPaint(tf, minSize, 0xFF000000);
        String[] all = wrap(tp, text, maxW);
        if (all.length > maxLines) {
            String[] trimmed = new String[maxLines];
            System.arraycopy(all, 0, trimmed, 0, maxLines);
            trimmed[maxLines - 1] = ellipsizeSingleLine(tp, trimmed[maxLines - 1], maxW);
            return new Block(trimmed, minSize, minSize * leadingMult);
        }
        return new Block(all, minSize, minSize * leadingMult);
    }

    private Block fit(String text, float maxW, float maxH, float maxSize, float minSize, float leadingMult, Typeface tf) {
        for (float sz = maxSize; sz >= minSize; sz -= 2f) {
            TextPaint tp = makeTextPaint(tf, sz, 0xFF000000);
            String[] lines = wrap(tp, text, maxW);
            if (lines.length * (sz * leadingMult) <= maxH) {
                return new Block(lines, sz, sz * leadingMult);
            }
        }
        TextPaint tp = makeTextPaint(tf, minSize, 0xFF000000);
        String[] lines = wrap(tp, text, maxW);
        int maxAllowed = Math.max(1, (int) (maxH / (minSize * leadingMult)));
        if (lines.length > maxAllowed) {
            String[] trimmed = new String[maxAllowed];
            System.arraycopy(lines, 0, trimmed, 0, maxAllowed);
            trimmed[maxAllowed - 1] = ellipsizeSingleLine(tp, trimmed[maxAllowed - 1], maxW);
            lines = trimmed;
        }
        return new Block(lines, minSize, minSize * leadingMult);
    }

    private void drawBlock(Canvas c, Block block, float x, float topY, Typeface tf, int color) {
        TextPaint tp = makeTextPaint(tf, block.size, color);
        Paint.FontMetrics fm = tp.getFontMetrics();
        float y = topY - fm.ascent;
        for (String line : block.lines) {
            c.drawText(line, x, y, tp);
            y += block.leading;
        }
    }

    private TextPaint makeTextPaint(Typeface tf, float size, int color) {
        TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        tp.setTypeface(tf);
        tp.setTextSize(size);
        tp.setColor(color);
        return tp;
    }

    private Bitmap makeQr(String content, int sizePx, int fgColor) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            com.google.zxing.common.BitMatrix matrix = writer.encode(
                    content == null || content.isEmpty() ? "https://veliread.com" : content,
                    BarcodeFormat.QR_CODE, sizePx, sizePx);
            Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
            int[] pixels = new int[sizePx * sizePx];
            for (int y = 0; y < sizePx; y++) {
                for (int x = 0; x < sizePx; x++) {
                    pixels[y * sizePx + x] = matrix.get(x, y) ? fgColor : 0x00000000;
                }
            }
            bmp.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx);
            return bmp;
        } catch (Throwable e) {
            return null;
        }
    }

    private void applySubtleGrain(Bitmap b, float strength) {
        int w = b.getWidth(), h = b.getHeight();
        int[] px = new int[w * h];
        b.getPixels(px, 0, w, 0, 0, w, h);
        Random rng = new Random(4217L);
        int amp = Math.max(4, Math.round(strength * 255f));
        for (int i = 0; i < px.length; i += 2) {
            int c = px[i];
            int d = rng.nextInt(amp * 2 + 1) - amp;
            int r = clamp((c >> 16) & 0xFF, d);
            int g = clamp((c >> 8) & 0xFF, d);
            int bl = clamp(c & 0xFF, d);
            px[i] = (c & 0xFF000000) | (r << 16) | (g << 8) | bl;
        }
        b.setPixels(px, 0, w, 0, 0, w, h);
    }

    private int clamp(int v, int d) {
        int out = v + d;
        return out < 0 ? 0 : (out > 255 ? 255 : out);
    }

    private Typeface loadAssetFont(String asset) {
        try {
            return Typeface.createFromAsset(context.getAssets(), asset);
        } catch (Throwable ignored) {
            return Typeface.SERIF;
        }
    }

    private String[] wrap(TextPaint p, String text, float maxWidth) {
        String body = text == null ? "" : text.trim();
        if (body.length() == 0) return new String[]{""};
        List<String> out = new ArrayList<>();
        for (String para : body.split("\n")) {
            for (String line : wrapLine(p, para.trim(), maxWidth)) {
                if (line.length() > 0) out.add(line);
            }
        }
        return out.toArray(new String[0]);
    }

    private String[] wrapLine(TextPaint p, String body, float maxWidth) {
        if (body == null || body.length() == 0) return new String[0];
        if (body.indexOf(' ') >= 0 && !hasCjk(body)) {
            return wrapWords(p, body, maxWidth);
        }
        String noStart = "，。、；：！？）》」』】…·,.;:!?)]}";
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < body.length(); i++) {
            char ch = body.charAt(i);
            if (p.measureText(cur.toString() + ch) > maxWidth && cur.length() > 0) {
                if (noStart.indexOf(ch) >= 0 && cur.length() > 1) {
                    char last = cur.charAt(cur.length() - 1);
                    lines.add(cur.substring(0, cur.length() - 1));
                    cur.setLength(0);
                    cur.append(last).append(ch);
                } else {
                    lines.add(cur.toString());
                    cur.setLength(0);
                    cur.append(ch);
                }
            } else {
                cur.append(ch);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        return lines.toArray(new String[0]);
    }

    private String[] wrapWords(TextPaint p, String body, float maxWidth) {
        String[] words = body.split("\\s+");
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : words) {
            String candidate = cur.length() == 0 ? word : cur + " " + word;
            if (p.measureText(candidate) > maxWidth && cur.length() > 0) {
                lines.add(cur.toString());
                cur.setLength(0);
                cur.append(word);
            } else {
                cur.setLength(0);
                cur.append(candidate);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        return lines.toArray(new String[0]);
    }

    private boolean hasCjk(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= 0x2E80 && ch <= 0x9FFF) return true;
        }
        return false;
    }

    public static void pruneOldCards(java.io.File dir) {
        if (dir == null || !dir.isDirectory()) return;
        java.io.File[] files = dir.listFiles();
        if (files == null) return;
        long cutoff = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000;
        for (java.io.File f : files) {
            if (f != null && f.isFile() && f.lastModified() < cutoff) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }

    public static void fillDates(Texts texts) {
        Date now = new Date();
        Locale locale = Locale.ENGLISH;
        texts.day = new SimpleDateFormat("dd", locale).format(now);
        texts.year = new SimpleDateFormat("yyyy", locale).format(now);
        texts.weekday = new SimpleDateFormat("EEEE", locale).format(now);
        texts.dateLine = new SimpleDateFormat("MMM d, yyyy", locale).format(now);
        texts.monthLabel = new SimpleDateFormat("MMMM", locale).format(now).toUpperCase(locale);
        texts.monthYearLine = new SimpleDateFormat("MMMM yyyy", locale).format(now);
        texts.verticalDate = new SimpleDateFormat("yyyy.MM.dd", locale).format(now);
    }
}
