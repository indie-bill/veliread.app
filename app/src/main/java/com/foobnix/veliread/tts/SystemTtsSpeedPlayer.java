package com.foobnix.veliread.tts;

import android.content.Context;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import com.foobnix.android.utils.LOG;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Pure native Android system TextToSpeech controller with single-point speed calibration.
 *
 * Design guarantees (zero noise, zero clicks, zero double-stretching):
 * - NEVER writes temp WAV files or runs MediaPlayer.setPlaybackParams() WSOLA stretching.
 * - Single-call {@link #calibrateSpeed(float)} mapping (0.5x->0.60f .. 3.0x->3.15f).
 * - Seamless native queue via QUEUE_FLUSH (first sentence) + QUEUE_ADD (remaining sentences).
 */
public final class SystemTtsSpeedPlayer {

    private static final String TAG = "VeliRead-SysTTS";
    private final AtomicInteger generation = new AtomicInteger(0);
    private volatile boolean stopped = true;

    public interface SentenceListener {
        void onSentenceStarted(int index, String text);
        void onFinished();
    }

    /**
     * Single-source-of-truth native speech rate calibration for Android system TTS.
     * User 0.5x -> 0.60f, 1.0x -> 1.15f, 1.5x -> 1.68f, 2.0x -> 2.20f, 2.5x -> 2.68f, 3.0x -> 3.15f.
     */
    public static float calibrateSpeed(float requested) {
        float r = Math.max(0.5f, Math.min(3.0f, requested));
        final float[] xs = {0.5f, 1.0f, 1.5f, 2.0f, 2.5f, 3.0f};
        final float[] ys = {0.60f, 1.15f, 1.68f, 2.20f, 2.68f, 3.15f};
        for (int i = 0; i < xs.length - 1; i++) {
            if (r >= xs[i] && r <= xs[i + 1]) {
                float t = (r - xs[i]) / (xs[i + 1] - xs[i]);
                return ys[i] + t * (ys[i + 1] - ys[i]);
            }
        }
        return ys[ys.length - 1];
    }

    public void stop() {
        stopped = true;
        generation.incrementAndGet();
    }

    public boolean isPlaying() {
        return !stopped;
    }

    /**
     * Queues segments directly into the native Android TextToSpeech queue for zero-gap,
     * zero-artifact continuous playback.
     */
    public void startQueue(final Context context,
                           final TextToSpeech engine,
                           final List<TtsSentenceSplitter.Segment> segments,
                           final int startIndex,
                           final float requestedSpeed,
                           final float volume,
                           final SentenceListener listener) {
        stop();
        if (engine == null || segments == null || segments.isEmpty()) {
            if (listener != null) listener.onFinished();
            return;
        }
        final float rate = calibrateSpeed(requestedSpeed);
        final int myGen = generation.get();
        stopped = false;
        try {
            engine.setSpeechRate(rate);
            final int start = Math.max(0, startIndex);
            final int lastIdx = segments.size() - 1;
            final String prefix = "vr_q_" + myGen + "_";
            final String doneId = prefix + "done";
            engine.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override
                public void onStart(String id) {
                    if (stopped || generation.get() != myGen || id == null || !id.startsWith(prefix)) return;
                    String suffix = id.substring(prefix.length());
                    if ("done".equals(suffix)) return;
                    try {
                        int idx = Integer.parseInt(suffix);
                        if (idx >= 0 && idx < segments.size() && listener != null) {
                            listener.onSentenceStarted(idx, segments.get(idx).text);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }

                @Override
                public void onDone(String id) {
                    if (stopped || generation.get() != myGen) return;
                    if (doneId.equals(id)) {
                        stopped = true;
                        if (listener != null) listener.onFinished();
                    }
                }

                @Override
                public void onError(String id) {
                    if (stopped || generation.get() != myGen) return;
                    if (doneId.equals(id)) {
                        stopped = true;
                        if (listener != null) listener.onFinished();
                    }
                }
            });
            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, Math.max(0f, Math.min(1f, volume)));
            boolean first = true;
            for (int i = start; i <= lastIdx; i++) {
                TtsSentenceSplitter.Segment seg = segments.get(i);
                if (seg == null || seg.text == null || seg.text.trim().isEmpty()) continue;
                int mode = first ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD;
                String uttId = (i == lastIdx) ? doneId : (prefix + i);
                engine.speak(seg.text.trim(), mode, params, uttId);
                first = false;
            }
            if (first) {
                stopped = true;
                if (listener != null) listener.onFinished();
            }
        } catch (Throwable t) {
            LOG.e(t, TAG + " startQueue failed");
            stopped = true;
            if (listener != null) listener.onFinished();
        }
    }

    /**
     * Speaks a single sentence directly via native TextToSpeech with calibrated speech rate.
     */
    public void speak(final Context context,
                      final TextToSpeech engine,
                      final String text,
                      final float requestedSpeed,
                      final float volume,
                      final Runnable onDone,
                      final Runnable onError) {
        stop();
        if (engine == null || text == null || text.trim().isEmpty()) {
            if (onError != null) onError.run();
            return;
        }
        final float rate = calibrateSpeed(requestedSpeed);
        final int myGen = generation.get();
        stopped = false;
        final String uttId = "vr_dir_" + myGen + "_" + System.nanoTime();
        try {
            engine.setSpeechRate(rate);
            engine.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) {}
                @Override public void onDone(String id) {
                    if (!uttId.equals(id)) return;
                    if (!stopped && generation.get() == myGen) {
                        stopped = true;
                        if (onDone != null) onDone.run();
                    }
                }
                @Override public void onError(String id) {
                    if (!uttId.equals(id)) return;
                    if (!stopped && generation.get() == myGen) {
                        stopped = true;
                        if (onError != null) onError.run();
                    }
                }
            });
            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, Math.max(0f, Math.min(1f, volume)));
            engine.speak(text.trim(), TextToSpeech.QUEUE_FLUSH, params, uttId);
        } catch (Throwable t) {
            LOG.e(t, TAG + " speak failed");
            stopped = true;
            if (onError != null) onError.run();
        }
    }
}
