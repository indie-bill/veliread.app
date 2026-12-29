package com.foobnix.veliread.tts;

/**
 * Clean, transparent studio mastering chain for offline neural TTS PCM output.
 *
 * Processing stages (in order):
 * 1. DC offset removal + 80 Hz 1-pole high-pass filter (eliminates sub-bass/DC drift from INT8 vocoders)
 * 2. Gentle peak normalization targeting -1.5 dBFS with hard cap MAX_GAIN = 1.8x
 *    (never amplifies silence noise floor into audible hiss/hum!)
 * 3. Gentle -38 dBFS downward expander (8ms attack / 60ms release) to keep inter-word pauses clean
 * 4. 10ms cosine anti-click fade-in / fade-out envelope
 * 5. Clean [-32767, 32767] clamping (zero excessive EQ or aggressive saturation)
 */
public final class VoiceMasteringDsp {

    public static final float TARGET_PEAK_DBFS = -1.5f;
    public static final float FADE_DURATION_MS = 10.0f;
    private static final float MAX_GAIN = 1.8f; // Gentle +5.1 dB ceiling; never lifts noise floor
    private static final float MIN_SIGNAL_PEAK = 0.01f;
    private static final float HIGHPASS_HZ = 80.0f;
    private static final float EXPANDER_THRESHOLD_DBFS = -38.0f;
    private static final float EXPANDER_RATIO = 3.0f; // Gentle downward expansion
    private static final float EXPANDER_MIN_GAIN = 0.06f; // ~ -24 dB floor attenuation
    private static final float EXPANDER_ATTACK_MS = 8.0f;
    private static final float EXPANDER_RELEASE_MS = 60.0f;

    private VoiceMasteringDsp() {
    }

    /**
     * Applies clean transparent mastering in-place to a 16-bit mono PCM buffer.
     *
     * @return the processed buffer (same reference for zero-allocation reuse)
     */
    public static short[] master(short[] pcm, int sampleRateHz) {
        return master(pcm, sampleRateHz, false);
    }

    /**
     * Applies clean transparent mastering to a 16-bit mono PCM buffer.
     * When {@code tightenSlowEdges} is true (used for ultra-slow speeds &lt; 0.75x),
     * tightens the downward expander (-33 dBFS, 4:1) and trims excess leading/trailing
     * stretched breath/silence (keeping a crisp 35ms pre-roll and 80ms tail decay).
     */
    public static short[] master(short[] pcm, int sampleRateHz, boolean tightenSlowEdges) {
        if (pcm == null || pcm.length == 0 || sampleRateHz <= 0) {
            return pcm;
        }
        int n = pcm.length;

        // 1. Compute DC offset (mean)
        double sum = 0.0;
        for (int i = 0; i < n; i++) {
            sum += pcm[i] / 32768.0;
        }
        float dcOffset = (float) (sum / n);

        // 2. Remove DC offset + 80 Hz 1-pole high-pass filter, and measure peak amplitude
        float rc = 1.0f / (2.0f * (float) Math.PI * HIGHPASS_HZ);
        float dt = 1.0f / sampleRateHz;
        float hpAlpha = rc / (rc + dt);
        float prevIn = 0f;
        float prevOut = 0f;

        float[] buf = new float[n];
        float peak = 0f;
        for (int i = 0; i < n; i++) {
            float x = (pcm[i] / 32768.0f) - dcOffset;
            float y = hpAlpha * (prevOut + x - prevIn);
            prevIn = x;
            prevOut = y;
            buf[i] = y;
            float av = Math.abs(y);
            if (av > peak) peak = av;
        }

        // 3. Gentle peak normalization (-1.5 dBFS target, capped at 1.8x max gain)
        float targetPeak = (float) Math.pow(10.0, TARGET_PEAK_DBFS / 20.0); // ~0.8414
        float normGain = 1.0f;
        if (peak > MIN_SIGNAL_PEAK) {
            float desired = targetPeak / peak;
            normGain = Math.min(MAX_GAIN, desired);
        }

        // 4. Gentle downward expander/gate (tightened for < 0.75x to remove stretched breathiness)
        float thrDb = tightenSlowEdges ? -33.0f : EXPANDER_THRESHOLD_DBFS;
        float ratio = tightenSlowEdges ? 4.0f : EXPANDER_RATIO;
        float minGain = tightenSlowEdges ? 0.02f : EXPANDER_MIN_GAIN;
        float attackMs = tightenSlowEdges ? 6.0f : EXPANDER_ATTACK_MS;
        float releaseMs = tightenSlowEdges ? 45.0f : EXPANDER_RELEASE_MS;

        float expThreshold = (float) Math.pow(10.0, thrDb / 20.0);
        float attackCoef = (float) Math.exp(-1.0 / (sampleRateHz * (attackMs / 1000.0f)));
        float releaseCoef = (float) Math.exp(-1.0 / (sampleRateHz * (releaseMs / 1000.0f)));
        float envFollower = 0f;
        float curExpGain = 1.0f;

        for (int i = 0; i < n; i++) {
            float s = buf[i] * normGain;
            float absS = Math.abs(s);
            if (absS > envFollower) {
                envFollower = attackCoef * envFollower + (1.0f - attackCoef) * absS;
            } else {
                envFollower = releaseCoef * envFollower + (1.0f - releaseCoef) * absS;
            }

            float targetExpGain = 1.0f;
            if (envFollower < expThreshold) {
                float ratioLevel = Math.max(1e-5f, envFollower / expThreshold);
                targetExpGain = (float) Math.pow(ratioLevel, ratio - 1.0f);
                if (targetExpGain < minGain) {
                    targetExpGain = minGain;
                }
            }
            if (targetExpGain > curExpGain) {
                curExpGain = attackCoef * curExpGain + (1.0f - attackCoef) * targetExpGain;
            } else {
                curExpGain = releaseCoef * curExpGain + (1.0f - releaseCoef) * targetExpGain;
            }
            buf[i] = s * curExpGain;
        }

        // 5. Optional leading/trailing silence & breath trim for ultra-slow speeds (< 0.75x)
        int start = 0;
        int end = n;
        if (tightenSlowEdges) {
            int win = Math.max(1, sampleRateHz / 100); // 10ms window
            float leadThr = (float) Math.pow(10.0, -34.0 / 20.0);
            float tailThr = (float) Math.pow(10.0, -38.0 / 20.0);
            int preRoll = (int) (sampleRateHz * 0.035f);
            int tailPad = (int) (sampleRateHz * 0.080f);
            for (int i = 0; i + win <= n; i += win) {
                double ms = 0.0;
                for (int j = i; j < i + win; j++) {
                    ms += buf[j] * buf[j];
                }
                if (Math.sqrt(ms / win) >= leadThr) {
                    start = Math.max(0, i - preRoll);
                    break;
                }
            }
            for (int i = n - win; i >= start; i -= win) {
                double ms = 0.0;
                for (int j = i; j < i + win; j++) {
                    ms += buf[j] * buf[j];
                }
                if (Math.sqrt(ms / win) >= tailThr) {
                    end = Math.min(n, i + win + tailPad);
                    break;
                }
            }
            if (end <= start + (sampleRateHz / 10)) {
                start = 0;
                end = n;
            }
        }

        // 6. Smooth cosine anti-click fade envelope (15ms for slow trimmed edges, 10ms otherwise)
        int outLen = end - start;
        float fadeMs = tightenSlowEdges ? 15.0f : FADE_DURATION_MS;
        int fadeSamples = Math.min((int) (sampleRateHz * (fadeMs / 1000.0f)), outLen / 4);
        short[] outArr = (start == 0 && end == n) ? pcm : new short[outLen];

        for (int i = 0; i < outLen; i++) {
            float s = buf[start + i];
            if (fadeSamples > 0) {
                if (i < fadeSamples) {
                    float env = 0.5f * (1f - (float) Math.cos(Math.PI * i / fadeSamples));
                    s *= env;
                } else if (i >= outLen - fadeSamples) {
                    int rem = outLen - 1 - i;
                    float env = 0.5f * (1f - (float) Math.cos(Math.PI * rem / fadeSamples));
                    s *= env;
                }
            }
            if (s > 1.0f) s = 1.0f;
            else if (s < -1.0f) s = -1.0f;
            int out = Math.round(s * 32767.0f);
            outArr[i] = (short) Math.max(-32767, Math.min(32767, out));
        }
        return outArr;
    }

    /** Soft hyperbolic tangent limiter helper (preserved for compatibility). */
    public static float softLimit(float x) {
        if (x > 1.0f) return 1.0f;
        if (x < -1.0f) return -1.0f;
        return x;
    }

    /**
     * Produces interleaved 16-bit stereo PCM with subtle studio warmth.
     */
    public static short[] masterToStereoWarmth(short[] monoPcm, int sampleRateHz) {
        if (monoPcm == null || monoPcm.length == 0 || sampleRateHz <= 0) {
            return new short[0];
        }
        short[] m = monoPcm.clone();
        master(m, sampleRateHz);

        int n = m.length;
        int haasDelay = Math.max(1, Math.round(sampleRateHz * 0.0005f)); // 0.5ms micro-delay
        short[] stereo = new short[n * 2];
        for (int i = 0; i < n; i++) {
            short l = m[i];
            short r = (i >= haasDelay ? m[i - haasDelay] : m[0]);
            stereo[i * 2] = l;
            stereo[i * 2 + 1] = r;
        }
        return stereo;
    }

    /** Computes RMS level in dBFS for verification/telemetry. */
    public static float computeRmsDbfs(short[] pcm) {
        if (pcm == null || pcm.length == 0) return -120f;
        double sumSq = 0.0;
        for (short s : pcm) {
            double v = s / 32768.0;
            sumSq += v * v;
        }
        double rms = Math.sqrt(sumSq / pcm.length);
        if (rms <= 1e-6) return -120f;
        return (float) (20.0 * Math.log10(rms));
    }
}
