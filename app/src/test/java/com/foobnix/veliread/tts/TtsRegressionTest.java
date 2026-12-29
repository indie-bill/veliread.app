package com.foobnix.veliread.tts;

import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Fast, device-free regression tests guarding the 4 core TTS invariants:
 * (a) Single-point monotonic speed calibration (0.5x~3.0x) with zero MediaPlayer stretching.
 * (b) No playSilentUtterance() gaps or unconditional autoSelectBestVoice() resets in TTSEngine.
 * (c) Offline download cancel() immediately aborts active OkHttp Call and cleans up .part file.
 * (d) System <-> Neural voice switching state consistency and single preview entry point.
 */
public class TtsRegressionTest {

    private static String stripComments(String src) {
        return src.replaceAll("/\\*[\\s\\S]*?\\*/", "").replaceAll("//.*", "");
    }

    private static String readSource(String relPathFromApp) throws Exception {
        File f = new File(relPathFromApp);
        if (!f.exists()) {
            f = new File("app/" + relPathFromApp);
        }
        assertTrue("Source file not found: " + f.getAbsolutePath(), f.exists());
        return stripComments(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
    }

    @Test
    public void speedCalibration_isStrictlyMonotonicAndSingleEntry() throws Exception {
        float[] speeds = {0.5f, 1.0f, 1.5f, 2.0f, 2.5f, 3.0f};
        float prev = 0f;
        for (float s : speeds) {
            float mapped = SystemTtsSpeedPlayer.calibrateSpeed(s);
            assertTrue("Expected monotonic increase at " + s + "x (got " + mapped + " <= " + prev + ")",
                    mapped > prev);
            prev = mapped;
        }
        assertEquals(0.60f, SystemTtsSpeedPlayer.calibrateSpeed(0.5f), 0.001f);
        assertEquals(1.15f, SystemTtsSpeedPlayer.calibrateSpeed(1.0f), 0.001f);
        assertEquals(3.15f, SystemTtsSpeedPlayer.calibrateSpeed(3.0f), 0.001f);

        // Guard against re-introducing noisy MediaPlayer.setPlaybackParams() or double calibration
        String sysSrc = readSource("src/main/java/com/foobnix/veliread/tts/SystemTtsSpeedPlayer.java");
        assertFalse("SystemTtsSpeedPlayer must not use MediaPlayer", sysSrc.contains("MediaPlayer"));
        assertFalse("SystemTtsSpeedPlayer must not use setPlaybackParams", sysSrc.contains("setPlaybackParams"));

        String dlgSrc = readSource("src/main/java/com/foobnix/veliread/ui/VeliReadLabDialogs.java");
        assertFalse("Dialog preview must pass raw curSpd to sysSpeedPreview.speak() (no double calibrateSpeed)",
                dlgSrc.contains("calibrateSpeed("));
        assertTrue("Dialog preview must route through single sysSpeedPreview.speak() entry point",
                dlgSrc.contains("sysSpeedPreview.speak("));
    }

    @Test
    public void readerContinuousSpeech_forbidsSilentUtteranceAndForcedVoiceReset() throws Exception {
        String ttsSrc = readSource("src/main/java/com/foobnix/tts/TTSEngine.java");
        assertFalse("TTSEngine must not insert playSilentUtterance() between sentences",
                ttsSrc.contains("playSilentUtterance("));
        assertFalse("TTSEngine must not unconditionally call TtsVoiceSelector.autoSelectBestVoice()",
                ttsSrc.contains("TtsVoiceSelector.autoSelectBestVoice("));
        assertTrue("TTSEngine must apply single-point SystemTtsSpeedPlayer.calibrateSpeed()",
                ttsSrc.contains("SystemTtsSpeedPlayer.calibrateSpeed("));
    }

    @Test
    public void voicePackCancel_abortsActiveCallAndResetsState() throws Exception {
        String vpmSrc = readSource("src/main/java/com/foobnix/veliread/tts/VoicePackManager.java");
        assertTrue("VoicePackManager must expose cancel(String packId)",
                vpmSrc.contains("public void cancel(String packId)"));
        assertTrue("cancel() must immediately invoke activeCall.cancel()",
                vpmSrc.contains("callToCancel.cancel();"));
        assertTrue("cancel() must delete .part temp file",
                vpmSrc.contains("getPartFile(vp)") && vpmSrc.contains("part.delete()"));
        assertTrue("cancel() must reset active flag and notify CANCELLED",
                vpmSrc.contains("s.active = false;") && vpmSrc.contains("ErrorCode.CANCELLED"));
        assertTrue("VoicePackManager must use concurrent executor",
                vpmSrc.contains("Executors.newCachedThreadPool("));
    }

    @Test
    public void voiceSwitchingAndNeuralSpeedCurves_areConsistent() {
        // Neural speed mapping: monotonic up to 2.0x, postPlaybackSpeed takes over cleanly > 2.0x
        assertEquals(0.5f, NeuralTtsEngine.clampSpeed(0.1f), 0.001f);
        assertEquals(3.0f, NeuralTtsEngine.clampSpeed(5.0f), 0.001f);
        assertTrue(NeuralTtsEngine.mapCalibratedSpeed(0.5f) < NeuralTtsEngine.mapCalibratedSpeed(1.0f));
        assertTrue(NeuralTtsEngine.mapCalibratedSpeed(1.0f) < NeuralTtsEngine.mapCalibratedSpeed(1.5f));
        assertTrue(NeuralTtsEngine.mapCalibratedSpeed(1.5f) < NeuralTtsEngine.mapCalibratedSpeed(2.0f));
        assertEquals(1.0f, NeuralTtsEngine.postPlaybackSpeed(2.0f), 0.001f);
        assertTrue(NeuralTtsEngine.postPlaybackSpeed(2.5f) > 1.2f);
        assertTrue(NeuralTtsEngine.postPlaybackSpeed(3.0f) > NeuralTtsEngine.postPlaybackSpeed(2.5f));

        // Catalog must contain zero legacy 8kHz packs and zero heavy 167MB MeloTTS pack
        assertFalse(NeuralTtsCatalog.all().isEmpty());
        assertEquals(null, NeuralTtsCatalog.findById("vits-melo-tts-zh_en"));
        VoicePack xiaoYa = NeuralTtsCatalog.findById("vits-piper-zh_CN-xiao_ya-medium");
        assertTrue("Expected lightweight Chinese Piper pack", xiaoYa != null && xiaoYa.approxSizeBytes < 80_000_000L);
        for (VoicePack p : NeuralTtsCatalog.all()) {
            assertTrue("Legacy 8kHz pack disallowed: " + p.id, p.sampleRateHz >= 22050);
            assertTrue("Expected multi-mirror URLs for " + p.id, p.allCandidateUrls().size() >= 2);
        }
    }

    @Test
    public void archSpeedIsolation_vitsMustUseLinearOneToOne() {
        // Kokoro keeps its calibrated curve
        assertEquals(1.42f, NeuralTtsEngine.mapCalibratedSpeed(1.0f, "kokoro"), 0.001f);
        assertTrue(NeuralTtsEngine.postPlaybackSpeed(2.5f, "kokoro") > 1.2f);

        // VITS / Piper / Matcha MUST strictly use 1.0x -> 1.0f linear mapping (no Kokoro curve bleed!)
        float[] speeds = {0.5f, 1.0f, 1.5f, 2.0f, 2.5f, 3.0f};
        for (String arch : new String[]{"vits", "piper", "matcha"}) {
            for (float s : speeds) {
                assertEquals(arch + " must map " + s + "x linearly",
                        s, NeuralTtsEngine.mapCalibratedSpeed(s, arch), 0.001f);
                assertEquals(arch + " must not apply Kokoro postPlaybackSpeed",
                        1.0f, NeuralTtsEngine.postPlaybackSpeed(s, arch), 0.001f);
            }
        }
    }

    @Test
    public void loadDedup_andSinglePersistentAudioTrack_withSilencePcm() throws Exception {
        // 1. Inter-sentence silence PCM math check
        short[] sil = NeuralTtsEngine.createSilencePcm(24000, 280L);
        assertEquals(6720, sil.length);
        for (short s : sil) {
            assertEquals(0, s);
        }
        assertEquals(0, NeuralTtsEngine.createSilencePcm(24000, 0L).length);

        // 2. Concurrent/repeated load deduplication & 4-item lookahead queue & 256KB extract buffer
        String engSrc = readSource("src/main/java/com/foobnix/veliread/tts/NeuralTtsEngine.java");
        assertTrue("loadVitsModel must deduplicate in-flight loads", engSrc.contains("inFlightLoads"));
        assertTrue("LOOKAHEAD_CAPACITY must be >= 4", NeuralTtsEngine.LOOKAHEAD_CAPACITY >= 4);
        assertTrue("Consumer must use createStreamTrack + createSilencePcm",
                engSrc.contains("createStreamTrack(") && engSrc.contains("createSilencePcm("));
        // Short clause limit (<= 35 chars)
        assertTrue("MAX_CLAUSE_CHARS must be <= 35", TtsSentenceSplitter.MAX_CLAUSE_CHARS <= 35);

        String vpmSrc = readSource("src/main/java/com/foobnix/veliread/tts/VoicePackManager.java");
        assertTrue("Extractor must report real-time progress", vpmSrc.contains("onExtractingProgress("));
        assertTrue("Extractor must use 256KB buffer", vpmSrc.contains("256 * 1024"));
    }

    @Test
    public void hiddenBugsFixed_preloadWait_sleepTimer_pausedSpeed_ambientStop() throws Exception {
        String ttsSrc = readSource("src/main/java/com/foobnix/tts/TTSEngine.java");
        // 1. speekLocked must NOT block main thread synchronously with awaitNeuralRestoreIfInProgress
        assertFalse("speekLocked must not block main thread with awaitNeuralRestoreIfInProgress",
                ttsSrc.contains("awaitNeuralRestoreIfInProgress(5000L)"));
        assertTrue("TTSEngine must guard async restore replay with pendingRestoreSpeakGen",
                ttsSrc.contains("pendingRestoreSpeakGen"));
        // 2. advanceToNextPageSafely checks TempHolder.get().timerFinishTime
        assertTrue("advanceToNextPageSafely must check timerFinishTime",
                ttsSrc.contains("TempHolder.get().timerFinishTime"));
        // 3. applySpeed must NOT restart book reading when paused (no || isTextCompatibleWithLoadedModel)
        assertFalse("applySpeed must not restart paused reading",
                ttsSrc.contains("if (wasSpeaking || neuralEngine.isTextCompatibleWithLoadedModel(text))"));
        // 4. stop() must stop AmbientSoundSynthesizer
        assertTrue("TTSEngine.stop() must stop AmbientSoundSynthesizer",
                ttsSrc.contains("AmbientSoundSynthesizer.get().setMode("));

        // 5. TTSService.onCreate() must asynchronously pre-warm persisted offline pack
        String svcSrc = readSource("src/main/java/com/foobnix/tts/TTSService.java");
        assertTrue("TTSService.onCreate() must call restoreActiveNeuralPackAsync",
                svcSrc.contains("restoreActiveNeuralPackAsync(getApplicationContext())"));
    }

    @Test
    public void chinesePiperCompatibility_acceptsChineseAndRejectsForeignText() {
        String xiaoYaDir = "/data/user/0/cc.omnishelf.reader/files/neural_tts/vits-piper-zh_CN-xiao_ya-medium";
        assertTrue("Xiao Ya must be recognized as Chinese-capable",
                NeuralTtsEngine.isChinesePiperModelDir(xiaoYaDir));
        assertTrue("Chinese sentence must be compatible with Xiao Ya",
                NeuralTtsEngine.isTextCompatibleForModel("静心阅读，从这一页开始，让文字陪你度过安静的时光。", "vits", xiaoYaDir));
        assertTrue("Mixed ZH+EN sentence must be compatible with Xiao Ya",
                NeuralTtsEngine.isTextCompatibleForModel("打开 VeliRead 离线阅读 PDF 和 EPUB 电子书。", "vits", xiaoYaDir));
        assertFalse("Pure French sentence must NOT be routed to Xiao Ya",
                NeuralTtsEngine.isTextCompatibleForModel("Bienvenue dans VeliRead, votre bibliothèque locale.", "vits", xiaoYaDir));
        assertFalse("Pure German sentence must NOT be routed to Xiao Ya",
                NeuralTtsEngine.isTextCompatibleForModel("Willkommen bei VeliRead für ruhiges Lesen.", "vits", xiaoYaDir));
        assertFalse("Pure English sentence must NOT be routed to Xiao Ya",
                NeuralTtsEngine.isTextCompatibleForModel("Welcome to VeliRead offline reader.", "vits", xiaoYaDir));

        // Western Piper must still reject Chinese
        String enDir = "/data/user/0/cc.omnishelf.reader/files/neural_tts/vits-piper-en_US-lessac-medium";
        assertFalse("Chinese must NOT be routed to English Piper",
                NeuralTtsEngine.isTextCompatibleForModel("静心阅读，从这一页开始。", "vits", enDir));
        assertTrue("English must be compatible with English Piper",
                NeuralTtsEngine.isTextCompatibleForModel("Welcome to VeliRead offline reader.", "vits", enDir));
    }

    @Test
    public void coldStart_midExtractCancel_autoNextTimer_andOfflineBypassGuards() throws Exception {
        // 1. LibreraApp.onCreate() asynchronously pre-warms persisted offline voice pack
        String appSrc = readSource("src/main/java/com/foobnix/LibreraApp.java");
        assertTrue("LibreraApp must call restoreActiveNeuralPackAsync",
                appSrc.contains("restoreActiveNeuralPackAsync("));

        // 2. VoicePackManager.extractTarBz2Safely supports mid-extraction cancellation & residual cleanup
        String vpmSrc = readSource("src/main/java/com/foobnix/veliread/tts/VoicePackManager.java");
        assertTrue("extractTarBz2Safely must accept CancelCheck",
                vpmSrc.contains("CancelCheck cancelCheck"));
        assertTrue("Mid-extract cancel must delete archive and targetDir",
                vpmSrc.contains("ExtractionCancelledException") && vpmSrc.contains("deleteRecursive(targetDir)"));

        // 3. TTSService uses EXTRA_AUTO_NEXT to avoid resetting sleep timer on automatic page turn
        String svcSrc = readSource("src/main/java/com/foobnix/tts/TTSService.java");
        assertTrue("TTSService must define EXTRA_AUTO_NEXT", svcSrc.contains("EXTRA_AUTO_NEXT"));
        assertTrue("TTSService must skip updateTimer on auto-next",
                svcSrc.contains("!intent.getBooleanExtra(EXTRA_AUTO_NEXT, false)"));
        assertTrue("TTSService.isTTSGranted must bypass system language check when offline voice active",
                svcSrc.contains("hasOfflineVoice"));

        // 4. TTSEngine.speekLocked checks offline neural branch BEFORE system ttsEngine == null / !initialized
        String ttsSrc = readSource("src/main/java/com/foobnix/tts/TTSEngine.java");
        int speekStart = ttsSrc.indexOf("private void speekLocked(");
        assertTrue("speekLocked method not found", speekStart > 0);
        String speekBody = ttsSrc.substring(speekStart);
        int neuralIdx = speekBody.indexOf("neuralEngine.isTextCompatibleWithLoadedModel(cleanedForDetect)");
        int sysGuardIdx = speekBody.indexOf("if (!initialized)");
        assertTrue("Offline branch must precede system !initialized guard in speekLocked()",
                neuralIdx > 0 && sysGuardIdx > 0 && neuralIdx < sysGuardIdx);
        assertTrue("advanceToNextPageSafely must tag EXTRA_AUTO_NEXT",
                ttsSrc.contains("TTSService.EXTRA_AUTO_NEXT, true"));
        assertTrue("WaitRestoreSpeak must refresh notification via TTSNotification.showLast()",
                ttsSrc.contains("TTSNotification.showLast()"));
    }
}
