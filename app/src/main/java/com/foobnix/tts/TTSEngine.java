package com.foobnix.tts;

import android.annotation.TargetApi;
import android.content.Context;
import android.icu.util.ULocale;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.media.MediaPlayer.OnCompletionListener;
import android.provider.Settings;
import android.os.Build;
import android.speech.tts.TextToSpeech;
import android.speech.tts.TextToSpeech.EngineInfo;
import android.speech.tts.TextToSpeech.OnInitListener;
import android.speech.tts.TextToSpeech.OnUtteranceCompletedListener;
import android.support.v4.media.session.MediaSessionCompat;
import android.widget.Toast;

import com.foobnix.android.utils.IO;
import com.foobnix.android.utils.LOG;
import com.foobnix.android.utils.MyMath;
import com.foobnix.android.utils.ResultResponse;
import com.foobnix.android.utils.TxtUtils;
import com.foobnix.android.utils.Vibro;
import com.foobnix.mobi.parser.IOUtils;
import com.foobnix.mobi.parser.MobiParserIS;
import com.foobnix.model.AppBookmark;
import com.foobnix.model.AppSP;
import com.foobnix.model.AppState;
import com.foobnix.pdf.info.BookmarksData;
import com.foobnix.pdf.info.R;
import com.foobnix.pdf.info.model.BookCSS;
import com.foobnix.pdf.info.wrapper.DocumentController;
import com.foobnix.sys.TempHolder;
import com.github.axet.lamejni.Lame;

import com.foobnix.LibreraApp;

import org.greenrobot.eventbus.EventBus;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

public class TTSEngine {

    public static final String FINISHED_SIGNAL = "Finished";
    public static final String STOP_SIGNAL = "Stoped";
    public static final String UTTERANCE_ID_DONE = "LirbiReader";
    public static final String UNKNOWN = "---";
    public static final String WAV = ".wav";
    public static final String MP3 = ".mp3";
    private static final String TAG = "TTSEngine";
    private static TTSEngine INSTANCE = new TTSEngine();
    volatile TextToSpeech ttsEngine;
    // The engine Librera asked for by name, or null when it left the choice to the system.
    private volatile String enginePackage;
    private boolean initialized;
    private boolean initializationFailed;
    private String pendingText;
    private int generation;
    private final List<OnInitListener> lateInitListeners = new ArrayList<OnInitListener>();
    volatile MediaPlayer mp;
    Timer mTimer;
    Object helpObject = new Object();
    private volatile String lastAppliedScriptTag = "";
    HashMap<String, String> map = new HashMap<String, String>();
    HashMap<String, String> mapTemp = new HashMap<String, String>();

    public boolean isInit() {
        return ttsEngine != null;
    }

    /**
     * @return true once the engine reported a successful onInit - before that nothing can be
     *         asked about the voice or the language.
     */
    public boolean isInitialized() {
        synchronized (helpObject) {
            return ttsEngine != null && initialized;
        }
    }

    /**
     * @return true when an initialized engine has no language it can actually speak, which is
     *         what the system TTS settings are offered for. Only an initialized engine can
     *         answer this: while it is still connecting the language is not known yet.
     */
    public boolean hasUnknownLanguage() {
        return isInitialized() && UNKNOWN.equals(getCurrentLang());
    }

    OnInitListener listener = new OnInitListener() {

        @Override public void onInit(int status) {
            LOG.d(TAG, "onInit", "SUCCESS", status == TextToSpeech.SUCCESS);
            if (status == TextToSpeech.ERROR) {
                Toast.makeText(LibreraApp.context, R.string.msg_unexpected_error, Toast.LENGTH_LONG)
                     .show();
            }

        }
    };
    private String text = "";
    private volatile int currentSentenceIndex = 0;
    private volatile List<com.foobnix.veliread.tts.TtsSentenceSplitter.Segment> activeSegments =
            new ArrayList<com.foobnix.veliread.tts.TtsSentenceSplitter.Segment>();
    private volatile String prefetchedNextPageText = null;
    private volatile int prefetchedPageNumber = -1;
    private volatile float sleepFadeGain = 1.0f;
    private volatile Timer fadeTimer;
    private final com.foobnix.veliread.tts.NeuralTtsEngine neuralEngine =
            new com.foobnix.veliread.tts.NeuralTtsEngine();
    private final com.foobnix.veliread.tts.SystemTtsSpeedPlayer systemSpeedPlayer =
            new com.foobnix.veliread.tts.SystemTtsSpeedPlayer();
    private volatile boolean neuralRestoreAttempted = false;

    public com.foobnix.veliread.tts.NeuralTtsEngine getNeuralEngine() {
        return neuralEngine;
    }

    public com.foobnix.veliread.tts.SystemTtsSpeedPlayer getSystemSpeedPlayer() {
        return systemSpeedPlayer;
    }

    private volatile java.util.concurrent.CountDownLatch neuralRestoreLatch;
    private final java.util.concurrent.atomic.AtomicInteger pendingRestoreSpeakGen =
            new java.util.concurrent.atomic.AtomicInteger(0);

    /** Silently restores the user's persisted offline neural voice pack on a background thread. */
    public void restoreActiveNeuralPackAsync(final Context context) {
        if (context == null || neuralEngine.isModelLoaded() || neuralRestoreAttempted) return;
        final com.foobnix.veliread.tts.VoicePackManager vpm =
                com.foobnix.veliread.tts.VoicePackManager.get(context);
        final String activeId = vpm.getActivePackId();
        if (activeId == null || activeId.isEmpty()) {
            neuralRestoreAttempted = true;
            return;
        }
        final com.foobnix.veliread.tts.VoicePack vp =
                com.foobnix.veliread.tts.NeuralTtsCatalog.findById(activeId);
        if (vp == null) {
            neuralRestoreAttempted = true;
            return;
        }
        final File modelDir = vpm.findModelDir(vp);
        if (modelDir == null) {
            neuralRestoreAttempted = true;
            return;
        }
        neuralRestoreAttempted = true;
        final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
        neuralRestoreLatch = latch;
        new Thread(() -> {
            try {
                neuralEngine.loadVitsModel(modelDir);
            } catch (Throwable ignored) {
            } finally {
                latch.countDown();
            }
        }, "VeliRead-NeuralRestore").start();
    }

    /** Waits up to {@code timeoutMs} for an in-flight persisted neural pack restore to finish. */
    public void awaitNeuralRestoreIfInProgress(long timeoutMs) {
        java.util.concurrent.CountDownLatch latch = neuralRestoreLatch;
        if (latch != null && latch.getCount() > 0L) {
            try {
                latch.await(Math.max(0L, timeoutMs), java.util.concurrent.TimeUnit.MILLISECONDS);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
    }

    {
        map.put(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, UTTERANCE_ID_DONE);
    }

    {
        mapTemp.put(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "Temp");
    }

    public static TTSEngine get() {
        return INSTANCE;
    }

    public static AppBookmark fastTTSBookmakr(DocumentController dc) {
        AppBookmark bookmark = fastTTSBookmakr(dc.getActivity(), dc.getCurrentBook()
                                                                   .getPath(), dc.getCurentPageFirst1(), dc.getPageCount());
        if (bookmark != null) {
            bookmark.pt = dc.getBookmarkText();
            BookmarksData.get().add(bookmark);
        }
        return bookmark;
    }

    public static AppBookmark fastTTSBookmakr(Context c, String bookPath, int page, int pages) {
        LOG.d("fastTTSBookmakr", page, pages);

        if (pages == 0) {
            LOG.d("fastTTSBookmakr skip");
            return null;
        }
        boolean hasBookmark = BookmarksData.get()
                                           .hasBookmark(bookPath, page, pages);

        if (!hasBookmark) {
            final AppBookmark bookmark =
                    new AppBookmark(bookPath, c.getString(R.string.fast_bookmark), MyMath.percent(page, pages));
            BookmarksData.get()
                         .add(bookmark);

            String TEXT = c.getString(R.string.fast_bookmark) + " " + TxtUtils.LONG_DASH1 + " " + c.getString(
                    R.string.page) + " " + page + "";
            Toast.makeText(c, TEXT, Toast.LENGTH_SHORT)
                 .show();
            return bookmark;
        }
        Vibro.vibrate();
        return null;

    }

    public static String engineToString(EngineInfo info) {
        return info.label;
    }

    public void shutdown() {
        LOG.d(TAG, "shutdown");

        synchronized (helpObject) {
            generation++;
            initialized = false;
            initializationFailed = false;
            pendingText = null;
            lateInitListeners.clear();
            if (ttsEngine != null) {
                ttsEngine.shutdown();
            }
            ttsEngine = null;
            enginePackage = null;
        }

    }

    public TextToSpeech getTTS() {
        return getTTS(null);
    }

    public TextToSpeech getTTS(OnInitListener onLisnter) {
        if (LibreraApp.context == null) {
            return null;
        }

        synchronized (helpObject) {

            if (TTSEngine.get()
                         .isMp3() && mp == null) {
                TTSEngine.get()
                         .loadMP3(BookCSS.get()
                                         .mp3BookPathGet());
            }

            if (initializationFailed) {
                shutdown();
            }
            if (ttsEngine != null) {
                // The engine is shared, so a caller that arrives while it is still connecting
                // would never hear about initialization: it owns no OnInitListener of its own.
                if (!initialized && onLisnter != null) {
                    lateInitListeners.add(onLisnter);
                }
                return ttsEngine;
            }
            final OnInitListener callback = onLisnter == null ? listener : onLisnter;
            // The system default engine can point at a package that is no longer installed
            // (Android then logs "is not allowed to bind to private engine" and stays silent).
            // In that case pick an engine that is actually present instead of inheriting the
            // broken default.
            final String fallback = resolveUsableEngine(LibreraApp.context);
            enginePackage = fallback;
            final int currentGeneration = ++generation;
            initialized = false;
            OnInitListener init = status -> {
                final List<OnInitListener> waiting = new ArrayList<OnInitListener>();
                synchronized (helpObject) {
                    if (generation != currentGeneration) {
                        return;
                    }
                    initialized = status == TextToSpeech.SUCCESS;
                    initializationFailed = !initialized;
                    if (!initialized) {
                        pendingText = null;
                    }
                    waiting.add(callback);
                    waiting.addAll(lateInitListeners);
                    lateInitListeners.clear();
                }
                try {
                    for (OnInitListener waiter : waiting) {
                        notifyInit(waiter, status);
                    }
                } finally {
                    synchronized (helpObject) {
                        if (generation == currentGeneration && initialized && pendingText != null) {
                            String queued = pendingText;
                            pendingText = null;
                            speekLocked(queued);
                        }
                    }
                }
            };
            if (fallback != null) {
                LOG.d(TAG, "default TTS engine unusable, falling back to", fallback);
                ttsEngine = new TextToSpeech(LibreraApp.context, init, fallback);
            } else {
                ttsEngine = new TextToSpeech(LibreraApp.context, init);
            }
        }

        return ttsEngine;

    }

    private static void notifyInit(OnInitListener waiter, int status) {
        try {
            waiter.onInit(status);
        } catch (Exception e) {
            // onInit arrives on the main thread: one broken listener must not take down the
            // others, nor the queued speech that is drained afterwards.
            LOG.e(e);
        }
    }

    /**
     * @return package of an installed engine to use, or null when the system default is fine.
     */
    static String resolveUsableEngine(Context c) {
        try {
            final List<ResolveInfo> installed = installedEngines(c);
            if (installed.isEmpty()) {
                return null;
            }

            String defaultEngine = null;
            try {
                defaultEngine = Settings.Secure.getString(c.getContentResolver(),
                        Settings.Secure.TTS_DEFAULT_SYNTH);
            } catch (Exception e) {
                LOG.e(e);
            }

            String google = null;
            String first = null;
            for (ResolveInfo info : installed) {
                if (info == null || info.serviceInfo == null) {
                    continue;
                }
                final String pkg = info.serviceInfo.packageName;
                if (first == null) {
                    first = pkg;
                }
                if ("com.google.android.tts".equals(pkg)) {
                    google = pkg;
                }
                if (pkg.equals(defaultEngine)) {
                    // The configured default is installed - leave the system to use it.
                    return null;
                }
            }
            return google != null ? google : first;
        } catch (Exception e) {
            LOG.e(e);
            return null;
        }
    }

    private static List<ResolveInfo> installedEngines(Context c) {
        final List<ResolveInfo> installed = c.getPackageManager()
                .queryIntentServices(new Intent(TextToSpeech.Engine.INTENT_ACTION_TTS_SERVICE), 0);
        return installed == null ? new ArrayList<ResolveInfo>() : installed;
    }

    public synchronized boolean isShutdown() {
        return ttsEngine == null;
    }

    public void stop() {
        stop(null);
    }

    @TargetApi(Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1) public void stop(MediaSessionCompat mediaSessionCompat) {
        // Every way of stopping comes here - the reader stops it when it restarts for a setting -
        // and a sentence left marked would look as if it were still being read
        ReadingHighlight.clear();
        if (mediaSessionCompat != null) {
            mediaSessionCompat.setActive(false);
        }
        if (!AppState.get().allowOtherMusic) {
            try {

                TTSService.abandonAudioFocusCompat();
            } catch (Exception e) {
                LOG.e(e);
            }
        }

        LOG.d(TAG, "stop");
        pendingRestoreSpeakGen.incrementAndGet();
        neuralEngine.stop();
        systemSpeedPlayer.stop();
        try {
            com.foobnix.veliread.tts.AmbientSoundSynthesizer.get().setMode(
                    com.foobnix.veliread.tts.AmbientSoundSynthesizer.Mode.OFF);
        } catch (Throwable ignored) {
        }
        synchronized (helpObject) {
            pendingText = null;

            if (ttsEngine != null) {
                if (Build.VERSION.SDK_INT >= 15) {
                    ttsEngine.setOnUtteranceProgressListener(null);
                } else {
                    ttsEngine.setOnUtteranceCompletedListener(null);
                }
                ttsEngine.stop();
                EventBus.getDefault()
                        .post(new TtsStatus());
            }
        }
    }

    public void stopDestroy() {
        LOG.d(TAG, "stop");
        TxtUtils.dictHash = "";
        shutdown();
        AppSP.get().lastBookParagraph = 0;
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP) public void speek(final String text) {
        if (text != null) {
            // Reading aloud counts towards the review prompt as well; the sheet itself is
            // shown by the libraries screen, never over a page being read.
            com.foobnix.model.ReviewPrompt.onTtsSpoken(text.length());
        }
        synchronized (helpObject) {
            speekLocked(text);
        }
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP) private void speekLocked(final String text) {
        this.text = text;

        if (AppSP.get().tempBookPage != AppSP.get().lastBookPage) {
            AppSP.get().tempBookPage = AppSP.get().lastBookPage;
            AppSP.get().lastBookParagraph = 0;
        }

        LOG.d(TAG, "speek", AppSP.get().lastBookPage, "par", AppSP.get().lastBookParagraph);

        if (TxtUtils.isEmpty(text)) {
            return;
        }
        if (AppState.get().ttsSpeed == 0.0f) {
            AppState.get().ttsSpeed = 1.0f;
        }

        // Modern computational-linguistics front-end: clean PDF/EPUB noise + natural prosody split
        String cleanedForDetect = com.foobnix.veliread.tts.TtsTextCleaner.cleanForSpeech(
                text.replace(TxtUtils.TTS_PAUSE, "\n\n").replace(TxtUtils.TTS_SKIP, "")
                        .replace(TxtUtils.TTS_STOP, "").replace(TxtUtils.TTS_NEXT, ""));

        // OFFLINE-FIRST: Check persisted/loaded neural voice BEFORE any system TTS null/!initialized guard
        // so offline-only users are never blocked when system TTS is unavailable or slow to initialize.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            List<com.foobnix.veliread.tts.TtsSentenceSplitter.Segment> earlySegments =
                    com.foobnix.veliread.tts.TtsSentenceSplitter.split(cleanedForDetect);
            if (!earlySegments.isEmpty()) {
                if (!neuralEngine.isModelLoaded() && LibreraApp.context != null) {
                    restoreActiveNeuralPackAsync(LibreraApp.context);
                    final java.util.concurrent.CountDownLatch latch = neuralRestoreLatch;
                    if (latch != null && latch.getCount() > 0L) {
                        final int mySpeakGen = pendingRestoreSpeakGen.incrementAndGet();
                        final String retryText = text;
                        new Thread(() -> {
                            try {
                                latch.await(5000L, java.util.concurrent.TimeUnit.MILLISECONDS);
                            } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();
                                return;
                            }
                            if (pendingRestoreSpeakGen.get() == mySpeakGen) {
                                synchronized (helpObject) {
                                    if (pendingRestoreSpeakGen.get() == mySpeakGen) {
                                        speekLocked(retryText);
                                        try {
                                            TTSNotification.showLast();
                                        } catch (Throwable ignored) {
                                        }
                                        EventBus.getDefault().post(new TtsStatus());
                                    }
                                }
                            }
                        }, "VeliRead-WaitRestoreSpeak").start();
                        return;
                    }
                }
                if (neuralEngine.isModelLoaded() && neuralEngine.isTextCompatibleWithLoadedModel(cleanedForDetect)) {
                    activeSegments = earlySegments;
                    int startIdx = Math.max(0, Math.min(AppSP.get().lastBookParagraph, earlySegments.size() - 1));
                    currentSentenceIndex = startIdx;
                    pendingText = null;
                    neuralEngine.setSpeed(AppState.get().ttsSpeed);
                    neuralEngine.startQueue(earlySegments, startIdx, 0,
                            new com.foobnix.veliread.tts.NeuralTtsEngine.SentenceListener() {
                                @Override
                                public void onSentenceStarted(int index, String segText) {
                                    currentSentenceIndex = index;
                                    AppSP.get().lastBookParagraph = index;
                                    EventBus.getDefault().post(new TtsStatus());
                                }

                                @Override
                                public void onFinished() {
                                    advanceToNextPageSafely();
                                }
                            });
                    return;
                }
            }
        }

        if (ttsEngine == null) {
            LOG.d("getTTS-status was null");
        } else {
            LOG.d("getTTS-status not null");
        }

        ttsEngine = getTTS();

        if (ttsEngine == null) {
            LOG.d(TAG, "speek: no TTS engine available");
            return;
        }
        if (!initialized) {
            LOG.d(TAG, "speek: waiting for TTS initialization");
            pendingText = text;
            return;
        }
        pendingText = null;

        ttsEngine.setPitch(AppState.get().ttsPitch);
        final float calibratedSysRate = com.foobnix.veliread.tts.SystemTtsSpeedPlayer.calibrateSpeed(AppState.get().ttsSpeed);
        ttsEngine.setSpeechRate(calibratedSysRate);
        LOG.d(TAG, "Speek s", AppState.get().ttsSpeed, "calibratedSysRate", calibratedSysRate);
        LOG.d(TAG, "Speek AppSP.get().lastBookParagraph", AppSP.get().lastBookParagraph);

        // Respect the user's chosen system TTS voice: only call setLanguage() when primary script changes.
        boolean hasCjk = false;
        for (int k = 0; k < cleanedForDetect.length(); k++) {
            char ch = cleanedForDetect.charAt(k);
            if (ch >= 0x4E00 && ch <= 0x9FFF) {
                hasCjk = true;
                break;
            }
        }
        String scriptTag = hasCjk ? "zh" : "lat";
        if (!scriptTag.equals(lastAppliedScriptTag)) {
            lastAppliedScriptTag = scriptTag;
            try {
                Locale targetLoc = hasCjk ? Locale.SIMPLIFIED_CHINESE : Locale.getDefault();
                ttsEngine.setLanguage(targetLoc);
            } catch (Throwable ignored) {
            }
        }

        android.os.Bundle baseParams = new android.os.Bundle();
        baseParams.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, sleepFadeGain);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            List<com.foobnix.veliread.tts.TtsSentenceSplitter.Segment> segments =
                    com.foobnix.veliread.tts.TtsSentenceSplitter.split(cleanedForDetect);
            if (!segments.isEmpty()) {
                activeSegments = segments;
                int startIdx = Math.max(0, Math.min(AppSP.get().lastBookParagraph, segments.size() - 1));
                currentSentenceIndex = startIdx;
                // System TTS: pure native QUEUE_FLUSH / QUEUE_ADD directly into TextToSpeech.
                // ZERO playSilentUtterance() calls (prevents audio session teardown clicks/stutter).
                // Punctuation naturally provides cadence; single-point calibrated rate keeps parity with preview.
                ttsEngine.setSpeechRate(calibratedSysRate);
                int lastIdx = segments.size() - 1;
                boolean queuedFirst = false;
                for (int i = startIdx; i <= lastIdx; i++) {
                    com.foobnix.veliread.tts.TtsSentenceSplitter.Segment seg = segments.get(i);
                    if (seg == null || seg.text == null || seg.text.trim().isEmpty()) continue;
                    int mode = queuedFirst ? TextToSpeech.QUEUE_ADD : TextToSpeech.QUEUE_FLUSH;
                    String uttId = (i == lastIdx) ? UTTERANCE_ID_DONE : (FINISHED_SIGNAL + i);
                    ttsEngine.speak(seg.text, mode, baseParams, uttId);
                    queuedFirst = true;
                }
                if (!queuedFirst) {
                    advanceToNextPageSafely();
                }
                return;
            }
        }

        String textToPlay = cleanedForDetect.isEmpty() ? text.replace(TxtUtils.TTS_PAUSE, "") : cleanedForDetect;
        LOG.d("pageHTML-parts-single", textToPlay);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ttsEngine.speak(textToPlay, TextToSpeech.QUEUE_FLUSH, baseParams, UTTERANCE_ID_DONE);
        } else {
            ttsEngine.speak(textToPlay, TextToSpeech.QUEUE_FLUSH, map);
        }

    }

    public void speakToFile(final DocumentController controller, final ResultResponse<String> info, int from, int to) {
        File dirFolder = new File(BookCSS.get().ttsSpeakPath, "TTS_" + controller.getCurrentBook()
                                                                                 .getName());
        if (!dirFolder.exists()) {
            dirFolder.mkdirs();
        }
        if (!dirFolder.exists()) {
            info.onResultRecive(controller.getActivity()
                                          .getString(R.string.file_not_found) + " " + dirFolder.getPath());
            return;
        }

        String path = dirFolder.getPath();
        speakToFile(controller, from - 1, path, info, from - 1, to);
    }

    public void speakToFile(final DocumentController controller, final int page, final String folder,
                            final ResultResponse<String> info, int from, int to) {
        LOG.d("speakToFile", page, controller.getPageCount());
        if (ttsEngine == null) {
            LOG.d("TTS is null");
            if (controller != null && controller.getActivity() != null) {
                Toast.makeText(controller.getActivity(), R.string.msg_unexpected_error, Toast.LENGTH_SHORT)
                     .show();
            }
            return;
        }

        ttsEngine.setPitch(AppState.get().ttsPitch);
        ttsEngine.setSpeechRate(AppState.get().ttsSpeed);

        if (page >= to || !TempHolder.isRecordTTS) {
            LOG.d("speakToFile finish", page, controller.getPageCount());
            info.onResultRecive((controller.getActivity()
                                           .getString(R.string.success)));
            TempHolder.isRecordTTS = false;
            return;
        }

        info.onResultRecive((page + 1) + " / " + to);

        DecimalFormat df = new DecimalFormat("0000");
        String pageName = "page-" + df.format(page + 1);
        final String wav = new File(folder, pageName + WAV).getPath();
        String fileText = controller.getTextForPage(page);
        controller.recyclePage(page);

        LOG.d("synthesizeToFile", fileText);
        if (TxtUtils.isEmpty(fileText)) {
            speakToFile(controller, page + 1, folder, info, from, to);
        } else {

            if (fileText.length() > 3950) {
                fileText =
                        TxtUtils.substringSmart(fileText, 3950) + " " + controller.getString(R.string.text_is_too_long);
                LOG.d("Text-too-long", page);
            }

            ttsEngine.synthesizeToFile(fileText, map, wav);

            TTSEngine.get()
                     .getTTS()
                     .setOnUtteranceCompletedListener(new OnUtteranceCompletedListener() {

                         @Override public void onUtteranceCompleted(String utteranceId) {
                             LOG.d("speakToFile onUtteranceCompleted", page, controller.getPageCount());

                             if (AppState.get().isConvertToMp3) {
                                 try {
                                     File file = new File(wav);
                                     Lame lame = new Lame();

                                     InputStream input = new BufferedInputStream(new FileInputStream(file));
                                     input.mark(44);
                                     int bitrate = MobiParserIS.asInt_LITTLE_ENDIAN(input, 24, 4);
                                     LOG.d("bitrate", bitrate);
                                     input.close();
                                     input = new FileInputStream(file);

                                     byte[] bytes = IOUtils.toByteArray(input);

                                     short[] shorts = new short[bytes.length / 2];
                                     ByteBuffer.wrap(bytes)
                                               .order(ByteOrder.LITTLE_ENDIAN)
                                               .asShortBuffer()
                                               .get(shorts);

                                     lame.open(1, bitrate, 128, 4);
                                     byte[] res = lame.encode(shorts, 44, shorts.length);
                                     lame.close();
                                     File toFile = new File(wav.replace(".wav", ".mp3"));
                                     toFile.delete();
                                     IO.copyFile(new ByteArrayInputStream(res), toFile);
                                     input.close();
                                     file.delete();

                                 } catch (Exception e) {
                                     LOG.e(e);
                                 }
                             }
                             //lame.encode();

                             speakToFile(controller, page + 1, folder, info, from, to);
                         }

                     });
        }

    }

    public boolean isTempPausing() {
        if (AppState.get().isEnableAccessibility) {
            return true;
        }
        return mp != null || ttsEngine != null;
    }

    public boolean isPlaying() {
        if (TempHolder.isRecordTTS) {
            return false;
        }
        if (isMp3()) {
            return mp != null && mp.isPlaying();
        }
        if (neuralEngine.isPlaying() || systemSpeedPlayer.isPlaying()) {
            return true;
        }

        synchronized (helpObject) {
            if (ttsEngine == null) {
                return false;
            }
            return ttsEngine != null && ttsEngine.isSpeaking();
        }
    }

    public boolean hasNoEngines() {
        return getEngineCount() == 0;
    }

    /**
     * @return the display name of the language the engine speaks, or {@link #UNKNOWN} when it
     *         has none it can speak: an engine without voice data accepts a speech request and
     *         then never answers it, so an unusable language has to read as no language.
     */
    @SuppressWarnings("deprecation") public String getCurrentLang() {
        try {
            TextToSpeech engine = ttsEngine;
            // Both answers come from the engine's own settings - the client caches the language
            // it was handed before onInit, and availability is a single query. getDefaultVoice()
            // would instead fetch the whole voice list over Binder on every call.
            Locale language = engine != null ? engine.getLanguage() : null;
            if (language != null && !language.getLanguage()
                                             .isEmpty() &&
                engine.isLanguageAvailable(language) >= TextToSpeech.LANG_AVAILABLE) {
                // The language arrives as a legacy three-letter code ("deu"), which ICU - unlike
                // java.util.Locale - resolves to a display name.
                return new ULocale(language.getLanguage()).getDisplayLanguage();
            }
        } catch (Exception e) {
            LOG.e(e);
        }
        return UNKNOWN;
    }

    /**
     * @return how many engines are installed, or -1 when that cannot be told. Asked of the
     *         package manager rather than of a TextToSpeech, which may not have been created yet.
     */
    public int getEngineCount() {
        try {
            return LibreraApp.context == null ? -1 : installedEngines(LibreraApp.context).size();
        } catch (Exception e) {
            LOG.e(e);
        }
        return -1;
    }

    public String getCurrentEngineName() {
        try {
            if (ttsEngine != null) {
                // The engine Librera named is the one it is bound to. Otherwise it is the system
                // default - which Android only reports when one is set or is part of the system
                // image, so without Google's engine it is often null.
                String enginePackage = this.enginePackage != null ? this.enginePackage : ttsEngine.getDefaultEngine();
                List<EngineInfo> engines = ttsEngine.getEngines();
                for (final EngineInfo eInfo : engines) {
                    if (eInfo.name.equals(enginePackage)) {
                        return engineToString(eInfo);
                    }
                }
            }
        } catch (Exception e) {
            LOG.e(e);
        }
        return UNKNOWN;
    }

    /**
     * Immediately applies the new speech rate (0.5x - 3.0x). If currently reading aloud,
     * flushes the queue and resumes seamlessly from the current sentence index (< 200ms).
     */
    public void applySpeed(float speed) {
        if (speed < 0.5f) {
            speed = 0.5f;
        } else if (speed > 3.0f) {
            speed = 3.0f;
        }
        AppState.get().ttsSpeed = speed;
        neuralEngine.setSpeed(speed);
        synchronized (helpObject) {
            try {
                boolean wasSpeaking = neuralEngine.isPlaying() || systemSpeedPlayer.isPlaying();
                if (ttsEngine != null) {
                    try {
                        wasSpeaking = wasSpeaking || ttsEngine.isSpeaking();
                    } catch (Throwable ignored) {
                    }
                    try {
                        ttsEngine.setSpeechRate(com.foobnix.veliread.tts.SystemTtsSpeedPlayer.calibrateSpeed(speed));
                    } catch (Throwable ignored) {
                    }
                }
                if (neuralEngine.isModelLoaded() && TxtUtils.isNotEmpty(text)) {
                    AppSP.get().lastBookParagraph = Math.max(0, currentSentenceIndex);
                    if (wasSpeaking) {
                        speekLocked(text);
                    }
                    return;
                }
                if (wasSpeaking && (initialized || ttsEngine != null) && TxtUtils.isNotEmpty(text)) {
                    AppSP.get().lastBookParagraph = Math.max(0, currentSentenceIndex);
                    speekLocked(text);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private void advanceToNextPageSafely() {
        if (TempHolder.get().timerFinishTime > 0 && System.currentTimeMillis() >= TempHolder.get().timerFinishTime) {
            LOG.d(TAG, "Update-timer-Stop (neural)");
            TempHolder.get().timerFinishTime = 0;
            stop();
            if (LibreraApp.context != null) {
                try {
                    LibreraApp.context.stopService(new Intent(LibreraApp.context, TTSService.class));
                } catch (Throwable ignored) {
                }
            }
            EventBus.getDefault().post(new TtsStatus());
            return;
        }
        final String bookPath = AppSP.get().lastBookPath;
        if (TxtUtils.isEmpty(bookPath)) {
            EventBus.getDefault().post(new TtsStatus());
            return;
        }
        final int pageCount = AppSP.get().lastBookPageCount;
        final int nextPage = AppSP.get().lastBookPage + 1;
        if (pageCount > 0 && nextPage >= pageCount) {
            EventBus.getDefault().post(new TtsStatus());
            return;
        }
        AppSP.get().lastBookParagraph = 0;
        currentSentenceIndex = 0;
        AppSP.get().lastBookPage = nextPage;
        try {
            AppSP.get().save();
        } catch (Throwable ignored) {
        }
        try {
            com.foobnix.model.AppBook load = org.ebookdroid.common.settings.books.SharedBooks.load(bookPath);
            if (load != null) {
                load.currentPageChanged(nextPage + 1, pageCount > 0 ? pageCount : Math.max(1, nextPage + 1));
                org.ebookdroid.common.settings.books.SharedBooks.saveNow(load);
            }
        } catch (Throwable ignored) {
        }
        EventBus.getDefault().post(new MessagePageNumber(nextPage));
        EventBus.getDefault().post(new TtsStatus());
        if (LibreraApp.context != null) {
            try {
                Intent nextIntent = new Intent(LibreraApp.context, TTSService.class);
                nextIntent.setAction(TTSService.ACTION_PLAY_CURRENT_PAGE);
                nextIntent.putExtra(TTSService.EXTRA_INT, nextPage);
                nextIntent.putExtra(TTSService.EXTRA_PATH, bookPath);
                nextIntent.putExtra(TTSService.EXTRA_ANCHOR, "");
                nextIntent.putExtra(TTSService.EXTRA_AUTO_NEXT, true);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    androidx.core.content.ContextCompat.startForegroundService(LibreraApp.context, nextIntent);
                } else {
                    LibreraApp.context.startService(nextIntent);
                }
            } catch (Throwable ignored) {
                try {
                    Intent nextIntent = new Intent(LibreraApp.context, TTSService.class);
                    nextIntent.setAction(TTSService.ACTION_PLAY_CURRENT_PAGE);
                    nextIntent.putExtra(TTSService.EXTRA_INT, nextPage);
                    nextIntent.putExtra(TTSService.EXTRA_PATH, bookPath);
                    nextIntent.putExtra(TTSService.EXTRA_ANCHOR, "");
                    LibreraApp.context.startService(nextIntent);
                } catch (Throwable ignored2) {
                }
            }
        }
    }

    public int getCurrentSentenceIndex() {
        return currentSentenceIndex;
    }

    public void setCurrentSentenceIndex(int index) {
        currentSentenceIndex = Math.max(0, index);
        AppSP.get().lastBookParagraph = currentSentenceIndex;
    }

    public void skipPreviousSentence() {
        synchronized (helpObject) {
            int nextIdx = Math.max(0, currentSentenceIndex - 1);
            currentSentenceIndex = nextIdx;
            AppSP.get().lastBookParagraph = nextIdx;
            if ((neuralEngine.isModelLoaded() || initialized) && TxtUtils.isNotEmpty(text)) {
                speekLocked(text);
            }
        }
    }

    public void skipNextSentence() {
        synchronized (helpObject) {
            int maxIdx = Math.max(0, activeSegments.size() - 1);
            int nextIdx = Math.min(maxIdx, currentSentenceIndex + 1);
            currentSentenceIndex = nextIdx;
            AppSP.get().lastBookParagraph = nextIdx;
            if ((neuralEngine.isModelLoaded() || initialized) && TxtUtils.isNotEmpty(text)) {
                speekLocked(text);
            }
        }
    }

    public void prefetchNextPageText(final DocumentController dc, final int nextPageIndex) {
        if (dc == null || nextPageIndex < 0 || nextPageIndex >= dc.getPageCount()) return;
        if (prefetchedPageNumber == nextPageIndex && prefetchedNextPageText != null) return;
        new Thread(() -> {
            try {
                String raw = dc.getTextForPage(nextPageIndex);
                if (raw != null && !raw.trim().isEmpty()) {
                    prefetchedNextPageText = com.foobnix.veliread.tts.TtsTextCleaner.cleanForSpeech(raw);
                    prefetchedPageNumber = nextPageIndex;
                }
            } catch (Throwable ignored) {
            }
        }, "VeliRead-TtsPrefetch").start();
    }

    /**
     * Smooth 5-second logarithmic sleep fade-out before stopping speech & ambient bed.
     */
    public void startSleepFadeOut(final Runnable onComplete) {
        if (fadeTimer != null) {
            fadeTimer.cancel();
            fadeTimer = null;
        }
        final int steps = 20;
        final long intervalMs = 250L; // 20 * 250ms = 5s smooth fade
        final Timer timer = new Timer("VeliRead-SleepFade");
        fadeTimer = timer;
        timer.scheduleAtFixedRate(new TimerTask() {
            int step = 0;

            @Override
            public void run() {
                step++;
                float t = Math.min(1f, step / (float) steps);
                // Logarithmic perceptual fade curve
                float gain = (float) Math.pow(1.0 - t, 2.2);
                sleepFadeGain = gain;
                com.foobnix.veliread.tts.AmbientSoundSynthesizer.get().setVolumeGain(gain);
                if (step >= steps) {
                    timer.cancel();
                    fadeTimer = null;
                    com.foobnix.veliread.tts.AmbientSoundSynthesizer.get().stop();
                    stop();
                    sleepFadeGain = 1.0f;
                    com.foobnix.veliread.tts.AmbientSoundSynthesizer.get().setVolumeGain(1.0f);
                    if (onComplete != null) {
                        onComplete.run();
                    }
                }
            }
        }, 0L, intervalMs);
    }

    public void loadMP3(String ttsPlayMp3Path) {
        loadMP3(ttsPlayMp3Path, false);
    }

    public void loadMP3(String ttsPlayMp3Path, final boolean play) {
        LOG.d("loadMP3-", ttsPlayMp3Path);
        if (TxtUtils.isEmpty(ttsPlayMp3Path) || !new File(ttsPlayMp3Path).isFile()) {
            LOG.d("loadMP3-skip mp3");
            return;
        }
        try {
            mp3Destroy();
            mp = new MediaPlayer();
            mp.setDataSource(ttsPlayMp3Path);
            mp.prepare();
            mp.setOnCompletionListener(new OnCompletionListener() {

                @Override public void onCompletion(MediaPlayer mp) {
                    mp.pause();
                }
            });
            if (play) {
                mp.start();
            }

            mTimer = new Timer();

            mTimer.schedule(new TimerTask() {

                @Override public void run() {
                    AppState.get().mp3seek = mp.getCurrentPosition();
                    //LOG.d("Run timer-task");
                    EventBus.getDefault()
                            .post(new TtsStatus());
                }

                ;
            }, 1000, 1000);

        } catch (Exception e) {
            LOG.e(e);
        }
    }

    public MediaPlayer getMP() {
        return mp;
    }

    public void mp3Destroy() {
        if (mp != null) {
            mp.stop();
            mp.reset();
            mp = null;
            if (mTimer != null) {
                mTimer.purge();
                mTimer.cancel();
                mTimer = null;
            }
        }
        LOG.d("mp3Desproy");
    }

    public void mp3Next() {
        int seek = mp.getCurrentPosition();
        mp.seekTo(seek + 5 * 1000);
    }

    public void mp3Prev() {
        int seek = mp.getCurrentPosition();
        mp.seekTo(seek - 5 * 1000);
    }

    public boolean isMp3PlayPause() {
        if (isMp3()) {
            if (mp == null) {
                loadMP3(BookCSS.get()
                               .mp3BookPathGet());
            }
            if (mp == null) {
                return false;
            }
            if (mp.isPlaying()) {
                mp.pause();
            } else {
                mp.start();
            }
            TTSNotification.showLast();
            return true;
        }
        return false;
    }

    public void playMp3() {
        if (mp != null) {
            mp.start();
        }
    }

    public void pauseMp3() {
        if (mp != null) {
            mp.pause();
        }
    }

    public boolean isMp3() {
        return TxtUtils.isNotEmpty(BookCSS.get()
                                          .mp3BookPathGet());
    }

    public void seekTo(int i) {
        if (mp != null) {
            mp.seekTo(i);
        }

    }

}
