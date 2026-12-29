package com.foobnix.veliread.visual;

import android.graphics.ColorMatrix;

/**
 * Pure local circadian colorimetry engine.
 * Smoothly interpolates display paper temperature along a physiological curve:
 * - Daytime (09:00–17:00): Warm Cotton Paper (~5500K, #FAF8F3)
 * - Dusk / Dawn transitions: Parchment (~4200K, #F2E5C9)
 * - Night (22:00–06:00): Amber Night Comfort (~2700K, #1A1612 / #E0D3B8)
 */
public final class CircadianColorEngine {

    public static final int KELVIN_DAY = 5500;
    public static final int KELVIN_PARCHMENT = 4200;
    public static final int KELVIN_NIGHT = 2700;

    public static final int BG_DAY = 0xFFFAF8F3;
    public static final int BG_PARCHMENT = 0xFFF2E5C9;
    // Halation-suppressed warm charcoal night surface & low-glare warm ivory ink (never harsh pure white)
    public static final int BG_NIGHT = 0xFF171513;
    public static final int INK_NIGHT = 0xFFD6CFC2;

    private CircadianColorEngine() {
    }

    /**
     * Returns smooth color temperature in Kelvin for a fractional local hour [0.0, 24.0).
     */
    public static int kelvinForHour(double hourOfDay) {
        double h = ((hourOfDay % 24.0) + 24.0) % 24.0;
        if (h >= 9.0 && h <= 17.0) {
            return KELVIN_DAY;
        }
        if (h >= 22.0 || h <= 6.0) {
            return KELVIN_NIGHT;
        }
        if (h > 17.0 && h < 22.0) {
            double t = (h - 17.0) / 5.0; // 0..1 sunset ramp
            return (int) Math.round(KELVIN_DAY - t * (KELVIN_DAY - KELVIN_NIGHT));
        }
        // 6.0 < h < 9.0 sunrise ramp
        double t = (h - 6.0) / 3.0;
        return (int) Math.round(KELVIN_NIGHT + t * (KELVIN_DAY - KELVIN_NIGHT));
    }

    /**
     * Normalized warmth factor in [0.0, 1.0]: 0.0 = 5500K day cotton, 1.0 = 2700K night amber.
     */
    public static float warmthFactor(int kelvin) {
        int clamped = Math.max(KELVIN_NIGHT, Math.min(KELVIN_DAY, kelvin));
        return (float) (KELVIN_DAY - clamped) / (float) (KELVIN_DAY - KELVIN_NIGHT);
    }

    /**
     * Builds a gentle blue-light attenuation ColorMatrix matching the target Kelvin temperature.
     */
    public static ColorMatrix colorMatrixForKelvin(int kelvin) {
        float w = warmthFactor(kelvin);
        float rScale = 1.0f;
        float gScale = 1.0f - 0.14f * w;
        float bScale = 1.0f - 0.34f * w;
        ColorMatrix m = new ColorMatrix();
        m.setScale(rScale, gScale, bScale, 1.0f);
        return m;
    }

    public static int recommendedPaperColor(double hourOfDay) {
        int k = kelvinForHour(hourOfDay);
        if (k <= 3100) return BG_NIGHT;
        if (k <= 4600) return BG_PARCHMENT;
        return BG_DAY;
    }
}
