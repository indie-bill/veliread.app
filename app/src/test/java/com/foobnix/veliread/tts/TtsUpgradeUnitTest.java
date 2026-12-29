package com.foobnix.veliread.tts;

import org.junit.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.Assert.*;

public class TtsUpgradeUnitTest {

    @Test
    public void cleanerStripsPageNoiseAndHealsHyphens() {
        String raw = "Chapter 1\n----\n- 14 -\nPage 12 of 300\n第 12 页\n12 / 300\n"
                + "Reading is an extraor-\ndinary habit\nthat builds focus.\n\n"
                + "静心阅读是一种\n持续的力量。";
        String cleaned = TtsTextCleaner.cleanForSpeech(raw);
        assertFalse(cleaned.contains("- 14 -"));
        assertFalse(cleaned.contains("Page 12"));
        assertFalse(cleaned.contains("第 12 页"));
        assertFalse(cleaned.contains("----"));
        assertTrue(cleaned.contains("extraordinary habit that builds focus."));
        assertTrue(cleaned.contains("静心阅读是一种持续的力量。"));
    }

    @Test
    public void splitterAssignsSemanticPauses() {
        String cleaned = "Chapter 1\n\n第一句话在这里。第二句话在这里！\n\n这是第二段。";
        List<TtsSentenceSplitter.Segment> segs = TtsSentenceSplitter.split(cleaned);
        assertTrue(segs.size() >= 4);
        assertTrue(segs.get(0).heading);
        assertEquals(TtsSentenceSplitter.PAUSE_HEADING_MS, segs.get(0).pauseBeforeMs);
        assertEquals(TtsSentenceSplitter.PAUSE_HEADING_MS, segs.get(0).pauseAfterMs);
        assertEquals(TtsSentenceSplitter.PAUSE_SENTENCE_MS, segs.get(1).pauseAfterMs);
        assertEquals(TtsSentenceSplitter.PAUSE_PARAGRAPH_MS, segs.get(2).pauseAfterMs);
    }

    @Test
    public void voiceSelectorDetectsLanguagesAccurately() {
        assertEquals(Locale.SIMPLIFIED_CHINESE, TtsVoiceSelector.detectLocale("道可道，非常道。名可名，非常名。", Locale.US));
        assertEquals(Locale.JAPAN, TtsVoiceSelector.detectLocale("こんにちは、これはテストの文章です。", Locale.US));
        assertEquals(Locale.KOREA, TtsVoiceSelector.detectLocale("안녕하세요, 독서 테스트 문장입니다.", Locale.US));
        assertEquals("ar", TtsVoiceSelector.detectLocale("مرحبا بك في قارئ الكتب الإلكتروني", Locale.US).getLanguage());
        assertEquals("ru", TtsVoiceSelector.detectLocale("Привет, это тест чтения книг.", Locale.US).getLanguage());
        assertEquals("hi", TtsVoiceSelector.detectLocale("यह हिंदी पुस्तक पढ़ने का परीक्षण है।", Locale.US).getLanguage());
        assertEquals("th", TtsVoiceSelector.detectLocale("สวัสดี นี่คือการทดสอบการอ่านหนังสือ", Locale.US).getLanguage());
        assertEquals(Locale.US, TtsVoiceSelector.detectLocale("Quiet reading builds deep focus over time.", Locale.US));
    }

    @Test
    public void neuralEngineSpeedClampAndLicenseCompliance() {
        assertEquals(0.5f, NeuralTtsEngine.clampSpeed(0.1f), 0.001f);
        assertEquals(3.0f, NeuralTtsEngine.clampSpeed(5.0f), 0.001f);
        assertEquals(1.5f, NeuralTtsEngine.clampSpeed(1.5f), 0.001f);
        List<VoicePack> packs = NeuralTtsCatalog.all();
        assertEquals(6, packs.size());
        for (VoicePack p : packs) {
            assertFalse("GPL-3.0 must not be listed: " + p.id, p.license.contains("GPL"));
        }
    }
}
