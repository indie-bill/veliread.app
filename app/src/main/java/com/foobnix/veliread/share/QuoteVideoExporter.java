package com.foobnix.veliread.share;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic 1080x1920 vertical animated quote video exporter (H.264 + CC0 AAC MP4).
 *
 * <p>Uses offscreen {@link Bitmap} rendering + explicit YUV420 input buffers with deterministic
 * {@code ptsUs = frame * 1_000_000L / FPS} instead of {@code Surface.lockCanvas()}, completely
 * eliminating real-time-clock blank/dropped frames across Android phones and emulators.
 *
 * <p>Inherits the user's selected quote card palette, renders full content on frame 0,
 * animates gentle zoom + line fade + audio-reactive waveform, and finishes with a clean
 * V-Apex + localized slogan + {@code veliread.com} QR conversion endcard.
 */
public final class QuoteVideoExporter {

    public static final int VIDEO_WIDTH = 1080;
    public static final int VIDEO_HEIGHT = 1920;
    public static final int FPS = 24;
    public static final int DEFAULT_DURATION_SEC = 9;
    public static final String DOWNLOAD_URL =
            "https://play.google.com/store/apps/details?id=cc.omnishelf.reader&referrer=utm_source%3Dvideo%26utm_medium%3Dqr";
    public static final String FOOTER_SLOGAN_ZH = "无广告、免登录、无付费墙";
    public static final String FOOTER_SLOGAN_EN = "No ads, no sign-in, no paywall";

    /** Backward-compatible constant kept for existing unit tests / callers. */
    public static final String FOOTER_BADGE = FOOTER_SLOGAN_EN;

    private QuoteVideoExporter() {
    }

    public static final class ThemePalette {
        public final int bgTop;
        public final int bgBottom;
        public final int cardBg;
        public final int ink;
        public final int muted;
        public final int accent;
        public final int barBg;

        ThemePalette(int bgTop, int bgBottom, int cardBg, int ink, int muted, int accent, int barBg) {
            this.bgTop = bgTop;
            this.bgBottom = bgBottom;
            this.cardBg = cardBg;
            this.ink = ink;
            this.muted = muted;
            this.accent = accent;
            this.barBg = barBg;
        }
    }

    public static ThemePalette paletteForTemplate(int templateIndex) {
        switch (Math.abs(templateIndex) % 6) {
            case 1: // Cinnabar Print
                return new ThemePalette(0xFFC03F2E, 0xFF5D1810, 0xFFFAF6EE, 0xFF1D1B18, 0xFF6E675E, 0xFFB23A2B, 0xFFE6DFD2);
            case 2: // Midnight Ink
                return new ThemePalette(0xFF181C24, 0xFF0B0E13, 0xFF232833, 0xFFF2ECE1, 0xFFA9A295, 0xFFC8A25A, 0xFF343B49);
            case 3: // Warm Parchment
                return new ThemePalette(0xFFE7DAC0, 0xFFCBB691, 0xFFFCF8F0, 0xFF2A2118, 0xFF705E49, 0xFF9C4229, 0xFFE4D8C1);
            case 4: // Forest Cloth
                return new ThemePalette(0xFF253B2E, 0xFF122018, 0xFFF7F4EC, 0xFF1A221C, 0xFF5C6B5F, 0xFF2E6B47, 0xFFDFE5DB);
            case 5: // Deep Indigo
                return new ThemePalette(0xFF1F2A44, 0xFF111829, 0xFFFAF8F3, 0xFF1D2230, 0xFF636B7E, 0xFF3A528C, 0xFFE2E5EC);
            default: // Classic Cloth
                return new ThemePalette(0xFF2C2621, 0xFF15120F, 0xFFFAF6EE, 0xFF1D1B18, 0xFF6E675E, 0xFFB23A2B, 0xFFE6DFD2);
        }
    }

    public static File exportSilentQuoteVideo(
            File outFile,
            String quote,
            String bookTitle,
            String author,
            int durationSec) throws IOException {
        return exportQuoteVideoWithAmbientAudio(outFile, quote, bookTitle, author, durationSec, 1, false, null);
    }

    public static File exportQuoteVideoWithAmbientAudio(
            File outFile,
            String quote,
            String bookTitle,
            String author,
            int durationSec) throws IOException {
        return exportQuoteVideoWithAmbientAudio(outFile, quote, bookTitle, author, durationSec, 1, false, null);
    }

    public static File exportQuoteVideoWithAmbientAudio(
            File outFile,
            String quote,
            String bookTitle,
            String author,
            int durationSec,
            int templateIndex,
            boolean isZh,
            Bitmap appIcon) throws IOException {
        return exportQuoteVideoWithLocalizedText(
                outFile, quote, bookTitle, author, durationSec, templateIndex,
                isZh ? "摘自阅读时光" : "FROM YOUR READING",
                isZh ? FOOTER_SLOGAN_ZH : FOOTER_SLOGAN_EN,
                "Google Play",
                isZh,
                appIcon);
    }

    public static File exportQuoteVideoWithLocalizedText(
            File outFile,
            String quote,
            String bookTitle,
            String author,
            int durationSec,
            int templateIndex,
            String kickerText,
            String sloganText,
            String scanHintText,
            boolean useCjkBrackets,
            Bitmap appIcon) throws IOException {
        return exportQuoteVideoWithLocalizedText(
                outFile, quote, bookTitle, author, durationSec, templateIndex,
                kickerText, sloganText, scanHintText, useCjkBrackets, appIcon,
                null, 0);
    }

    /**
     * Mixes optional offline neural TTS mono PCM with the 44.1 kHz CC0 ambient piano bed.
     * Linearly resamples voice to 44,100 Hz if needed, adds 0.8s breathing padding on both ends,
     * clamps total duration to [6, 18] seconds, ducks background by -10 dB during active speech,
     * and soft-limits output to guarantee zero digital clipping.
     */
    public static byte[] mixVoiceWithAmbientPcm(short[] voiceMonoPcm, int voiceSampleRateHz, int[] outDurationSec) {
        final int targetSr = AmbientAudioSynthesizer.SAMPLE_RATE;
        if (voiceMonoPcm == null || voiceMonoPcm.length == 0 || voiceSampleRateHz <= 0) {
            int sec = 9;
            if (outDurationSec != null && outDurationSec.length > 0) outDurationSec[0] = sec;
            return AmbientAudioSynthesizer.synthesizeWarmAmbientPcm(sec);
        }

        // 1. Linear resample to 44,100 Hz if needed
        short[] v44 = linearResampleMono(voiceMonoPcm, voiceSampleRateHz, targetSr);
        // 2. Apply broadcast Stereo Warmth mastering (HAAS 0.7ms + -22dB early reflection + -16 LUFS + soft limit)
        short[] voiceStereo = com.foobnix.veliread.tts.VoiceMasteringDsp.masterToStereoWarmth(v44, targetSr);
        int voiceFrames = voiceStereo.length / 2;

        // 3. 0.8s breathing room before and after voice, total duration clamped to [6, 18] seconds
        int padFrames = Math.round(0.8f * targetSr);
        int rawTotalFrames = voiceFrames + padFrames * 2;
        int sec = Math.max(6, Math.min(18, (int) Math.ceil(rawTotalFrames / (double) targetSr)));
        if (outDurationSec != null && outDurationSec.length > 0) outDurationSec[0] = sec;

        byte[] bedBytes = AmbientAudioSynthesizer.synthesizeWarmAmbientPcm(sec);
        int totalFrames = sec * targetSr;
        int startFrame = Math.max(0, (totalFrames - voiceFrames) / 2);
        int endFrame = startFrame + voiceFrames;

        // 4. Auto-ducking envelope (-10 dB => x0.3162 during speech, attack 80ms / release 450ms)
        final float duckGain = 0.3162f;
        final float attackCoeff = 1f - (float) Math.exp(-1.0 / (0.080 * targetSr));
        final float releaseCoeff = 1f - (float) Math.exp(-1.0 / (0.450 * targetSr));
        float env = 1.0f;

        byte[] out = new byte[totalFrames * 4];
        for (int i = 0; i < totalFrames; i++) {
            boolean active = (i >= startFrame && i < endFrame);
            float target = active ? duckGain : 1.0f;
            float coeff = (target < env) ? attackCoeff : releaseCoeff;
            env += coeff * (target - env);

            int bIdx = i * 4;
            short bL = (short) ((bedBytes[bIdx] & 0xFF) | (bedBytes[bIdx + 1] << 8));
            short bR = (short) ((bedBytes[bIdx + 2] & 0xFF) | (bedBytes[bIdx + 3] << 8));

            float vL = 0f, vR = 0f;
            if (active) {
                int vi = (i - startFrame) * 2;
                vL = voiceStereo[vi] / 32768.0f;
                vR = voiceStereo[vi + 1] / 32768.0f;
            }

            float mixL = com.foobnix.veliread.tts.VoiceMasteringDsp.softLimit(vL + (bL / 32768.0f) * env);
            float mixR = com.foobnix.veliread.tts.VoiceMasteringDsp.softLimit(vR + (bR / 32768.0f) * env);

            short sL = (short) Math.max(-32767, Math.min(32767, Math.round(mixL * 32767.0f)));
            short sR = (short) Math.max(-32767, Math.min(32767, Math.round(mixR * 32767.0f)));
            out[bIdx] = (byte) (sL & 0xFF);
            out[bIdx + 1] = (byte) ((sL >> 8) & 0xFF);
            out[bIdx + 2] = (byte) (sR & 0xFF);
            out[bIdx + 3] = (byte) ((sR >> 8) & 0xFF);
        }
        return out;
    }

    /** Linear resampler for mono 16-bit PCM. */
    public static short[] linearResampleMono(short[] src, int srcRate, int dstRate) {
        if (src == null || src.length == 0 || srcRate <= 0 || dstRate <= 0 || srcRate == dstRate) {
            return src == null ? new short[0] : src;
        }
        double ratio = srcRate / (double) dstRate;
        int dstLen = Math.max(1, (int) Math.round(src.length / ratio));
        short[] dst = new short[dstLen];
        for (int i = 0; i < dstLen; i++) {
            double pos = i * ratio;
            int idx0 = (int) pos;
            int idx1 = Math.min(src.length - 1, idx0 + 1);
            double frac = pos - idx0;
            double v = src[idx0] * (1.0 - frac) + src[idx1] * frac;
            dst[i] = (short) Math.max(-32767, Math.min(32767, Math.round(v)));
        }
        return dst;
    }

    public static File exportQuoteVideoWithLocalizedText(
            File outFile,
            String quote,
            String bookTitle,
            String author,
            int durationSec,
            int templateIndex,
            String kickerText,
            String sloganText,
            String scanHintText,
            boolean useCjkBrackets,
            Bitmap appIcon,
            short[] voiceMonoPcm,
            int voiceSampleRateHz) throws IOException {
        int sec;
        byte[] pcm;
        if (voiceMonoPcm != null && voiceMonoPcm.length > 0 && voiceSampleRateHz > 0) {
            int[] durOut = new int[1];
            pcm = mixVoiceWithAmbientPcm(voiceMonoPcm, voiceSampleRateHz, durOut);
            sec = durOut[0];
        } else {
            sec = Math.max(6, Math.min(18, durationSec <= 0 ? DEFAULT_DURATION_SEC : durationSec));
            pcm = AmbientAudioSynthesizer.synthesizeWarmAmbientPcm(sec);
        }
        int totalFrames = sec * FPS;
        float[] rmsEnvelope = computeRmsEnvelope(pcm, totalFrames);

        CodecChoice colorChoice = selectAvcColorFormat();
        int colorFormat = colorChoice.colorFormat;
        boolean isSemiPlanar = colorChoice.isSemiPlanar;

        MediaFormat vFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, VIDEO_WIDTH, VIDEO_HEIGHT);
        vFormat.setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat);
        vFormat.setInteger(MediaFormat.KEY_BIT_RATE, 3_600_000);
        vFormat.setInteger(MediaFormat.KEY_FRAME_RATE, FPS);
        vFormat.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1);

        MediaFormat aFormat = MediaFormat.createAudioFormat(
                MediaFormat.MIMETYPE_AUDIO_AAC,
                AmbientAudioSynthesizer.SAMPLE_RATE,
                AmbientAudioSynthesizer.CHANNELS);
        aFormat.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
        aFormat.setInteger(MediaFormat.KEY_BIT_RATE, 128_000);
        aFormat.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384);

        MediaCodec vEnc = createVideoEncoder(colorChoice);
        MediaCodec aEnc = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
        MediaMuxer muxer = new MediaMuxer(outFile.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);

        Bitmap frameBmp = Bitmap.createBitmap(VIDEO_WIDTH, VIDEO_HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(frameBmp);
        int[] argb = new int[VIDEO_WIDTH * VIDEO_HEIGHT];
        Bitmap qrBmp = createQrBitmap(DOWNLOAD_URL, 176);
        ThemePalette palette = paletteForTemplate(templateIndex);

        int vTrack = -1, aTrack = -1;
        boolean muxerStarted = false;
        List<PendingSample> pendingVideo = new ArrayList<>();
        List<PendingSample> pendingAudio = new ArrayList<>();

        try {
            vEnc.configure(vFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            vEnc.start();
            aEnc.configure(aFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            aEnc.start();

            int stride = VIDEO_WIDTH;
            int sliceHeight = VIDEO_HEIGHT;
            try {
                MediaFormat inFmt = vEnc.getInputFormat();
                if (inFmt != null) {
                    if (inFmt.containsKey(MediaFormat.KEY_STRIDE)) {
                        stride = Math.max(VIDEO_WIDTH, inFmt.getInteger(MediaFormat.KEY_STRIDE));
                    }
                    if (inFmt.containsKey(MediaFormat.KEY_SLICE_HEIGHT)) {
                        sliceHeight = Math.max(VIDEO_HEIGHT, inFmt.getInteger(MediaFormat.KEY_SLICE_HEIGHT));
                    }
                }
            } catch (Throwable ignored) {
            }
            byte[] yuv = new byte[stride * sliceHeight * 3 / 2];

            MediaCodec.BufferInfo vInfo = new MediaCodec.BufferInfo();
            MediaCodec.BufferInfo aInfo = new MediaCodec.BufferInfo();

            int pcmOffset = 0;
            int frame = 0;
            boolean videoEosSent = false, videoDone = false;
            boolean audioEosSent = false, audioDone = false;
            long bytesPerSec = AmbientAudioSynthesizer.SAMPLE_RATE * AmbientAudioSynthesizer.CHANNELS * 2L;

            while (!videoDone || !audioDone) {
                // Feed deterministic video frames with explicit presentation timestamp
                if (!videoEosSent) {
                    int inIdx = vEnc.dequeueInputBuffer(5000);
                    if (inIdx >= 0) {
                        ByteBuffer inBuf = vEnc.getInputBuffer(inIdx);
                        if (inBuf != null) {
                            if (frame < totalFrames) {
                                float p = (float) frame / (float) Math.max(1, totalFrames - 1);
                                float rms = frame < rmsEnvelope.length ? rmsEnvelope[frame] : 0.4f;
                                drawQuoteFrameLocalized(canvas, quote, bookTitle, author, p, rms, palette,
                                        kickerText, sloganText, scanHintText, useCjkBrackets, appIcon, qrBmp);
                                frameBmp.getPixels(argb, 0, VIDEO_WIDTH, 0, 0, VIDEO_WIDTH, VIDEO_HEIGHT);
                                argbToYuv420Aligned(argb, yuv, VIDEO_WIDTH, VIDEO_HEIGHT, stride, sliceHeight, isSemiPlanar);
                                inBuf.clear();
                                int copyLen = Math.min(inBuf.remaining(), yuv.length);
                                inBuf.put(yuv, 0, copyLen);
                                long ptsUs = (frame * 1_000_000L) / FPS;
                                vEnc.queueInputBuffer(inIdx, 0, copyLen, ptsUs, 0);
                                frame++;
                            } else {
                                long eosPts = (totalFrames * 1_000_000L) / FPS;
                                vEnc.queueInputBuffer(inIdx, 0, 0, eosPts, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                                videoEosSent = true;
                            }
                        }
                    }
                }

                // Feed PCM into AAC encoder
                if (!audioEosSent) {
                    int inIdx = aEnc.dequeueInputBuffer(2000);
                    if (inIdx >= 0) {
                        ByteBuffer inBuf = aEnc.getInputBuffer(inIdx);
                        if (inBuf != null) {
                            inBuf.clear();
                            long ptsUs = (pcmOffset * 1_000_000L) / bytesPerSec;
                            if (pcmOffset >= pcm.length) {
                                aEnc.queueInputBuffer(inIdx, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                                audioEosSent = true;
                            } else {
                                int n = Math.min(inBuf.remaining(), pcm.length - pcmOffset);
                                inBuf.put(pcm, pcmOffset, n);
                                aEnc.queueInputBuffer(inIdx, 0, n, ptsUs, 0);
                                pcmOffset += n;
                            }
                        }
                    }
                }

                // Drain video
                while (!videoDone) {
                    int outIdx = vEnc.dequeueOutputBuffer(vInfo, 0);
                    if (outIdx == MediaCodec.INFO_TRY_AGAIN_LATER) break;
                    if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (vTrack < 0) vTrack = muxer.addTrack(vEnc.getOutputFormat());
                        if (vTrack >= 0 && aTrack >= 0 && !muxerStarted) {
                            muxer.start();
                            muxerStarted = true;
                            flushPendingSamples(muxer, vTrack, pendingVideo);
                            flushPendingSamples(muxer, aTrack, pendingAudio);
                        }
                    } else if (outIdx >= 0) {
                        ByteBuffer outBuf = vEnc.getOutputBuffer(outIdx);
                        if (outBuf != null && (vInfo.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0
                                && vInfo.size > 0) {
                            outBuf.position(vInfo.offset);
                            outBuf.limit(vInfo.offset + vInfo.size);
                            if (muxerStarted) {
                                muxer.writeSampleData(vTrack, outBuf, vInfo);
                            } else {
                                bufferPendingSample(pendingVideo, outBuf, vInfo);
                            }
                        }
                        vEnc.releaseOutputBuffer(outIdx, false);
                        if ((vInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            videoDone = true;
                            break;
                        }
                    }
                }

                // Drain audio
                while (!audioDone) {
                    int outIdx = aEnc.dequeueOutputBuffer(aInfo, 0);
                    if (outIdx == MediaCodec.INFO_TRY_AGAIN_LATER) break;
                    if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (aTrack < 0) aTrack = muxer.addTrack(aEnc.getOutputFormat());
                        if (vTrack >= 0 && aTrack >= 0 && !muxerStarted) {
                            muxer.start();
                            muxerStarted = true;
                            flushPendingSamples(muxer, vTrack, pendingVideo);
                            flushPendingSamples(muxer, aTrack, pendingAudio);
                        }
                    } else if (outIdx >= 0) {
                        ByteBuffer outBuf = aEnc.getOutputBuffer(outIdx);
                        if (outBuf != null && (aInfo.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0
                                && aInfo.size > 0) {
                            outBuf.position(aInfo.offset);
                            outBuf.limit(aInfo.offset + aInfo.size);
                            if (muxerStarted) {
                                muxer.writeSampleData(aTrack, outBuf, aInfo);
                            } else {
                                bufferPendingSample(pendingAudio, outBuf, aInfo);
                            }
                        }
                        aEnc.releaseOutputBuffer(outIdx, false);
                        if ((aInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            audioDone = true;
                            break;
                        }
                    }
                }
            }
        } finally {
            frameBmp.recycle();
            if (qrBmp != null) qrBmp.recycle();
            try { vEnc.stop(); } catch (Exception ignored) {}
            vEnc.release();
            try { aEnc.stop(); } catch (Exception ignored) {}
            aEnc.release();
            try { if (muxerStarted) muxer.stop(); } catch (Exception ignored) {}
            muxer.release();
        }
        return outFile;
    }

    public static final class CodecChoice {
        public final String codecName;
        public final int colorFormat;
        public final boolean isSemiPlanar;

        public CodecChoice(String codecName, int colorFormat, boolean isSemiPlanar) {
            this.codecName = codecName;
            this.colorFormat = colorFormat;
            this.isSemiPlanar = isSemiPlanar;
        }
    }

    public static final class PendingSample {
        public final byte[] data;
        public final MediaCodec.BufferInfo info;

        PendingSample(byte[] data, int size, long ptsUs, int flags) {
            this.data = data;
            this.info = new MediaCodec.BufferInfo();
            this.info.set(0, size, ptsUs, flags);
        }
    }

    private static void bufferPendingSample(List<PendingSample> queue, ByteBuffer src, MediaCodec.BufferInfo srcInfo) {
        byte[] copy = new byte[srcInfo.size];
        src.get(copy, 0, srcInfo.size);
        queue.add(new PendingSample(copy, srcInfo.size, srcInfo.presentationTimeUs, srcInfo.flags));
    }

    private static void flushPendingSamples(MediaMuxer muxer, int track, List<PendingSample> queue) {
        if (queue.isEmpty()) return;
        for (PendingSample sample : queue) {
            ByteBuffer bb = ByteBuffer.wrap(sample.data, 0, sample.info.size);
            muxer.writeSampleData(track, bb, sample.info);
        }
        queue.clear();
    }

    private static MediaCodec createVideoEncoder(CodecChoice choice) throws IOException {
        if (choice.codecName != null && !choice.codecName.isEmpty()) {
            try {
                return MediaCodec.createByCodecName(choice.codecName);
            } catch (Throwable ignored) {
            }
        }
        return MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC);
    }

    private static CodecChoice selectAvcColorFormat() {
        try {
            MediaCodecList list = new MediaCodecList(MediaCodecList.REGULAR_CODECS);
            for (MediaCodecInfo info : list.getCodecInfos()) {
                if (!info.isEncoder()) continue;
                for (String t : info.getSupportedTypes()) {
                    if (!MediaFormat.MIMETYPE_VIDEO_AVC.equalsIgnoreCase(t)) continue;
                    MediaCodecInfo.CodecCapabilities caps = info.getCapabilitiesForType(t);
                    boolean hasSemi = false, hasPlanar = false;
                    for (int cf : caps.colorFormats) {
                        if (cf == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar) hasSemi = true;
                        if (cf == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar) hasPlanar = true;
                    }
                    if (hasSemi) {
                        return new CodecChoice(info.getName(), MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar, true);
                    }
                    if (hasPlanar) {
                        return new CodecChoice(info.getName(), MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar, false);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return new CodecChoice(null, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar, true);
    }

    /** Fast deterministic ARGB_8888 to I420 or NV12 conversion (BT.601 limited range). */
    public static void argbToYuv420(int[] argb, byte[] yuv, int width, int height, boolean semiPlanar) {
        argbToYuv420Aligned(argb, yuv, width, height, width, height, semiPlanar);
    }

    /** Stride/slice-height aware ARGB_8888 to I420 or NV12 conversion. */
    public static void argbToYuv420Aligned(int[] argb, byte[] yuv, int width, int height,
                                           int stride, int sliceHeight, boolean semiPlanar) {
        int s = Math.max(width, stride);
        int sh = Math.max(height, sliceHeight);
        int yPlaneSize = s * sh;
        int uvStride = semiPlanar ? s : (s / 2);
        int uvPlaneHeight = sh / 2;
        int idx = 0;
        for (int j = 0; j < height; j++) {
            int yRow = j * s;
            int uvRow = (j >> 1) * uvStride;
            for (int i = 0; i < width; i++) {
                int c = argb[idx++];
                int r = (c >> 16) & 0xFF;
                int g = (c >> 8) & 0xFF;
                int b = c & 0xFF;

                int y = ((66 * r + 129 * g + 25 * b + 128) >> 8) + 16;
                yuv[yRow + i] = (byte) (y < 0 ? 0 : (y > 255 ? 255 : y));

                if ((j & 1) == 0 && (i & 1) == 0) {
                    int u = ((-38 * r - 74 * g + 112 * b + 128) >> 8) + 128;
                    int v = ((112 * r - 94 * g - 18 * b + 128) >> 8) + 128;
                    byte ub = (byte) (u < 0 ? 0 : (u > 255 ? 255 : u));
                    byte vb = (byte) (v < 0 ? 0 : (v > 255 ? 255 : v));
                    if (semiPlanar) {
                        int uvPos = yPlaneSize + uvRow + i;
                        if (uvPos + 1 < yuv.length) {
                            yuv[uvPos] = ub;
                            yuv[uvPos + 1] = vb;
                        }
                    } else {
                        int uPos = yPlaneSize + uvRow + (i >> 1);
                        int vPos = yPlaneSize + (uvStride * uvPlaneHeight) + uvRow + (i >> 1);
                        if (vPos < yuv.length) {
                            yuv[uPos] = ub;
                            yuv[vPos] = vb;
                        }
                    }
                }
            }
        }
    }

    private static Bitmap createQrBitmap(String url, int sizePx) {
        try {
            java.util.Map<com.google.zxing.EncodeHintType, Object> hints = new java.util.EnumMap<>(com.google.zxing.EncodeHintType.class);
            // Positive polarity only: pure black modules on soft cream (#F6F1E7) rounded base with compact MARGIN=2
            hints.put(com.google.zxing.EncodeHintType.MARGIN, 2);
            hints.put(com.google.zxing.EncodeHintType.ERROR_CORRECTION, com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M);
            BitMatrix matrix = new QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, sizePx, sizePx, hints);
            Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
            Canvas qrCanvas = new Canvas(bmp);
            Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
            bg.setColor(0xFFF6F1E7);
            qrCanvas.drawRoundRect(new RectF(0, 0, sizePx, sizePx), 10f, 10f, bg);
            Paint mod = new Paint(0);
            mod.setColor(0xFF000000);
            int mw = matrix.getWidth();
            int mh = matrix.getHeight();
            for (int row = 0; row < mh; row++) {
                int y0 = (row * sizePx) / mh;
                int y1 = ((row + 1) * sizePx) / mh;
                for (int col = 0; col < mw; col++) {
                    if (matrix.get(col, row)) {
                        int x0 = (col * sizePx) / mw;
                        int x1 = ((col + 1) * sizePx) / mw;
                        qrCanvas.drawRect(x0, y0, x1, y1, mod);
                    }
                }
            }
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Copies a rendered MP4 into the public system gallery under Movies/VeliRead/.
     */
    public static Uri saveVideoToGallery(Context context, File mp4File, String displayName) {
        if (context == null || mp4File == null || !mp4File.isFile()) return null;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver cr = context.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Video.Media.DISPLAY_NAME, displayName);
                cv.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
                cv.put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/VeliRead");
                cv.put(MediaStore.Video.Media.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return null;
                try {
                    try (FileInputStream in = new FileInputStream(mp4File);
                         OutputStream out = cr.openOutputStream(uri)) {
                        if (out == null) {
                            cr.delete(uri, null, null);
                            return null;
                        }
                        byte[] buf = new byte[16 * 1024];
                        int n;
                        while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                        out.flush();
                    }
                    cv.clear();
                    cv.put(MediaStore.Video.Media.IS_PENDING, 0);
                    cr.update(uri, cv, null, null);
                    return uri;
                } catch (Throwable writeErr) {
                    try {
                        cr.delete(uri, null, null);
                    } catch (Throwable ignored) {
                    }
                    return null;
                }
            } else {
                File pubDir = new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_MOVIES), "VeliRead");
                //noinspection ResultOfMethodCallIgnored
                pubDir.mkdirs();
                File dst = new File(pubDir, displayName);
                try (FileInputStream in = new FileInputStream(mp4File);
                     OutputStream out = new java.io.FileOutputStream(dst)) {
                    byte[] buf = new byte[16 * 1024];
                    int n;
                    while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                }
                MediaScannerConnection.scanFile(context, new String[]{dst.getAbsolutePath()},
                        new String[]{"video/mp4"}, null);
                return Uri.fromFile(dst);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Computes normalized per-frame RMS energy envelope directly from 16-bit stereo PCM. */
    public static float[] computeRmsEnvelope(byte[] pcm, int totalFrames) {
        float[] env = new float[Math.max(1, totalFrames)];
        if (pcm == null || pcm.length < 4) return env;
        int totalSamples = pcm.length / 2;
        int samplesPerFrame = Math.max(1, totalSamples / env.length);
        float maxRms = 0.0001f;
        for (int f = 0; f < env.length; f++) {
            int start = f * samplesPerFrame;
            int end = Math.min(totalSamples, start + samplesPerFrame);
            double sumSq = 0.0;
            int count = 0;
            for (int i = start; i < end; i += 2) {
                int byteIdx = i * 2;
                short s = (short) ((pcm[byteIdx] & 0xFF) | (pcm[byteIdx + 1] << 8));
                double v = s / 32768.0;
                sumSq += v * v;
                count++;
            }
            float rms = count > 0 ? (float) Math.sqrt(sumSq / count) : 0f;
            env[f] = rms;
            if (rms > maxRms) maxRms = rms;
        }
        for (int f = 0; f < env.length; f++) {
            env[f] = Math.max(0.18f, Math.min(1.0f, env[f] / maxRms));
        }
        return env;
    }

    /**
     * Backward-compatible frame renderer delegating to golden-ratio localized renderer.
     */
    public static void drawQuoteFrame(
            Canvas c,
            String quote,
            String bookTitle,
            String author,
            float p,
            ThemePalette palette,
            boolean isZh,
            Bitmap appIcon,
            Bitmap qrBmp) {
        drawQuoteFrameLocalized(c, quote, bookTitle, author, p, 0.65f, palette,
                isZh ? "摘自阅读时光" : "FROM YOUR READING",
                isZh ? FOOTER_SLOGAN_ZH : FOOTER_SLOGAN_EN,
                isZh ? "扫码获取 VeliRead" : "Scan to get VeliRead",
                isZh, appIcon, qrBmp);
    }

    /**
     * Gallery-grade vertical quote frame with golden-ratio (0.382) optical centering,
     * subtle cotton fibers & vignette, RMS audio-reactive waveform, and conversion footer.
     */
    public static void drawQuoteFrameLocalized(
            Canvas c,
            String quote,
            String bookTitle,
            String author,
            float p,
            float audioRms,
            ThemePalette palette,
            String kickerText,
            String sloganText,
            String scanHintText,
            boolean useCjkBrackets,
            Bitmap appIcon,
            Bitmap qrBmp) {
        // 1. Rich gradient backdrop + soft radial vignette
        Paint bg = new Paint();
        bg.setShader(new LinearGradient(0, 0, VIDEO_WIDTH, VIDEO_HEIGHT,
                palette.bgTop, palette.bgBottom, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, VIDEO_WIDTH, VIDEO_HEIGHT, bg);

        Paint vignette = new Paint();
        vignette.setShader(new android.graphics.RadialGradient(
                VIDEO_WIDTH / 2f, VIDEO_HEIGHT * 0.44f, 1180f,
                0x00000000, 0x42000000, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, VIDEO_WIDTH, VIDEO_HEIGHT, vignette);

        // Gentle cinematic push-in (1.00x -> 1.03x)
        float zoom = 1.0f + 0.03f * p;
        c.save();
        c.scale(zoom, zoom, VIDEO_WIDTH / 2f, 880f);

        // 2. Drop shadow + paper card + hairline inner museum frame
        Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadow.setColor(0x3A000000);
        c.drawRoundRect(84, 244, VIDEO_WIDTH - 84, 1482, 48, 48, shadow);

        Paint card = new Paint(Paint.ANTI_ALIAS_FLAG);
        card.setColor(palette.cardBg);
        c.drawRoundRect(76, 228, VIDEO_WIDTH - 76, 1466, 48, 48, card);

        // Procedural cotton paper fiber lines (ultra subtle)
        Paint fiber = new Paint(Paint.ANTI_ALIAS_FLAG);
        fiber.setColor(0x09000000);
        fiber.setStrokeWidth(1.5f);
        for (int y = 264; y < 1440; y += 54) {
            c.drawLine(104, y, VIDEO_WIDTH - 104, y + ((y % 108 == 0) ? 5 : -4), fiber);
        }

        // Hairline editorial border
        Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(2f);
        border.setColor(palette.accent);
        border.setAlpha(48);
        c.drawRoundRect(108, 260, VIDEO_WIDTH - 108, 1434, 34, 34, border);

        // Accent bar & localized kicker
        Paint rule = new Paint(Paint.ANTI_ALIAS_FLAG);
        rule.setColor(palette.accent);
        rule.setAlpha(220);
        c.drawRoundRect(148, 314, 260, 323, 5, 5, rule);

        Paint kicker = new Paint(Paint.ANTI_ALIAS_FLAG);
        kicker.setColor(palette.accent);
        kicker.setTextSize(29f);
        kicker.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        c.drawText(kickerText == null ? "FROM YOUR READING" : kickerText, 148, 378, kicker);

        // 3. Golden-ratio (0.382) optical centering & dynamic font sizing
        String cleanQuote = quote == null ? "" : quote.trim();
        int len = cleanQuote.length();
        float fontSize = len <= 22 ? 68f : (len <= 48 ? 58f : (len <= 95 ? 48f : 40f));
        String displayQuote = useCjkBrackets ? ("“" + cleanQuote + "”") : ("\u201C" + cleanQuote + "\u201D");

        TextPaint qPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        qPaint.setColor(palette.ink);
        float textAlpha = 0.94f + 0.06f * Math.min(1f, p / 0.16f);
        qPaint.setAlpha((int) (255 * textAlpha));
        qPaint.setTextSize(fontSize);
        qPaint.setTypeface(Typeface.SERIF);

        StaticLayout layout = StaticLayout.Builder.obtain(
                        displayQuote, 0, displayQuote.length(), qPaint, VIDEO_WIDTH - 296)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(20f, 1.24f)
                .build();
        float boxTop = 420f;
        float boxBottom = 1190f;
        float freeSpace = Math.max(0f, (boxBottom - boxTop) - layout.getHeight());
        // 0.382 optical gravity center above mathematical middle!
        float quoteY = boxTop + freeSpace * 0.382f;
        c.save();
        c.translate(148, quoteY);
        layout.draw(c);
        c.restore();

        // 4. Deduplicated book byline
        String t = bookTitle == null ? "" : bookTitle.trim();
        String a = author == null ? "" : author.trim();
        String byline;
        if (!t.isEmpty() && !a.isEmpty() && !t.toLowerCase().contains(a.toLowerCase())) {
            byline = useCjkBrackets ? ("《" + t + "》 · " + a) : (t + " · " + a);
        } else if (!t.isEmpty()) {
            byline = useCjkBrackets ? ("《" + t + "》") : t;
        } else {
            byline = a;
        }
        if (!byline.isEmpty()) {
            TextPaint meta = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            meta.setColor(palette.muted);
            meta.setTextSize(32f);
            float maxBylineWidth = VIDEO_WIDTH - 296f;
            String clipped = TextUtils.ellipsize("— " + byline, meta, maxBylineWidth, TextUtils.TruncateAt.END).toString();
            c.drawText(clipped, 148, 1272, meta);
        }

        // 5. Real RMS audio-reactive waveform bars + smooth progress bar
        Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        wavePaint.setColor(palette.accent);
        wavePaint.setAlpha(205);
        int barCount = 20;
        float waveLeft = 148f;
        float waveCenterY = 1344f;
        float amp = Math.max(0.28f, Math.min(1.0f, audioRms));
        for (int i = 0; i < barCount; i++) {
            double shape = 0.55 + 0.45 * Math.sin(p * Math.PI * 10.0 + i * 0.62);
            float h = 10f + (float) (amp * shape * 34.0);
            float bx = waveLeft + i * 24f;
            c.drawRoundRect(bx, waveCenterY - h / 2f, bx + 10f, waveCenterY + h / 2f, 5, 5, wavePaint);
        }

        Paint barBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        barBg.setColor(palette.barBg);
        c.drawRoundRect(148, 1394, VIDEO_WIDTH - 148, 1406, 6, 6, barBg);
        Paint barFg = new Paint(Paint.ANTI_ALIAS_FLAG);
        barFg.setColor(palette.accent);
        float barW = Math.max(24f, (VIDEO_WIDTH - 296) * p);
        c.drawRoundRect(148, 1394, 148 + barW, 1406, 6, 6, barFg);

        c.restore(); // end zoom

        // 6. Localized conversion footer strictly centered in [1490, 1840] (zoneH = 350px)
        float endBoost = p >= 0.72f ? Math.min(1f, (p - 0.72f) / 0.16f) : 0f;
        float footerAlpha = 0.92f + 0.08f * endBoost;
        float zoneTop = 1490f;
        float zoneBottom = 1840f;
        float zoneH = zoneBottom - zoneTop; // 350px
        int qrSz = 176;
        int qrLeft = VIDEO_WIDTH - 80 - qrSz;
        float qrLabelGap = 22f;
        float qrLabelH = 23f;
        float rightGroupH = qrSz + qrLabelGap + qrLabelH;
        float qrTop = zoneTop + (zoneH - rightGroupH) / 2f;

        TextPaint copyP = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        copyP.setColor(0xFFF5EFE4);
        copyP.setAlpha((int) (255 * footerAlpha));
        copyP.setTextSize(26f);
        String fullCopy = stripBrandPrefix(sloganText == null ? FOOTER_SLOGAN_EN : sloganText);
        int copyMaxW = qrLeft - 80 - 44;
        StaticLayout copyLayout = StaticLayout.Builder.obtain(
                        fullCopy, 0, fullCopy.length(), copyP, Math.max(200, copyMaxW))
                .setLineSpacing(8f, 1.18f)
                .setMaxLines(4)
                .build();

        float leftBrandRowH = 90f;
        float leftGap = 20f;
        float leftGroupH = leftBrandRowH + leftGap + copyLayout.getHeight();
        float leftTop = zoneTop + (zoneH - leftGroupH) / 2f;

        if (appIcon != null && !appIcon.isRecycled()) {
            RectF dst = new RectF(80, leftTop, 170, leftTop + 90);
            Paint icP = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            icP.setAlpha((int) (255 * footerAlpha));
            c.drawBitmap(appIcon, null, dst, icP);
        }

        Paint slogan = new Paint(Paint.ANTI_ALIAS_FLAG);
        slogan.setColor(Color.WHITE);
        slogan.setAlpha((int) (255 * footerAlpha));
        slogan.setTextSize(42f);
        slogan.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        c.drawText("VeliRead", 190, leftTop + 60f, slogan);

        c.save();
        c.translate(80, leftTop + leftBrandRowH + leftGap);
        copyLayout.draw(c);
        c.restore();

        if (qrBmp != null && !qrBmp.isRecycled()) {
            Paint qp = new Paint(0);
            c.drawBitmap(qrBmp, null, new RectF(qrLeft, qrTop, qrLeft + qrSz, qrTop + qrSz), qp);

            Paint gp = new Paint(Paint.ANTI_ALIAS_FLAG);
            gp.setColor(0xFFFAF6EE);
            gp.setTextSize(23f);
            gp.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            gp.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fm = gp.getFontMetrics();
            float gpBaseline = qrTop + qrSz + qrLabelGap - fm.ascent;
            c.drawText("Google Play", qrLeft + qrSz / 2f, gpBaseline, gp);
        }
    }

    private static String stripBrandPrefix(String s) {
        if (s == null) return "";
        String t = s.trim();
        if (t.startsWith("VeliRead：") || t.startsWith("VeliRead:")) {
            return t.substring("VeliRead:".length()).trim();
        }
        if (t.toLowerCase().startsWith("veliread ")) {
            return t.substring(9).trim();
        }
        return t;
    }
}
