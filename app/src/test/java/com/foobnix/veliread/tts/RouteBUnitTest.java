package com.foobnix.veliread.tts;

import com.foobnix.veliread.share.QuoteVideoExporter;
import com.foobnix.veliread.ui.PeakEndReviewPrompt;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RouteBUnitTest {

    @Test
    public void peakEndPromptEnforcesAllThreeConditions() {
        long day = 24L * 60L * 60L * 1000L;
        long now = 100L * day;
        // Opens < 3 => blocked
        assertFalse(PeakEndReviewPrompt.canShowNow(2, false, 0, 0L, now));
        // Opens >= 3, never shown => allowed
        assertTrue(PeakEndReviewPrompt.canShowNow(3, false, 0, 0L, now));
        // Already supported => permanently blocked
        assertFalse(PeakEndReviewPrompt.canShowNow(10, true, 0, 0L, now));
        // Dismissed > 2 times => permanently blocked
        assertFalse(PeakEndReviewPrompt.canShowNow(10, false, 3, 0L, now));
        // Cooldown < 30 days => blocked
        assertFalse(PeakEndReviewPrompt.canShowNow(5, false, 1, now - 29L * day, now));
        // Cooldown >= 30 days => allowed
        assertTrue(PeakEndReviewPrompt.canShowNow(5, false, 1, now - 31L * day, now));
    }

    @Test
    public void quoteVideoVoiceMixClampsDurationAndNeverClips() {
        short[] mono8k = new short[8000 * 3]; // 3s at 8kHz
        for (int i = 0; i < mono8k.length; i++) {
            mono8k[i] = (short) Math.round(18000.0 * Math.sin(2.0 * Math.PI * 220.0 * i / 8000.0));
        }
        int[] durOut = new int[1];
        byte[] mixed = QuoteVideoExporter.mixVoiceWithAmbientPcm(mono8k, 8000, durOut);
        assertTrue("Duration should be within [6, 18]s", durOut[0] >= 6 && durOut[0] <= 18);
        assertEquals(durOut[0] * 44100 * 4, mixed.length);

        short[] resampled = QuoteVideoExporter.linearResampleMono(mono8k, 8000, 44100);
        assertTrue(Math.abs(resampled.length - 44100 * 3) <= 2);

        // Verify zero hard digital clipping
        for (int i = 0; i < mixed.length; i += 2) {
            short s = (short) ((mixed[i] & 0xFF) | (mixed[i + 1] << 8));
            assertTrue("Clipped sample detected", Math.abs(s) < 32768);
        }
    }
}
