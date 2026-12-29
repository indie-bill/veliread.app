package com.foobnix.veliread.tts;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

import java.util.Random;

/**
 * Pure mathematical DSP pink-noise ambient bed synthesizer (Paul Kellet 3-stage IIR filter).
 * Zero external audio files, zero copyright risk, ultra-low loudness to gently mask TTS artifacts.
 */
public final class AmbientSoundSynthesizer {

    public enum Mode {
        OFF, RAIN, HEARTH
    }

    private static final int SAMPLE_RATE = 22050;
    private static final AmbientSoundSynthesizer INSTANCE = new AmbientSoundSynthesizer();

    private volatile boolean running;
    private volatile Mode currentMode = Mode.OFF;
    private volatile float volumeGain = 1.0f;
    private volatile boolean voiceActive = false;
    private Thread worker;

    public static AmbientSoundSynthesizer get() {
        return INSTANCE;
    }

    public Mode getMode() {
        return currentMode;
    }

    /**
     * Broadcast Auto-Ducking: smoothly attenuates ambient bed by -6 dB (x0.5) while voice is active
     * (Attack = 80ms) and floats back naturally during pauses/breaths (Release = 450ms).
     */
    public void setVoiceActive(boolean active) {
        this.voiceActive = active;
    }

    public boolean isVoiceActive() {
        return voiceActive;
    }

    public void setVolumeGain(float gain) {
        this.volumeGain = Math.max(0f, Math.min(1f, gain));
    }

    public synchronized void setMode(Mode mode) {
        if (mode == null) mode = Mode.OFF;
        if (mode == currentMode && (mode == Mode.OFF || running)) return;
        stop();
        currentMode = mode;
        if (mode != Mode.OFF) {
            start(mode);
        }
    }

    public synchronized void start(final Mode mode) {
        stop();
        currentMode = mode;
        running = true;
        worker = new Thread(() -> renderLoop(mode), "VeliRead-AmbientDSP");
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();
    }

    public synchronized void stop() {
        running = false;
        currentMode = Mode.OFF;
        if (worker != null) {
            worker.interrupt();
            worker = null;
        }
    }

    private void renderLoop(Mode mode) {
        int minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
        int bufBytes = Math.max(minBuf, 4096);
        AudioTrack track = null;
        try {
            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setBufferSizeInBytes(bufBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build();
            track.play();

            short[] buf = new short[1024];
            Random rng = new Random(mode == Mode.RAIN ? 1901L : 2026L);
            float b0 = 0f, b1 = 0f, b2 = 0f;
            float baseAmp = (mode == Mode.RAIN) ? 0.032f : 0.026f;

            float duckEnv = 1.0f;
            float attackCoeff = (float) Math.exp(-1.0 / (SAMPLE_RATE * 0.080));  // 80ms Attack
            float releaseCoeff = (float) Math.exp(-1.0 / (SAMPLE_RATE * 0.450)); // 450ms Release

            while (running && !Thread.currentThread().isInterrupted()) {
                float targetDuck = voiceActive ? 0.50f : 1.0f; // -6 dB during speech
                float coeff = (targetDuck < duckEnv) ? attackCoeff : releaseCoeff;
                for (int i = 0; i < buf.length; i++) {
                    duckEnv = coeff * duckEnv + (1.0f - coeff) * targetDuck;
                    float white = rng.nextFloat() * 2f - 1f;
                    // Paul Kellet pink-noise approximation
                    b0 = 0.99765f * b0 + white * 0.0990460f;
                    b1 = 0.96300f * b1 + white * 0.2965164f;
                    b2 = 0.57000f * b2 + white * 1.0526913f;
                    float pink = (b0 + b1 + b2 + white * 0.1848f) * 0.12f;
                    if (mode == Mode.HEARTH && rng.nextFloat() < 0.0004f) {
                        pink += (rng.nextFloat() - 0.5f) * 0.35f; // gentle soft crackle
                    }
                    int sample = Math.round(pink * (volumeGain * baseAmp * duckEnv) * 32767f);
                    buf[i] = (short) Math.max(-32767, Math.min(32767, sample));
                }
                track.write(buf, 0, buf.length);
            }
        } catch (Throwable ignored) {
        } finally {
            if (track != null) {
                try {
                    track.stop();
                } catch (Throwable ignored) {
                }
                track.release();
            }
        }
    }
}
