package com.foobnix.veliread.share;

/**
 * 100% original, CC0 copyright-free procedural warm ambient piano/pad synthesizer.
 * Produces 44.1 kHz 16-bit stereo PCM samples with a gentle Cmaj7 -> Am7 -> Fmaj7 -> G6 chord
 * progression and smooth fade-in / fade-out envelope for animated quote videos.
 */
public final class AmbientAudioSynthesizer {

    public static final int SAMPLE_RATE = 44100;
    public static final int CHANNELS = 2;

    // Gentle warm Rhodes-like chords in Hz (Cmaj7, Am7, Fmaj7, G6)
    private static final double[][] CHORDS = {
            {261.63, 329.63, 392.00, 493.88},
            {220.00, 261.63, 329.63, 392.00},
            {174.61, 220.00, 261.63, 329.63},
            {196.00, 246.94, 293.66, 329.63},
    };

    private AmbientAudioSynthesizer() {
    }

    /**
     * Synthesizes interleaved stereo 16-bit PCM bytes (little-endian) for the requested duration.
     */
    public static byte[] synthesizeWarmAmbientPcm(int durationSec) {
        int sec = Math.max(2, Math.min(20, durationSec));
        int totalFrames = sec * SAMPLE_RATE;
        byte[] pcm = new byte[totalFrames * CHANNELS * 2];
        double chordDur = sec / (double) CHORDS.length;
        double fadeInSec = Math.min(1.0, sec * 0.14);
        double fadeOutSec = Math.min(1.4, sec * 0.18);

        for (int i = 0; i < totalFrames; i++) {
            double t = i / (double) SAMPLE_RATE;
            int chordIdx = Math.min(CHORDS.length - 1, (int) (t / chordDur));
            double localT = t - chordIdx * chordDur;
            double[] freqs = CHORDS[chordIdx];

            // Soft felt-piano envelope per chord
            double noteEnv = Math.min(1.0, localT / 0.12) * Math.exp(-localT * 0.55);
            // Global smooth fade-in / fade-out
            double globalEnv = 1.0;
            if (t < fadeInSec) globalEnv = t / fadeInSec;
            else if (t > sec - fadeOutSec) globalEnv = Math.max(0.0, (sec - t) / fadeOutSec);

            double left = 0.0;
            double right = 0.0;
            for (int k = 0; k < freqs.length; k++) {
                double f = freqs[k];
                double phase = 2.0 * Math.PI * f * t;
                // Fundamental + subtle 2nd harmonic warmth
                double voice = (0.78 * Math.sin(phase) + 0.18 * Math.sin(2.0 * phase) * Math.exp(-localT * 1.1));
                double pan = (k % 2 == 0) ? 0.62 : 0.38;
                left += voice * pan;
                right += voice * (1.0 - pan);
            }
            double gain = 0.22 * noteEnv * globalEnv;
            short sL = clamp16((int) Math.round(left * gain * 32767.0));
            short sR = clamp16((int) Math.round(right * gain * 32767.0));

            int idx = i * 4;
            pcm[idx] = (byte) (sL & 0xFF);
            pcm[idx + 1] = (byte) ((sL >> 8) & 0xFF);
            pcm[idx + 2] = (byte) (sR & 0xFF);
            pcm[idx + 3] = (byte) ((sR >> 8) & 0xFF);
        }
        return pcm;
    }

    private static short clamp16(int v) {
        if (v > Short.MAX_VALUE) return Short.MAX_VALUE;
        if (v < Short.MIN_VALUE) return Short.MIN_VALUE;
        return (short) v;
    }
}
