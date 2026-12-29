package com.foobnix.veliread.visual;

import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.RectF;

/**
 * Optical enhancement utilities for scanned PDF & academic double-column papers:
 * 1. Adaptive background-whitening / gray-cast removal filter that preserves glyph crispness.
 * 2. Sequential two-column crop rect generator (left column top-to-bottom -> right column).
 */
public final class PdfOpticalEnhancer {

    private PdfOpticalEnhancer() {
    }

    /** Three-state adaptive bleaching mode for yellowed/gray scanned PDFs. */
    public enum BleachMode {
        OFF(0.0f),
        LIGHT(0.50f),
        STRONG(0.88f);

        public final float strength;

        BleachMode(float strength) {
            this.strength = strength;
        }
    }

    public static ColorMatrix scanCleanMatrix(BleachMode mode) {
        return scanCleanMatrix(mode == null ? 0f : mode.strength);
    }

    public static ColorMatrixColorFilter scanCleanFilter(BleachMode mode) {
        if (mode == null || mode == BleachMode.OFF) return null;
        return scanCleanFilter(mode.strength);
    }

    /**
     * Produces a ColorMatrix that lifts yellowed/gray scanned paper toward crisp paper white
     * while slightly deepening ink strokes for optical readability.
     *
     * @param strength normalized [0.0, 1.0]; recommended default 0.55f.
     */
    public static ColorMatrix scanCleanMatrix(float strength) {
        float s = Math.max(0f, Math.min(1f, strength));
        float contrast = 1.0f + 0.42f * s;
        float translate = -18.0f * s + 14.0f * s; // slight white-point lift balanced with ink depth
        ColorMatrix m = new ColorMatrix(new float[]{
                contrast, 0, 0, 0, translate + 24f * s,
                0, contrast, 0, 0, translate + 24f * s,
                0, 0, contrast, 0, translate + 28f * s,
                0, 0, 0, 1, 0
        });
        return m;
    }

    public static ColorMatrixColorFilter scanCleanFilter(float strength) {
        return new ColorMatrixColorFilter(scanCleanMatrix(strength));
    }

    /**
     * Normalized crop rectangles [leftColumn, rightColumn] with subtle gutter overlap
     * so two-column academic PDFs can be paged seamlessly in reading order.
     */
    public static RectF[] splitTwoColumnRects(float gutterOverlap) {
        float ov = Math.max(0f, Math.min(0.06f, gutterOverlap));
        RectF left = new RectF(0.0f, 0.0f, 0.5f + ov, 1.0f);
        RectF right = new RectF(0.5f - ov, 0.0f, 1.0f, 1.0f);
        return new RectF[]{left, right};
    }

    /**
     * Plain-float array variant safe for JVM unit tests (returns {leftL,leftT,leftR,leftB, rightL,rightT,rightR,rightB}).
     */
    public static float[] splitTwoColumnBounds(float gutterOverlap) {
        float ov = Math.max(0f, Math.min(0.06f, gutterOverlap));
        return new float[]{0.0f, 0.0f, 0.5f + ov, 1.0f, 0.5f - ov, 0.0f, 1.0f, 1.0f};
    }
}
