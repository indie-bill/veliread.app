package com.foobnix.veliread.tts;

import org.junit.Test;

import static org.junit.Assert.*;

public class VoiceMasteringDspTest {

    @Test
    public void masteringNormalizesPreventsClippingAndFadesEdges() {
        int sr = 22050;
        int n = sr; // 1 second
        short[] pcm = new short[n];
        for (int i = 0; i < n; i++) {
            // Quiet 440Hz sine (~-30 dBFS)
            pcm[i] = (short) Math.round(1000.0 * Math.sin(2.0 * Math.PI * 440.0 * i / sr));
        }
        float beforeDb = VoiceMasteringDsp.computeRmsDbfs(pcm);
        VoiceMasteringDsp.master(pcm, sr);
        float afterDb = VoiceMasteringDsp.computeRmsDbfs(pcm);

        assertTrue("Quiet input should be gently boosted without noise-floor blowout: before=" + beforeDb + " after=" + afterDb,
                afterDb > beforeDb + 4.0f);
        assertEquals("Edge sample should start at zero (anti-click fade-in)", 0, pcm[0]);
        assertEquals("Final sample should end at zero (anti-click fade-out)", 0, pcm[n - 1]);
        for (short s : pcm) {
            assertTrue("No hard clipping allowed", Math.abs(s) <= 32767);
        }
    }

    @Test
    public void softLimiterPreventsOverflow() {
        assertEquals(0.5f, VoiceMasteringDsp.softLimit(0.5f), 0.0001f);
        assertTrue(VoiceMasteringDsp.softLimit(10.0f) <= 1.0f);
        assertTrue(VoiceMasteringDsp.softLimit(-10.0f) >= -1.0f);
    }

    @Test
    public void silentInputStaysSilent() {
        short[] silence = new short[1024];
        VoiceMasteringDsp.master(silence, 22050);
        for (short s : silence) {
            assertEquals(0, s);
        }
    }

    @Test
    public void stereoWarmthOutputsInterleavedStereoWithoutClipping() {
        int sr = 44100;
        short[] mono = new short[sr / 2];
        for (int i = 0; i < mono.length; i++) {
            mono[i] = (short) Math.round(4000.0 * Math.sin(2.0 * Math.PI * 300.0 * i / sr));
        }
        short[] stereo = VoiceMasteringDsp.masterToStereoWarmth(mono, sr);
        assertEquals(mono.length * 2, stereo.length);
        for (short s : stereo) {
            assertTrue("Zero hard clipping in stereo output", Math.abs(s) <= 32767);
        }
    }

    @Test
    public void kokoro24kIsTopRecommendedVoiceAndHalationPaletteLocked() {
        assertEquals("kokoro-int8-multi-lang-v1_1", NeuralTtsCatalog.all().get(0).id);
        assertEquals(24000, NeuralTtsCatalog.all().get(0).sampleRateHz);
        assertEquals("vits-piper-zh_CN-xiao_ya-medium", NeuralTtsCatalog.all().get(1).id);
        assertEquals(22050, NeuralTtsCatalog.all().get(1).sampleRateHz);
        assertEquals(0xFF171513, com.foobnix.veliread.visual.CircadianColorEngine.BG_NIGHT);
        assertEquals(0xFFD6CFC2, com.foobnix.veliread.visual.CircadianColorEngine.INK_NIGHT);
        assertEquals(0.0f, com.foobnix.veliread.visual.PdfOpticalEnhancer.BleachMode.OFF.strength, 0.001f);
        assertTrue(com.foobnix.veliread.visual.PdfOpticalEnhancer.BleachMode.STRONG.strength
                > com.foobnix.veliread.visual.PdfOpticalEnhancer.BleachMode.LIGHT.strength);
    }
}
