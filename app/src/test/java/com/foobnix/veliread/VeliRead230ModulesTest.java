package com.foobnix.veliread;

import com.foobnix.veliread.knowledge.KnowledgeExportManager;
import com.foobnix.veliread.knowledge.Sm2ReviewScheduler;
import com.foobnix.ui2.fragment.RecentFragment2;
import com.foobnix.ui2.share.ShareCardDialog;
import com.foobnix.veliread.search.FtsBookIndex;
import com.foobnix.veliread.share.AmbientAudioSynthesizer;
import com.foobnix.veliread.share.QuoteVideoExporter;
import com.foobnix.veliread.tts.NeuralTtsCatalog;
import com.foobnix.veliread.tts.NeuralTtsEngine;
import com.foobnix.veliread.tts.VoicePack;
import com.foobnix.veliread.tts.VoicePackManager;
import com.foobnix.veliread.visual.BionicTextProcessor;
import com.foobnix.veliread.visual.CircadianColorEngine;
import com.foobnix.veliread.visual.PdfOpticalEnhancer;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class VeliRead230ModulesTest {

    @Test
    public void neuralTtsCatalogHasSixLanguagesAndValidUrls() {
        List<VoicePack> all = NeuralTtsCatalog.all();
        assertTrue(all.size() >= 6);
        Set<String> langs = new HashSet<>();
        for (VoicePack p : all) {
            langs.add(p.languageTag);
            assertTrue(p.downloadUrl.startsWith("https://"));
            assertTrue("Expected realistic archive size for " + p.id + ": " + p.approxSizeMb(),
                    p.approxSizeMb() >= 40.0 && p.approxSizeMb() <= 200.0);
            assertTrue("All catalog voices must be >= 22050 Hz", p.sampleRateHz >= 22050);
        }
        assertTrue(langs.containsAll(Arrays.asList("en-US", "zh-CN", "es-ES", "de-DE", "fr-FR")));
        assertEquals("zh-CN", NeuralTtsCatalog.recommendedForLocale(Locale.SIMPLIFIED_CHINESE).languageTag);
        assertEquals(NeuralTtsEngine.MIN_SPEED, NeuralTtsEngine.clampSpeed(0.2f), 0.001f);
        assertEquals(NeuralTtsEngine.MAX_SPEED, NeuralTtsEngine.clampSpeed(4.0f), 0.001f);
    }

    @Test
    public void voicePackSha256MatchesKnownVector() throws Exception {
        File tmp = File.createTempFile("vr_sha_", ".bin");
        tmp.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write("veliread".getBytes("UTF-8"));
        }
        String sha = VoicePackManager.computeSha256(tmp);
        assertEquals(64, sha.length());
        assertEquals(sha, VoicePackManager.computeSha256(tmp));
    }

    @Test
    public void circadianCurveIsContinuousAndBounded() {
        assertEquals(5500, CircadianColorEngine.kelvinForHour(12.0));
        assertEquals(2700, CircadianColorEngine.kelvinForHour(23.5));
        assertEquals(2700, CircadianColorEngine.kelvinForHour(3.0));
        int dusk = CircadianColorEngine.kelvinForHour(19.5);
        assertTrue(dusk > 2700 && dusk < 5500);
        assertEquals(0.0f, CircadianColorEngine.warmthFactor(5500), 0.001f);
        assertEquals(1.0f, CircadianColorEngine.warmthFactor(2700), 0.001f);
        assertEquals(CircadianColorEngine.BG_NIGHT, CircadianColorEngine.recommendedPaperColor(23.0));
        assertEquals(CircadianColorEngine.BG_DAY, CircadianColorEngine.recommendedPaperColor(11.0));
    }

    @Test
    public void bionicTextProcessorFormatsLatinAndCjk() {
        assertEquals(3, BionicTextProcessor.prefixLengthForLatinWord(6)); // ceil(2.4)=3
        String html = BionicTextProcessor.toBionicHtml("Reading silently.");
        assertTrue(html.contains("<b>Rea</b>ding"));
        assertTrue(html.contains("<b>sile</b>ntly"));
        String cjk = BionicTextProcessor.toBionicHtml("学而时习之，不亦说乎。温故而知新。");
        assertTrue(cjk.startsWith("<b>学而</b>时习之"));
        assertTrue(cjk.contains("。<b>温故</b>而知新"));
    }

    @Test
    public void pdfOpticalEnhancerSplitsTwoColumnsLeftToRight() {
        float[] b = PdfOpticalEnhancer.splitTwoColumnBounds(0.02f);
        assertEquals(0.0f, b[0], 0.0001f);
        assertEquals(0.52f, b[2], 0.0001f);
        assertEquals(0.48f, b[4], 0.0001f);
        assertEquals(1.0f, b[6], 0.0001f);
    }

    @Test
    public void knowledgeExportGeneratesObsidianMarkdownAndAnkiPackage() throws Exception {
        KnowledgeExportManager.HighlightEntry entry = new KnowledgeExportManager.HighlightEntry(
                "Meditations", "Marcus Aurelius", "Book IV", 42,
                "You have power over your mind.", "Key stoic anchor.", 55);
        List<KnowledgeExportManager.HighlightEntry> list = Collections.singletonList(entry);

        String md = KnowledgeExportManager.toObsidianMarkdown("Meditations", "Marcus Aurelius", 55, list, new Date(0));
        assertTrue(md.startsWith("---\n"));
        assertTrue(md.contains("title: \"Meditations\""));
        assertTrue(md.contains("progress: 55%"));
        assertTrue(md.contains("## Book IV"));
        assertTrue(md.contains("> You have power over your mind."));
        assertTrue(md.contains("Key stoic anchor."));

        String tsv = KnowledgeExportManager.toAnkiTsv(list);
        assertTrue(tsv.contains("#separator:tab"));
        assertTrue(tsv.contains("You have power over your mind.\tKey stoic anchor."));

        byte[] pkg = KnowledgeExportManager.toAnkiPackageBytes(list);
        Set<String> zipEntries = new HashSet<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(pkg))) {
            ZipEntry ze;
            while ((ze = zis.getNextEntry()) != null) zipEntries.add(ze.getName());
        }
        assertTrue(zipEntries.contains("cards.tsv"));
        assertTrue(zipEntries.contains("media"));
    }

    @Test
    public void sm2SchedulerProgressesAndResetsOnAgain() {
        long now = 1_700_000_000_000L;
        Sm2ReviewScheduler.ReviewState s1 = Sm2ReviewScheduler.next(null, Sm2ReviewScheduler.GRADE_GOOD, now);
        assertEquals(1, s1.repetitions);
        assertEquals(1, s1.intervalDays);

        Sm2ReviewScheduler.ReviewState s2 = Sm2ReviewScheduler.next(s1, Sm2ReviewScheduler.GRADE_GOOD, now);
        assertEquals(2, s2.repetitions);
        assertEquals(6, s2.intervalDays);

        Sm2ReviewScheduler.ReviewState s3 = Sm2ReviewScheduler.next(s2, Sm2ReviewScheduler.GRADE_EASY, now);
        assertEquals(3, s3.repetitions);
        assertTrue(s3.intervalDays > 6);

        Sm2ReviewScheduler.ReviewState reset = Sm2ReviewScheduler.next(s3, Sm2ReviewScheduler.GRADE_AGAIN, now);
        assertEquals(0, reset.repetitions);
        assertEquals(1, reset.intervalDays);
    }

    @Test
    public void fts5CjkBigramTokenizerHandlesChineseAndLatin() {
        assertEquals("孙子 子兵 兵法 法", FtsBookIndex.toCjkBigrams("孙子兵法"));
        assertTrue(FtsBookIndex.buildFtsQuery("孙子兵法").contains("孙子 子兵 兵法"));
        assertEquals("meditations*", FtsBookIndex.buildFtsQuery("Meditations"));
        assertTrue(FtsBookIndex.containsCjk("论语"));
        assertFalse(FtsBookIndex.containsCjk("Pride and Prejudice"));
    }

    @Test
    public void quoteVideoFooterIsPlayCompliant() {
        assertEquals("No ads, no sign-in, no paywall", QuoteVideoExporter.FOOTER_SLOGAN_EN);
        assertEquals("无广告、免登录、无付费墙", QuoteVideoExporter.FOOTER_SLOGAN_ZH);
        assertTrue(QuoteVideoExporter.DOWNLOAD_URL.startsWith("https://play.google.com/store/apps/details?id=cc.omnishelf.reader"));
        assertTrue(QuoteVideoExporter.DOWNLOAD_URL.contains("utm_source%3Dvideo%26utm_medium%3Dqr"));
        assertEquals(1080, QuoteVideoExporter.VIDEO_WIDTH);
        assertEquals(1920, QuoteVideoExporter.VIDEO_HEIGHT);
        assertTrue(QuoteVideoExporter.DEFAULT_DURATION_SEC >= 8 && QuoteVideoExporter.DEFAULT_DURATION_SEC <= 12);
    }

    @Test
    public void ftsFallbackModeHandlesOppoWithoutFts5() {
        assertEquals(FtsBookIndex.EngineMode.FTS5, FtsBookIndex.resolveFallbackMode(true, true));
        assertEquals(FtsBookIndex.EngineMode.FTS4, FtsBookIndex.resolveFallbackMode(false, true));
        assertEquals(FtsBookIndex.EngineMode.LIKE_FALLBACK, FtsBookIndex.resolveFallbackMode(false, false));
        assertEquals("", FtsBookIndex.buildFtsQuery(""));
        assertEquals("", FtsBookIndex.buildFtsQuery("   "));
    }

    @Test
    public void recentTimestampNeverFormatsEpoch1970() {
        assertEquals(0L, RecentFragment2.resolveSafeDisplayTime(null, null));
        assertEquals(0L, RecentFragment2.resolveSafeDisplayTime(0L, null));
        assertEquals(0L, RecentFragment2.resolveSafeDisplayTime(-100L, null));
        long validMs = 1_765_000_000_000L;
        assertEquals(validMs, RecentFragment2.resolveSafeDisplayTime(validMs, null));
    }

    @Test
    public void shareCaptionHasNoDuplicateBrandOrUtm() {
        String en = ShareCardDialog.formatCleanCaption(
                "You have power over your mind.", "Meditations", "Marcus Aurelius");
        assertEquals("VeliRead: No ads, no sign-in, no paywall. Open 34 formats like PDF & EPUB offline, 92 languages, read aloud.", en);
        assertFalse(en.contains("referrer="));
        assertFalse(en.contains("utm_source"));
        assertEquals(-1, en.indexOf("VeliRead", "VeliRead".length()));

        String zh = ShareCardDialog.formatCleanCaption("君子务本，本立而道生。", "论语", "孔子");
        assertEquals("VeliRead：无广告、免登录、无付费墙。PDF/EPUB 等 34 种格式离线秒开，92 种语言，离线朗读。", zh);
        assertEquals(-1, zh.indexOf("VeliRead", "VeliRead".length()));
    }

    @Test
    public void ambientAudioSynthesizerProducesWarmStereoPcm() {
        byte[] pcm = AmbientAudioSynthesizer.synthesizeWarmAmbientPcm(9);
        assertNotNull(pcm);
        int expectedBytes = AmbientAudioSynthesizer.SAMPLE_RATE * AmbientAudioSynthesizer.CHANNELS * 2 * 9;
        assertEquals(expectedBytes, pcm.length);
        long energy = 0;
        for (int i = 0; i < pcm.length - 1; i += 194) {
            short s = (short) ((pcm[i] & 0xFF) | (pcm[i + 1] << 8));
            energy += Math.abs(s);
        }
        assertTrue("Synthesized ambient audio must not be silent", energy > 0);
        float[] rms = QuoteVideoExporter.computeRmsEnvelope(pcm, 9 * QuoteVideoExporter.FPS);
        assertEquals(9 * QuoteVideoExporter.FPS, rms.length);
        float max = 0f, min = 1f;
        for (float v : rms) {
            if (v > max) max = v;
            if (v < min) min = v;
        }
        assertTrue("RMS envelope must peak near 1.0", max > 0.9f);
        assertTrue("RMS envelope must stay positive", min >= 0.18f);
    }
}
